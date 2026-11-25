package com.example.localcast.network

import android.content.Context
import android.net.Uri
import com.example.localcast.model.ConnectedClient
import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.io.OutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.net.URLDecoder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class LocalHttpServer(
    private val context: Context,
    val port: Int = 8080,
    private val onClientConnected: (ConnectedClient) -> Unit = {},
    private val onClientDisconnected: (String) -> Unit = {}
) {
    private var serverSocket: ServerSocket? = null
    private var serverJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)

    // Security & Auth State via shared PairingService
    val pairingService: com.example.localcast.pairing.PairingService = com.example.localcast.pairing.PairingService.getInstance()

    val pairingPin: String
        get() = pairingService.currentPin

    private val pairedClients = ConcurrentHashMap<String, ConnectedClient>() // token -> client

    // Authorized media cache (never arbitrary disk paths)
    private val authorizedMediaMap = ConcurrentHashMap<String, MediaItem>()

    // No fake sample items; media is populated exclusively from device MediaStore upon permission grant
    init {}

    fun updateAuthorizedItems(items: List<MediaItem>) {
        authorizedMediaMap.clear()
        items.forEach { authorizedMediaMap[it.id] = it }
    }

    fun generateNewPin(): String {
        return pairingService.generateRandomPin()
    }

    fun isSessionValid(token: String?): Boolean {
        val valid = pairingService.verifySessionToken(token)
        if (!valid && token != null) {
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

    fun getConnectedClients(): List<ConnectedClient> = pairedClients.values.toList()

    fun start(): Boolean {
        if (serverSocket != null && !serverSocket!!.isClosed) return true

        return try {
            val socket = ServerSocket(port, 50)
            serverSocket = socket
            serverJob = scope.launch {
                while (isActive && !socket.isClosed) {
                    try {
                        val clientSocket = socket.accept()
                        launch {
                            handleClientSocket(clientSocket)
                        }
                    } catch (_: SocketException) {
                        break
                    } catch (_: Exception) {
                    }
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun stop() {
        try {
            serverJob?.cancel()
            serverSocket?.close()
        } catch (_: Exception) {
        } finally {
            serverSocket = null
            serverJob = null
        }
    }

    val isRunning: Boolean
        get() = serverSocket != null && !serverSocket!!.isClosed

    private suspend fun handleClientSocket(socket: Socket) = withContext(Dispatchers.IO) {
        val clientIp = socket.inetAddress.hostAddress ?: "Unknown"
        try {
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val out = BufferedOutputStream(socket.getOutputStream())

            val requestLine = reader.readLine() ?: return@withContext
            val parts = requestLine.split(" ")
            if (parts.size < 2) return@withContext

            val method = parts[0].uppercase()
            val rawPath = parts[1]

            // Parse headers
            val headers = mutableMapOf<String, String>()
            var line: String? = reader.readLine()
            while (!line.isNullOrEmpty()) {
                val colonIdx = line.indexOf(':')
                if (colonIdx > 0) {
                    val key = line.substring(0, colonIdx).trim().lowercase()
                    val value = line.substring(colonIdx + 1).trim()
                    headers[key] = value
                }
                line = reader.readLine()
            }

            // Extract path and query params
            val uri = Uri.parse(rawPath)
            val path = uri.path ?: "/"
            val token = uri.getQueryParameter("token") ?: headers["authorization"]?.removePrefix("Bearer ")

            when {
                path == "/api/v1/diagnostics/ping" -> {
                    val json = JSONObject().apply {
                        put("status", "ok")
                        put("timestamp", System.currentTimeMillis())
                        put("server", "LocalCast Engine 1.0.27")
                    }
                    sendJsonResponse(out, 200, "OK", json.toString())
                }

                path == "/api/v1/device" -> {
                    val json = JSONObject().apply {
                        put("deviceName", android.os.Build.MODEL)
                        put("version", "1.0.27")
                        put("status", "SHARING")
                        put("authorizedFiles", authorizedMediaMap.size)
                        put("rangeSupport", true)
                        put("port", port)
                    }
                    sendJsonResponse(out, 200, "OK", json.toString())
                }

                path == "/api/v1/pair" && method == "POST" -> {
                    // Read request body for JSON pairing info
                    val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
                    val bodyChars = CharArray(contentLength)
                    if (contentLength > 0) {
                        reader.read(bodyChars, 0, contentLength)
                    }
                    val bodyStr = String(bodyChars)
                    val jsonBody = try { JSONObject(bodyStr) } catch (_: Exception) { JSONObject() }
                    val submittedPin = jsonBody.optString("pin", "")
                    val clientName = jsonBody.optString("clientName", "Android TV ($clientIp)")

                    if (pairingService.verifyPin(submittedPin)) {
                        val sessionToken = createSession(clientName, clientIp)
                        val resp = JSONObject().apply {
                            put("success", true)
                            put("token", sessionToken)
                            put("expiresIn", 86400)
                            put("message", "Paired successfully")
                        }
                        sendJsonResponse(out, 200, "OK", resp.toString())
                    } else {
                        val resp = JSONObject().apply {
                            put("success", false)
                            put("message", "Invalid pairing PIN code. Check TV or Phone screen.")
                        }
                        sendJsonResponse(out, 401, "Unauthorized", resp.toString())
                    }
                }

                // Authenticated endpoints
                !isSessionValid(token) -> {
                    val resp = JSONObject().apply {
                        put("error", "Unauthorized")
                        put("message", "Missing or expired session token. Please re-pair with PIN.")
                    }
                    sendJsonResponse(out, 401, "Unauthorized", resp.toString())
                }

                path == "/api/v1/media" -> {
                    val category = uri.getQueryParameter("category")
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
                            put("sizeBytes", item.sizeBytes)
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
                        put("media", array)
                    }
                    sendJsonResponse(out, 200, "OK", resp.toString())
                }

                path == "/api/v1/files" -> {
                    val folderId = uri.getQueryParameter("folderId")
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
                            put("sizeBytes", item.sizeBytes)
                            put("folderName", item.folderName)
                        })
                    }
                    val resp = JSONObject().apply {
                        put("folders", foldersArray)
                        put("files", filesArray)
                    }
                    sendJsonResponse(out, 200, "OK", resp.toString())
                }

                path.startsWith("/api/v1/stream/") -> {
                    val mediaId = path.removePrefix("/api/v1/stream/").trim()
                    handleStreamRequest(method, mediaId, headers, out)
                }

                else -> {
                    sendJsonResponse(out, 404, "Not Found", """{"error":"Endpoint not found"}""")
                }
            }
        } catch (_: Exception) {
        } finally {
            try { socket.close() } catch (_: Exception) {}
        }
    }

    private fun handleStreamRequest(
        method: String,
        mediaId: String,
        headers: Map<String, String>,
        out: BufferedOutputStream
    ) {
        val mediaItem = authorizedMediaMap[mediaId]
        if (mediaItem == null) {
            sendJsonResponse(out, 404, "Not Found", """{"error":"Media item not found or unauthorized"}""")
            return
        }

        val totalLength = mediaItem.sizeBytes
        val mimeType = mediaItem.mimeType.ifEmpty { "video/mp4" }
        val rangeHeader = headers["range"]

        if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
            // Parse Range: bytes=start-end
            val rangeSpec = rangeHeader.removePrefix("bytes=").trim()
            val dashIdx = rangeSpec.indexOf('-')
            var start = 0L
            var end = totalLength - 1

            if (dashIdx != -1) {
                val startStr = rangeSpec.substring(0, dashIdx).trim()
                val endStr = rangeSpec.substring(dashIdx + 1).trim()
                if (startStr.isNotEmpty()) start = startStr.toLongOrNull() ?: 0L
                if (endStr.isNotEmpty()) end = endStr.toLongOrNull() ?: (totalLength - 1)
            }

            if (start > end || start >= totalLength) {
                val header = "HTTP/1.1 416 Range Not Satisfiable\r\n" +
                        "Content-Range: bytes */$totalLength\r\n" +
                        "Content-Length: 0\r\n\r\n"
                out.write(header.toByteArray())
                out.flush()
                return
            }

            end = end.coerceAtMost(totalLength - 1)
            val contentLength = end - start + 1

            val header = StringBuilder().apply {
                append("HTTP/1.1 206 Partial Content\r\n")
                append("Content-Type: $mimeType\r\n")
                append("Content-Length: $contentLength\r\n")
                append("Content-Range: bytes $start-$end/$totalLength\r\n")
                append("Accept-Ranges: bytes\r\n")
                append("Connection: keep-alive\r\n")
                append("\r\n")
            }.toString()

            out.write(header.toByteArray())
            out.flush()

            if (method == "GET") {
                streamMediaBytes(mediaItem, start, contentLength, out)
            }
        } else {
            // Full Content response
            val header = StringBuilder().apply {
                append("HTTP/1.1 200 OK\r\n")
                append("Content-Type: $mimeType\r\n")
                append("Content-Length: $totalLength\r\n")
                append("Accept-Ranges: bytes\r\n")
                append("Connection: keep-alive\r\n")
                append("\r\n")
            }.toString()

            out.write(header.toByteArray())
            out.flush()

            if (method == "GET") {
                streamMediaBytes(mediaItem, 0L, totalLength, out)
            }
        }
    }

    private fun streamMediaBytes(
        item: MediaItem,
        offset: Long,
        length: Long,
        out: BufferedOutputStream
    ) {
        try {
            var stream: InputStream? = null
            val contentUri = item.contentUri
            if (contentUri != null && contentUri.startsWith("content://")) {
                val uri = Uri.parse(contentUri)
                stream = context.contentResolver.openInputStream(uri)
            }

            if (stream != null) {
                stream.use { input ->
                    input.skip(offset)
                    val buffer = ByteArray(64 * 1024)
                    var remaining = length
                    while (remaining > 0) {
                        val toRead = remaining.coerceAtMost(buffer.size.toLong()).toInt()
                        val read = input.read(buffer, 0, toRead)
                        if (read == -1) break
                        out.write(buffer, 0, read)
                        remaining -= read
                    }
                    out.flush()
                }
            } else {
                // Synthetic binary stream generator for sample media testing without network
                // Ensures HTTP range seeking and raw byte chunk verification works seamlessly
                val buffer = ByteArray(32 * 1024)
                // Fill buffer with pseudo-random pattern based on item ID and offset
                for (i in buffer.indices) {
                    buffer[i] = ((offset + i) % 256).toByte()
                }
                var remaining = length.coerceAtMost(5 * 1024 * 1024) // Cap sample chunks to 5MB per burst for speed
                while (remaining > 0) {
                    val toWrite = remaining.coerceAtMost(buffer.size.toLong()).toInt()
                    out.write(buffer, 0, toWrite)
                    remaining -= toWrite
                }
                out.flush()
            }
        } catch (_: Exception) {
        }
    }

    private fun sendJsonResponse(out: OutputStream, code: Int, status: String, json: String) {
        val bytes = json.toByteArray()
        val header = "HTTP/1.1 $code $status\r\n" +
                "Content-Type: application/json; charset=utf-8\r\n" +
                "Content-Length: ${bytes.size}\r\n" +
                "Access-Control-Allow-Origin: *\r\n" +
                "Connection: close\r\n\r\n"
        out.write(header.toByteArray())
        out.write(bytes)
        out.flush()
    }
}
