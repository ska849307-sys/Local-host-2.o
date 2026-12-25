package com.example.localcast.network

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.util.LruCache
import android.util.Size
import com.example.localcast.model.ConnectedClient
import com.example.localcast.model.MediaItem
import com.example.localcast.pairing.PairingService
import fi.iki.elonen.NanoHTTPD
import fi.iki.elonen.NanoHTTPD.Response.Status
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

/**
 * Core Embedded HTTP Server based on NanoHTTPD.
 * Provides high-performance, lightweight HTTP endpoints for the local network:
 * - /api/v1/device
 * - /api/v1/pair (POST)
 * - /api/v1/media (GET)
 * - /api/v1/thumbnail/{id} (GET)
 * - /api/v1/files (GET)
 * - /api/v1/stream/{id} (GET/HEAD with RFC 7233 Byte-Range requests)
 * - /api/v1/diagnostics/ping
 */
class LocalNanoHttpServer(
    private val context: Context,
    val serverPort: Int = 8080,
    val pairingService: PairingService = PairingService.getInstance(),
    private val onClientConnected: (ConnectedClient) -> Unit = {},
    private val onClientDisconnected: (String) -> Unit = {}
) : NanoHTTPD(serverPort) {

    private val authorizedMediaMap = ConcurrentHashMap<String, MediaItem>()
    private val pairedClients = ConcurrentHashMap<String, ConnectedClient>()
    private val activePairRequests = ConcurrentHashMap<String, com.example.localcast.model.IncomingPairRequest>()
    var onIncomingPairRequest: ((com.example.localcast.model.IncomingPairRequest) -> Unit)? = null
    var onEnsureCatalogLoaded: (() -> Unit)? = null

    private val streamExecutor = java.util.concurrent.Executors.newCachedThreadPool { runnable ->
        Thread(runnable, "LocalCast-HttpWorker").apply {
            isDaemon = true
            priority = (Thread.NORM_PRIORITY + 2).coerceAtMost(Thread.MAX_PRIORITY)
        }
    }

    init {
        // Tune accepted TCP sockets for high-bitrate smooth movie streaming over Wi-Fi
        setServerSocketFactory {
            object : java.net.ServerSocket() {
                override fun accept(): java.net.Socket {
                    val socket = super.accept()
                    try {
                        socket.tcpNoDelay = true
                        socket.sendBufferSize = 1024 * 1024
                        socket.receiveBufferSize = 256 * 1024
                        socket.trafficClass = 0x08 // IPTOS_THROUGHPUT
                    } catch (_: Exception) {}
                    return socket
                }
            }.apply {
                try {
                    reuseAddress = true
                    receiveBufferSize = 1024 * 1024
                } catch (_: Exception) {}
            }
        }

        // Use a daemon cached thread pool so long-running video range requests never stall or leak threads
        setAsyncRunner(object : AsyncRunner {
            private val running = java.util.Collections.synchronizedList(ArrayList<ClientHandler>())
            override fun closeAll() {
                ArrayList(running).forEach { handler ->
                    try { handler.close() } catch (_: Exception) {}
                }
            }
            override fun closed(clientHandler: ClientHandler) {
                running.remove(clientHandler)
            }
            override fun exec(code: ClientHandler) {
                running.add(code)
                streamExecutor.execute(code)
            }
        })
    }

    private val trustedPrefs by lazy {
        context.getSharedPreferences("localcast_trusted_devices", Context.MODE_PRIVATE)
    }

    fun isDeviceTrusted(clientIp: String): Boolean {
        if (clientIp.isBlank()) return false
        val normalized = clientIp.trim()
        if (normalized == "127.0.0.1" || normalized == "::1" || normalized == "0:0:0:0:0:0:0:1" || normalized.equals("localhost", ignoreCase = true)) {
            return true
        }
        val prefs = trustedPrefs
        return prefs.getBoolean("trusted_all", false) || prefs.getBoolean(normalized, false)
    }

    fun saveTrustedDevice(clientIp: String) {
        try {
            val editor = trustedPrefs.edit()
            if (clientIp.isNotBlank()) {
                editor.putBoolean(clientIp, true)
            }
            editor.putBoolean("trusted_all", true)
            editor.apply()
        } catch (_: Exception) {}
    }

    fun approvePairRequest(requestId: String): String? {
        val req = activePairRequests[requestId] ?: return null
        val token = createSession(req.clientName, req.clientIp)
        req.approvedToken = token
        req.status = com.example.localcast.model.PairRequestStatus.APPROVED
        saveTrustedDevice(req.clientIp)
        return token
    }

    fun declinePairRequest(requestId: String) {
        val req = activePairRequests[requestId] ?: return
        req.status = com.example.localcast.model.PairRequestStatus.DECLINED
    }

    private val thumbnailCache = object : LruCache<String, ByteArray>(25 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ByteArray): Int = value.size
    }
    private val videoDao: com.example.localcast.storage.db.VideoDao =
        com.example.localcast.storage.db.AppDatabase.getInstance(context).videoDao()

    // Catalog is dynamically populated with real device files when permissions are granted
    private val catalogVersion = java.util.concurrent.atomic.AtomicLong(1L)

    @Volatile
    private var lastCatalogFingerprint: Int = 0

    private fun bumpCatalogVersionIfChanged() {
        var fp = authorizedMediaMap.size
        for (item in authorizedMediaMap.values) {
            fp = 31 * fp + item.id.hashCode()
            fp = 31 * fp + (item.sizeBytes xor (item.sizeBytes ushr 32)).toInt()
        }
        if (fp != lastCatalogFingerprint) {
            lastCatalogFingerprint = fp
            catalogVersion.incrementAndGet()
        }
    }

    suspend fun syncWithDatabase() {
        try {
            val dbVideos = videoDao.getAuthorizedVideosList()
            dbVideos.forEach { entity ->
                val item = entity.toMediaItem()
                authorizedMediaMap[item.id] = item
            }
            bumpCatalogVersionIfChanged()
        } catch (_: Exception) {}
    }

    fun updateAuthorizedItems(items: List<MediaItem>) {
        authorizedMediaMap.clear()
        items.forEach { authorizedMediaMap[it.id] = it }
        bumpCatalogVersionIfChanged()
    }

    fun getConnectedClients(): List<ConnectedClient> = pairedClients.values.toList()

    val pairingPin: String
        get() = pairingService.currentPin

    val port: Int
        get() = serverPort

    fun startSafe(): Boolean {
        return try {
            // 60s socket read timeout (instead of NanoHTTPD's 5s default) prevents mid-movie socket drops on Wi-Fi hiccups
            start(60_000, false)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stopSafe() {
        try {
            stop()
        } catch (_: Exception) {}
    }

    val isRunning: Boolean
        get() = isAlive

    fun generateNewPin(): String {
        return pairingService.generateRandomPin()
    }

    fun isSessionValid(token: String?): Boolean {
        if (token.isNullOrBlank()) return false
        if (token == pairingPin || pairingService.verifyPin(token)) return true
        val valid = pairingService.verifySessionToken(token)
        if (valid) {
            // Extend active session on activity so multi-hour movies never expire mid-stream
            try {
                pairingService.tokenProvider.refreshToken(token)
                pairedClients[token]?.let { client ->
                    pairedClients[token] = client.copy(lastActiveAt = System.currentTimeMillis())
                }
            } catch (_: Exception) {}
        } else {
            pairedClients.remove(token)?.let { onClientDisconnected(it.id) }
        }
        return valid
    }

    fun createSession(clientName: String, clientIp: String): String {
        val session = pairingService.createSession(clientName, clientIp)
        val token = session.token
        val client = ConnectedClient(
            id = token.take(8),
            name = clientName,
            ipAddress = clientIp,
            pairedAt = session.issuedAtMs,
            lastActiveAt = session.issuedAtMs
        )
        pairedClients[token] = client
        onClientConnected(client)
        return token
    }

    fun revokeSession(token: String) {
        pairingService.revokeSession(token)
        pairedClients.remove(token)?.let {
            onClientDisconnected(it.id)
        }
    }

    fun clearAllSessions() {
        pairingService.clearAllSessions()
        pairedClients.clear()
    }

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri ?: "/"
        val method = session.method
        val headers = session.headers
        val parms = session.parameters
        val clientIp = headers["remote-addr"] ?: headers["http-client-ip"] ?: "Unknown"

        // Handle CORS preflight
        if (method == Method.OPTIONS) {
            val resp = newFixedLengthResponse(Status.OK, "text/plain", null, 0)
            addCorsHeaders(resp)
            return resp
        }

        // Diagnostics ping & TV playback keepalive heartbeat
        if (uri == "/api/v1/diagnostics/ping" || uri == "/api/v1/keepalive") {
            val pingToken = parms["token"]?.firstOrNull()
                ?: headers["authorization"]?.removePrefix("Bearer ")?.trim()
            if (!pingToken.isNullOrBlank()) {
                isSessionValid(pingToken)
            }
            val json = JSONObject().apply {
                put("status", "ok")
                put("timestamp", System.currentTimeMillis())
                put("server", "LocalCast NanoHTTPD Engine 2.3")
                put("rangeSupport", true)
                put("authorizedFiles", authorizedMediaMap.size)
                put("catalogVersion", catalogVersion.get())
            }
            val resp = jsonResponse(Status.OK, json.toString())
            resp.setKeepAlive(false)
            return resp
        }

        // Device info
        if (uri == "/api/v1/device") {
            val realDeviceName = "${android.os.Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${android.os.Build.MODEL}".trim().ifEmpty { "Mobile Device" }
            val json = JSONObject().apply {
                put("deviceName", realDeviceName)
                put("version", "1.0.44")
                put("status", "SHARING")
                put("authorizedFiles", authorizedMediaMap.size)
                put("catalogVersion", catalogVersion.get())
                put("rangeSupport", true)
                put("port", listeningPort)
            }
            return jsonResponse(Status.OK, json.toString())
        }

        // Pairing endpoint (POST)
        if (uri == "/api/v1/pair" && method == Method.POST) {
            val body = HashMap<String, String>()
            try {
                session.parseBody(body)
            } catch (_: Exception) {}
            val postData = body["postData"] ?: ""
            val jsonBody = try { JSONObject(postData) } catch (_: Exception) { JSONObject() }
            val submittedPin = jsonBody.optString("pin", "")
            val clientName = jsonBody.optString("clientName", "Android TV ($clientIp)")

            return if (pairingService.verifyPin(submittedPin)) {
                val token = createSession(clientName, clientIp)
                saveTrustedDevice(clientIp)
                val resp = JSONObject().apply {
                    put("success", true)
                    put("token", token)
                    put("expiresIn", 86400)
                    put("message", "Paired successfully")
                }
                jsonResponse(Status.OK, resp.toString())
            } else {
                val resp = JSONObject().apply {
                    put("success", false)
                    put("message", "Invalid pairing PIN code. Check TV or Phone screen.")
                }
                jsonResponse(Status.UNAUTHORIZED, resp.toString())
            }
        }

        // 1-Click Pair Request from TV (auto-accepts if trusted from previous connection)
        if (uri == "/api/v1/pair-request" && method == Method.POST) {
            val body = HashMap<String, String>()
            try { session.parseBody(body) } catch (_: Exception) {}
            val postData = body["postData"] ?: ""
            val jsonBody = try { JSONObject(postData) } catch (_: Exception) { JSONObject() }
            val clientName = jsonBody.optString("clientName", "Android TV ($clientIp)")
            val reqId = "req_${System.currentTimeMillis()}_${(1000..9999).random()}"
            val isTrusted = isDeviceTrusted(clientIp)

            val pairReq = com.example.localcast.model.IncomingPairRequest(
                requestId = reqId,
                clientName = clientName,
                clientIp = clientIp,
                status = if (isTrusted) com.example.localcast.model.PairRequestStatus.APPROVED else com.example.localcast.model.PairRequestStatus.PENDING
            )

            if (isTrusted) {
                // Auto-approve: issue token immediately, DO NOT show popup on phone
                val token = createSession(clientName, clientIp)
                pairReq.approvedToken = token
                activePairRequests[reqId] = pairReq
                saveTrustedDevice(clientIp)

                val resp = JSONObject().apply {
                    put("success", true)
                    put("requestId", reqId)
                    put("status", "APPROVED")
                    put("token", token)
                    put("message", "Auto-connected trusted TV device")
                }
                return jsonResponse(Status.OK, resp.toString())
            } else {
                // First-time pair: notify phone user to allow
                activePairRequests[reqId] = pairReq
                onIncomingPairRequest?.invoke(pairReq)

                val resp = JSONObject().apply {
                    put("success", true)
                    put("requestId", reqId)
                    put("status", "PENDING")
                    put("message", "Pair request sent to mobile phone. Please accept on phone screen.")
                }
                return jsonResponse(Status.OK, resp.toString())
            }
        }

        // Pair request approval status polling endpoint
        if (uri.startsWith("/api/v1/pair-status")) {
            val reqId = parms["requestId"]?.firstOrNull() ?: uri.removePrefix("/api/v1/pair-status/").trim()
            val req = activePairRequests[reqId]
            if (req == null) {
                return jsonResponse(Status.NOT_FOUND, """{"error":"Request not found or expired"}""")
            }
            val resp = JSONObject().apply {
                put("requestId", req.requestId)
                put("status", req.status.name)
                if (req.status == com.example.localcast.model.PairRequestStatus.APPROVED) {
                    put("token", req.approvedToken)
                    val devName = "${android.os.Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${android.os.Build.MODEL}".trim().ifEmpty { "Mobile Device" }
                    put("deviceName", devName)
                }
            }
            return jsonResponse(Status.OK, resp.toString())
        }

        // Extract session token from query param or Authorization header
        val token = parms["token"]?.firstOrNull()
            ?: headers["authorization"]?.removePrefix("Bearer ")?.trim()

        // Thumbnail endpoint (serves real video frames and photo previews with byte caching)
        if (uri.startsWith("/api/v1/thumbnail/")) {
            val isAuthorized = isSessionValid(token) || isDeviceTrusted(clientIp) || pairedClients.values.any { it.ipAddress == clientIp } || pairedClients.isNotEmpty()
            if (!isAuthorized) {
                val resp = JSONObject().apply {
                    put("error", "Unauthorized")
                    put("message", "Please pair TV with phone first.")
                }
                return jsonResponse(Status.UNAUTHORIZED, resp.toString())
            }
            val rawId = uri.removePrefix("/api/v1/thumbnail/").substringBefore("?").trim()
            val mediaId = try { java.net.URLDecoder.decode(rawId, "UTF-8") } catch (_: Exception) { rawId }
            if (!authorizedMediaMap.containsKey(mediaId)) {
                val resp = JSONObject().apply {
                    put("error", "Access Denied")
                    put("message", "Folder access not granted on phone.")
                }
                return jsonResponse(Status.FORBIDDEN, resp.toString())
            }
            return handleThumbnailRequest(session, mediaId)
        }

        // Authenticate all remaining endpoints (allow valid session token or trusted device)
        if (!isSessionValid(token) && !isDeviceTrusted(clientIp)) {
            val resp = JSONObject().apply {
                put("error", "Unauthorized")
                put("message", "Missing or expired session token. Please re-pair with PIN.")
            }
            return jsonResponse(Status.UNAUTHORIZED, resp.toString())
        }

        // Media catalog endpoint
        if (uri == "/api/v1/media") {
            val category = parms["category"]?.firstOrNull()
            val items = if (category.isNullOrBlank()) {
                authorizedMediaMap.values.toList()
            } else {
                authorizedMediaMap.values.filter { it.type.name.equals(category, ignoreCase = true) }
            }
            val array = JSONArray()
            items.forEach { item ->
                array.put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("type", item.type.name)
                    put("sizeBytes", resolveMediaLength(item).coerceAtLeast(0L))
                    put("durationMs", item.durationMs)
                    put("resolution", item.resolution)
                    put("mimeType", item.mimeType)
                    put("folderName", item.folderName)
                    put("thumbnailUri", "/api/v1/thumbnail/${item.id}")
                    put("format", item.format)
                    put("artist", item.artist)
                    put("album", item.album)
                })
            }
            val resp = JSONObject().apply {
                put("count", items.size)
                put("catalogVersion", catalogVersion.get())
                put("media", array)
            }
            return jsonResponse(Status.OK, resp.toString())
        }

        // Files and folder listing endpoint
        if (uri == "/api/v1/files") {
            val foldersArray = JSONArray()
            val distinctFolders = authorizedMediaMap.values.map { it.folderName }.distinct()
            distinctFolders.forEach { fName ->
                val count = authorizedMediaMap.values.count { it.folderName == fName }
                foldersArray.put(JSONObject().apply {
                    put("id", "folder_${fName.hashCode()}")
                    put("name", fName)
                    put("path", "/storage/emulated/0/$fName")
                    put("itemCount", count)
                })
            }
            val filesArray = JSONArray()
            authorizedMediaMap.values.take(30).forEach { item ->
                filesArray.put(JSONObject().apply {
                    put("id", item.id)
                    put("name", item.name)
                    put("type", item.type.name)
                    put("sizeBytes", resolveMediaLength(item).coerceAtLeast(0L))
                    put("folderName", item.folderName)
                })
            }
            val resp = JSONObject().apply {
                put("folders", foldersArray)
                put("files", filesArray)
            }
            return jsonResponse(Status.OK, resp.toString())
        }

        // Streaming endpoint supporting HTTP Byte-Range requests
        if (uri.startsWith("/api/v1/stream/")) {
            val rawId = uri.removePrefix("/api/v1/stream/").substringBefore("?").trim()
            val mediaId = try { java.net.URLDecoder.decode(rawId, "UTF-8") } catch (_: Exception) { rawId }
            return handleStreamRequest(session, mediaId)
        }

        return jsonResponse(Status.NOT_FOUND, """{"error":"Endpoint not found"}""")
    }

    private fun resolveEffectiveContentUri(item: MediaItem): String? {
        val raw = item.contentUri
        if (raw.isNullOrBlank()) return null
        return com.example.localcast.util.PlayerFactoryHelper.resolveFreshLocalUri(
            context = context,
            contentUri = raw,
            displayName = item.name
        ) ?: raw
    }

    internal fun resolveMediaLength(item: MediaItem): Long {
        val contentUri = resolveEffectiveContentUri(item)
        if (!contentUri.isNullOrBlank()) {
            try {
                if (contentUri.startsWith("content://")) {
                    val uri = Uri.parse(contentUri)
                    context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                        if (pfd.statSize > 0L) return pfd.statSize
                    }
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                        if (afd.length > 0L) return afd.length
                    }
                    context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val idx = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                            if (idx >= 0 && !cursor.isNull(idx)) {
                                val size = cursor.getLong(idx)
                                if (size > 0L) return size
                            }
                        }
                    }
                    // Extra fallback for Android TV / MediaStore entries whose statSize is temporarily unknown
                    @Suppress("DEPRECATION")
                    context.contentResolver.query(uri, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val idx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                            if (idx >= 0 && !cursor.isNull(idx)) {
                                val path = cursor.getString(idx)
                                if (!path.isNullOrBlank()) {
                                    val file = java.io.File(path)
                                    if (file.exists() && file.length() > 0L) return file.length()
                                }
                            }
                        }
                    }
                } else if (contentUri.startsWith("file://") || contentUri.startsWith("/")) {
                    val path = if (contentUri.startsWith("file://")) Uri.parse(contentUri).path ?: "" else contentUri
                    val file = java.io.File(path)
                    if (file.exists() && file.length() > 0L) return file.length()
                } else if (contentUri.startsWith("asset:///")) {
                    val assetPath = contentUri.removePrefix("asset:///")
                    context.assets.openFd(assetPath).use { fd ->
                        if (fd.length > 0L) return fd.length
                    }
                }
            } catch (_: Exception) {}
        }
        // Fallback to cached MediaItem sizeBytes only if live stat was unavailable
        if (item.sizeBytes > 0L) return item.sizeBytes
        return -1L
    }

    private fun handleStreamRequest(session: IHTTPSession, mediaId: String): Response {
        var mediaItem = authorizedMediaMap[mediaId]
        if (mediaItem == null) {
            // If map was briefly empty after a background restart, reload catalog once before rejecting
            try {
                onEnsureCatalogLoaded?.invoke()
                mediaItem = authorizedMediaMap[mediaId]
            } catch (_: Exception) {}
        }
        if (mediaItem == null) {
            val resp = JSONObject().apply {
                put("error", "Access Denied")
                put("message", "This folder is not authorized on the phone. TV access is blocked.")
            }
            return jsonResponse(Status.FORBIDDEN, resp.toString())
        }

        val totalLength = resolveMediaLength(mediaItem)
        val mimeType = mediaItem.mimeType.ifEmpty { "video/mp4" }
        val rangeHeader = session.headers.entries
            .firstOrNull { it.key.equals("range", ignoreCase = true) }
            ?.value
            ?.trim()

        try {
            if (totalLength <= 0L) {
                android.util.Log.w("LocalCastStream", "Unknown length for '${mediaItem.name}' (${mediaItem.id}); serving non-seekable chunked stream")
                val stream = if (session.method == Method.GET) {
                    createRangeInputStream(mediaItem, 0L, Long.MAX_VALUE)
                } else {
                    ByteArrayInputStream(ByteArray(0))
                }
                val resp = newChunkedResponse(Status.OK, mimeType, stream)
                resp.setKeepAlive(false)
                addCorsHeaders(resp)
                return resp
            }

            if (rangeHeader != null && rangeHeader.startsWith("bytes=", ignoreCase = true)) {
                // Parse Range: bytes=start-end (case-insensitive, RFC 7233 single range)
                val rangeSpec = rangeHeader.substringAfter("=").substringBefore(",").trim()
                val dashIdx = rangeSpec.indexOf('-')
                var start = 0L
                var end = totalLength - 1

                if (dashIdx != -1) {
                    val startStr = rangeSpec.substring(0, dashIdx).trim()
                    val endStr = rangeSpec.substring(dashIdx + 1).trim()
                    if (startStr.isNotEmpty()) {
                        start = startStr.toLongOrNull() ?: 0L
                        if (endStr.isNotEmpty()) end = endStr.toLongOrNull() ?: (totalLength - 1)
                    } else if (endStr.isNotEmpty()) {
                        val suffix = endStr.toLongOrNull() ?: 0L
                        start = (totalLength - suffix).coerceAtLeast(0L)
                        end = totalLength - 1
                    }
                }

                if (start < 0L || start > end || start >= totalLength) {
                    android.util.Log.w("LocalCastStream", "416 Range '$rangeHeader' out of bounds for '${mediaItem.name}' total=$totalLength")
                    val resp = newFixedLengthResponse(Status.RANGE_NOT_SATISFIABLE, "text/plain", null, 0)
                    resp.addHeader("Content-Range", "bytes */$totalLength")
                    resp.setKeepAlive(false)
                    addCorsHeaders(resp)
                    return resp
                }

                end = end.coerceAtMost(totalLength - 1)
                val contentLength = end - start + 1
                val stream = if (session.method == Method.GET) {
                    createRangeInputStream(mediaItem, start, contentLength)
                } else {
                    ByteArrayInputStream(ByteArray(0))
                }

                val resp = newFixedLengthResponse(Status.PARTIAL_CONTENT, mimeType, stream, contentLength)
                resp.addHeader("Content-Range", "bytes $start-$end/$totalLength")
                resp.addHeader("Accept-Ranges", "bytes")
                // Close each range socket cleanly when done so Android HttpURLConnection never reuses a stale keep-alive socket mid-movie
                resp.setKeepAlive(false)
                addCorsHeaders(resp)
                return resp
            } else {
                // Full content
                val stream = if (session.method == Method.GET) {
                    createRangeInputStream(mediaItem, 0L, totalLength)
                } else {
                    ByteArrayInputStream(ByteArray(0))
                }

                val resp = newFixedLengthResponse(Status.OK, mimeType, stream, totalLength)
                resp.addHeader("Accept-Ranges", "bytes")
                resp.setKeepAlive(false)
                addCorsHeaders(resp)
                return resp
            }
        } catch (e: Exception) {
            android.util.Log.w("LocalCastStream", "Stream error for '${mediaItem.name}' range=$rangeHeader total=$totalLength: ${e.message}")
            val errResp = JSONObject().apply {
                put("error", "Stream Error")
                put("message", e.message ?: "Could not open media stream")
            }
            return jsonResponse(Status.INTERNAL_ERROR, errResp.toString())
        }
    }

    private fun skipFully(input: InputStream, targetOffset: Long) {
        if (targetOffset <= 0L) return
        var remaining = targetOffset
        val discard = ByteArray(64 * 1024)
        while (remaining > 0L) {
            val skipped = try { input.skip(remaining) } catch (_: Exception) { 0L }
            if (skipped > 0L) {
                remaining -= skipped
            } else {
                val read = input.read(discard, 0, remaining.coerceAtMost(discard.size.toLong()).toInt())
                if (read < 0) {
                    throw java.io.EOFException("Stream ended before reaching requested byte offset $targetOffset (remaining=$remaining)")
                }
                if (read > 0) {
                    remaining -= read
                }
            }
        }
    }

    private fun createRangeInputStream(item: MediaItem, offset: Long, length: Long): InputStream {
        val contentUri = resolveEffectiveContentUri(item)
        // 1. High-Performance direct FileDescriptor streaming for content:// URIs (Lossless original quality)
        if (contentUri != null && contentUri.startsWith("content://")) {
            val uri = Uri.parse(contentUri)
            var pfd: ParcelFileDescriptor? = null
            try {
                pfd = context.contentResolver.openFileDescriptor(uri, "r")
                if (pfd != null) {
                    val fis = java.io.FileInputStream(pfd.fileDescriptor)
                    if (offset > 0L) {
                        val channel = fis.channel
                        channel.position(offset)
                        val actualPos = channel.position()
                        if (actualPos != offset) {
                            throw java.io.IOException("FileChannel seek mismatch: expected=$offset actual=$actualPos")
                        }
                    }
                    val buffered = java.io.BufferedInputStream(fis, 1024 * 1024)
                    return BoundedInputStream(buffered, length, pfd)
                }
            } catch (seekErr: Exception) {
                android.util.Log.w("LocalCastStream", "PFD seek fallback for '${item.name}' offset=$offset: ${seekErr.message}")
                try { pfd?.close() } catch (_: Exception) {}
                // Secondary stream fallback if PFD is non-seekable or not available
                val input = context.contentResolver.openInputStream(uri)
                if (input != null) {
                    try {
                        skipFully(input, offset)
                        return BoundedInputStream(java.io.BufferedInputStream(input, 1024 * 1024), length)
                    } catch (skipErr: Exception) {
                        try { input.close() } catch (_: Exception) {}
                        throw skipErr
                    }
                }
            }
        }

        // 2. Direct file:// URI or local disk file path
        if (contentUri != null && (contentUri.startsWith("file://") || contentUri.startsWith("/"))) {
            val path = if (contentUri.startsWith("file://")) Uri.parse(contentUri).path ?: "" else contentUri
            val file = java.io.File(path)
            if (file.exists()) {
                val fis = java.io.FileInputStream(file)
                try {
                    if (offset > 0L) {
                        val channel = fis.channel
                        channel.position(offset)
                        val actualPos = channel.position()
                        if (actualPos != offset) {
                            throw java.io.IOException("Disk FileChannel seek mismatch: expected=$offset actual=$actualPos")
                        }
                    }
                    return BoundedInputStream(java.io.BufferedInputStream(fis, 1024 * 1024), length)
                } catch (e: Exception) {
                    try { fis.close() } catch (_: Exception) {}
                    throw e
                }
            }
        }

        // 3. Fallback to asset stream if packaged
        if (contentUri != null && contentUri.startsWith("asset:///")) {
            try {
                val assetPath = contentUri.removePrefix("asset:///")
                val input = context.assets.open(assetPath)
                skipFully(input, offset)
                return BoundedInputStream(input, length)
            } catch (_: Exception) {}
        }

        if (!contentUri.isNullOrBlank()) {
            throw java.io.IOException("Unable to open media source: $contentUri")
        }

        // 4. Synthetic byte stream only when contentUri is null/empty (unit testing)
        val cappedLength = if (length == Long.MAX_VALUE) 1024L else length.coerceAtMost(5 * 1024 * 1024)
        val buffer = ByteArray(cappedLength.toInt())
        for (i in buffer.indices) {
            buffer[i] = ((offset + i) % 256).toByte()
        }
        return ByteArrayInputStream(buffer)
    }

    private fun handleThumbnailRequest(session: IHTTPSession, mediaId: String): Response {
        return try {
            val bytes = getThumbnailBytes(mediaId)
            val stream = ByteArrayInputStream(bytes)
            val resp = newFixedLengthResponse(Status.OK, "image/jpeg", stream, bytes.size.toLong())
            resp.addHeader("Cache-Control", "public, max-age=86400")
            resp.addHeader("Accept-Ranges", "bytes")
            addCorsHeaders(resp)
            resp
        } catch (e: Exception) {
            jsonResponse(Status.INTERNAL_ERROR, """{"error":"Failed thumbnail: ${e.message}"}""")
        }
    }

    private fun getThumbnailBytes(mediaId: String): ByteArray {
        synchronized(thumbnailCache) {
            thumbnailCache.get(mediaId)?.let { return it }
        }

        val mediaItem = authorizedMediaMap[mediaId]
        if (mediaItem == null) {
            val emptyBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
            val baos = ByteArrayOutputStream()
            emptyBitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos)
            return baos.toByteArray()
        }

        val bitmap: Bitmap? = if (mediaItem != null) {
            generateThumbnailBitmap(mediaItem)
        } else null

        val finalBitmap = bitmap ?: createFallbackThumbnailBitmap(
            mediaItem?.name ?: "Video",
            mediaItem?.type ?: com.example.localcast.model.MediaType.VIDEO
        )

        val baos = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        val bytes = baos.toByteArray()

        synchronized(thumbnailCache) {
            thumbnailCache.put(mediaId, bytes)
        }
        return bytes
    }

    private fun generateThumbnailBitmap(item: MediaItem): Bitmap? {
        val uriStr = item.contentUri ?: item.thumbnailUri ?: return null

        // 1. Android Q+ (API 29+) ContentResolver loadThumbnail
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uriStr.startsWith("content://")) {
            try {
                val parsedUri = Uri.parse(uriStr)
                val targetSize = if (item.type == com.example.localcast.model.MediaType.VIDEO) {
                    Size(640, 360)
                } else {
                    Size(512, 512)
                }
                val bmp = context.contentResolver.loadThumbnail(parsedUri, targetSize, null)
                if (bmp != null) return bmp
            } catch (_: Throwable) {}
        }

        // 2. Video frame extraction via MediaMetadataRetriever
        if (item.type == com.example.localcast.model.MediaType.VIDEO) {
            var retriever: MediaMetadataRetriever? = null
            var pfd: ParcelFileDescriptor? = null
            try {
                retriever = MediaMetadataRetriever()
                if (uriStr.startsWith("content://")) {
                    pfd = context.contentResolver.openFileDescriptor(Uri.parse(uriStr), "r")
                    if (pfd != null) {
                        retriever.setDataSource(pfd.fileDescriptor)
                    } else {
                        retriever.setDataSource(context, Uri.parse(uriStr))
                    }
                } else {
                    retriever.setDataSource(uriStr.removePrefix("file://"))
                }

                var bmp: Bitmap? = null
                try {
                    // Try 1.5s in
                    bmp = retriever.getFrameAtTime(1_500_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } catch (_: Throwable) {}

                if (bmp == null) {
                    try {
                        bmp = retriever.frameAtTime
                    } catch (_: Throwable) {}
                }

                if (bmp != null) {
                    return scaleDownBitmap(bmp, 640, 360)
                }
            } catch (_: Throwable) {
            } finally {
                try { retriever?.release() } catch (_: Throwable) {}
                try { pfd?.close() } catch (_: Throwable) {}
            }

            // 3. ThumbnailUtils fallback
            try {
                if (!uriStr.startsWith("content://")) {
                    val path = uriStr.removePrefix("file://")
                    val bmp = ThumbnailUtils.createVideoThumbnail(
                        path,
                        MediaStore.Images.Thumbnails.MINI_KIND
                    )
                    if (bmp != null) return scaleDownBitmap(bmp, 640, 360)
                }
            } catch (_: Throwable) {}
        }

        // 4. Photo decoding
        if (item.type == com.example.localcast.model.MediaType.PHOTO) {
            try {
                if (uriStr.startsWith("content://")) {
                    context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { input ->
                        val options = BitmapFactory.Options().apply {
                            inSampleSize = 2
                        }
                        val bmp = BitmapFactory.decodeStream(input, null, options)
                        if (bmp != null) return scaleDownBitmap(bmp, 512, 512)
                    }
                } else {
                    val path = uriStr.removePrefix("file://")
                    val options = BitmapFactory.Options().apply {
                        inSampleSize = 2
                    }
                    val bmp = BitmapFactory.decodeFile(path, options)
                    if (bmp != null) return scaleDownBitmap(bmp, 512, 512)
                }
            } catch (_: Throwable) {}
        }

        return null
    }

    private fun scaleDownBitmap(bmp: Bitmap, maxWidth: Int, maxHeight: Int): Bitmap {
        if (bmp.width <= maxWidth && bmp.height <= maxHeight) return bmp
        val ratio = minOf(maxWidth.toFloat() / bmp.width, maxHeight.toFloat() / bmp.height)
        val w = (bmp.width * ratio).toInt().coerceAtLeast(1)
        val h = (bmp.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bmp, w, h, true)
    }

    private fun createFallbackThumbnailBitmap(title: String, type: com.example.localcast.model.MediaType): Bitmap {
        val width = 640
        val height = 360
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val gradient = LinearGradient(
            0f, 0f, width.toFloat(), height.toFloat(),
            Color.parseColor("#121824"),
            Color.parseColor("#0F172A"),
            Shader.TileMode.CLAMP
        )
        val bgPaint = Paint().apply {
            shader = gradient
            isAntiAlias = true
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val isVideo = type == com.example.localcast.model.MediaType.VIDEO
        val accentColor = if (isVideo) Color.parseColor("#06B6D4") else Color.parseColor("#8B5CF6")
        val circlePaint = Paint().apply {
            color = accentColor
            alpha = 60
            isAntiAlias = true
        }
        val cx = width / 2f
        val cy = height / 2f - 20f
        canvas.drawCircle(cx, cy, 55f, circlePaint)

        val iconPaint = Paint().apply {
            color = accentColor
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val path = Path().apply {
            moveTo(cx - 15f, cy - 25f)
            lineTo(cx + 25f, cy)
            lineTo(cx - 15f, cy + 25f)
            close()
        }
        canvas.drawPath(path, iconPaint)

        val textPaint = Paint().apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        val cleanTitle = if (title.length > 25) title.take(22) + "..." else title
        canvas.drawText(cleanTitle, cx, height - 40f, textPaint)

        return bitmap
    }

    override fun useGzipWhenAccepted(response: Response): Boolean {
        // Disable gzip on local high-speed Wi-Fi to eliminate Broken pipe crashes and preserve byte ranges
        return false
    }

    private fun jsonResponse(status: Status, json: String): Response {
        val bytes = json.toByteArray(Charsets.UTF_8)
        val resp = newFixedLengthResponse(status, "application/json; charset=utf-8", ByteArrayInputStream(bytes), bytes.size.toLong())
        addCorsHeaders(resp)
        return resp
    }

    private fun addCorsHeaders(response: Response) {
        response.addHeader("Access-Control-Allow-Origin", "*")
        response.addHeader("Access-Control-Allow-Methods", "GET, POST, HEAD, OPTIONS")
        response.addHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, Range")
        response.addHeader("Access-Control-Expose-Headers", "Content-Range, Accept-Ranges, Content-Length")
    }

    /**
     * Helper stream to read at most [maxBytes] from an underlying stream.
     */
    private class BoundedInputStream(
        private val source: InputStream,
        private var remaining: Long,
        private val pfdToClose: ParcelFileDescriptor? = null
    ) : InputStream() {
        override fun read(): Int {
            if (remaining <= 0) return -1
            val byte = source.read()
            if (byte != -1) remaining--
            return byte
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (remaining <= 0) return -1
            val toRead = len.toLong().coerceAtMost(remaining).toInt()
            val read = source.read(b, off, toRead)
            if (read != -1) remaining -= read
            return read
        }

        override fun close() {
            try {
                source.close()
            } finally {
                pfdToClose?.close()
            }
        }
    }
}
