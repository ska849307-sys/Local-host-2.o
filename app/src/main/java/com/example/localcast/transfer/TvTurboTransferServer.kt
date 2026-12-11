package com.example.localcast.transfer

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.nio.charset.StandardCharsets
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * High-speed Direct Raw TCP Transfer Server (Port 8089) for Android TV.
 *
 * Bypasses NanoHTTPD's 8KB BufferedInputStream and HTTP framing overhead completely,
 * enabling both:
 *  - Single-stream pipelined raw TCP (for small files < 4 MB or unknown-length streams)
 *  - Multi-stream parallel raw TCP (3 concurrent sockets writing directly via positional
 *    FileChannel.write / pwrite64 for files >= 4 MB), achieving 5-40+ MB/s on local Wi-Fi / Hotspot.
 */
class TvTurboTransferServer(
    private val context: Context,
    private val port: Int = DEFAULT_TURBO_PORT
) {
    private val running = AtomicBoolean(false)
    @Volatile
    private var serverSocket: ServerSocket? = null
    @Volatile
    private var acceptThread: Thread? = null
    private var workerPool: ExecutorService? = null

    val isAlive: Boolean
        get() = running.get() && serverSocket?.isClosed == false

    @Synchronized
    fun start() {
        if (isAlive) return
        running.set(true)

        val ss = ServerSocket().apply {
            reuseAddress = true
            try {
                receiveBufferSize = SOCKET_RCV_BUF_BYTES
            } catch (_: Exception) {}
            bind(InetSocketAddress("0.0.0.0", port), 32)
        }
        serverSocket = ss
        workerPool = Executors.newCachedThreadPool { runnable ->
            Thread(runnable, "LocalCast-TurboWorker").apply {
                isDaemon = true
                priority = (Thread.MAX_PRIORITY - 1).coerceIn(Thread.NORM_PRIORITY, Thread.MAX_PRIORITY)
            }
        }

        acceptThread = Thread({
            Log.i(TAG, "TvTurboTransferServer listening on raw TCP port $port (RCVBUF=${SOCKET_RCV_BUF_BYTES / 1024}KB)")
            while (running.get() && !ss.isClosed) {
                try {
                    val client = ss.accept()
                    configureAcceptedSocket(client)
                    workerPool?.execute { handleClient(client) }
                } catch (_: SocketException) {
                    if (!running.get()) break
                } catch (e: Exception) {
                    if (running.get()) {
                        Log.w(TAG, "Accept error on turbo port $port: ${e.message}")
                    }
                }
            }
        }, "LocalCast-TurboAccept").apply {
            isDaemon = true
            start()
        }
    }

    @Synchronized
    fun stop() {
        running.set(false)
        try {
            serverSocket?.close()
        } catch (_: Exception) {}
        serverSocket = null
        try {
            workerPool?.shutdownNow()
        } catch (_: Exception) {}
        workerPool = null
        TvFileTransferHub.abortAllMultiStreamSessions(context)
        Log.i(TAG, "TvTurboTransferServer stopped")
    }

    private fun configureAcceptedSocket(socket: Socket) {
        try {
            socket.tcpNoDelay = true
            socket.receiveBufferSize = SOCKET_RCV_BUF_BYTES
            socket.sendBufferSize = 256 * 1024
            socket.soTimeout = 45_000
            socket.trafficClass = 0x08 // IPTOS_THROUGHPUT
            socket.setPerformancePreferences(0, 1, 2)
        } catch (_: Exception) {}
    }

    private fun handleClient(socket: Socket) {
        socket.use { sock ->
            try {
                val rawIn = sock.getInputStream()
                val rawOut = sock.getOutputStream()
                val headerLine = readHeaderLine(rawIn) ?: return
                val header = JSONObject(headerLine)
                val op = header.optString("op", "").uppercase()

                when (op) {
                    "PING" -> {
                        writeJsonLine(rawOut, JSONObject().apply {
                            put("success", true)
                            put("turbo", true)
                            put("port", port)
                        })
                    }

                    "SINGLE" -> {
                        val fileName = header.optString("fileName", "SharedFile_${System.currentTimeMillis()}")
                        val fileSize = header.optLong("fileSize", -1L)
                        val mimeType = header.optString("mimeType", "application/octet-stream")
                        val senderName = header.optString("senderName", "Mobile Phone")

                        val result = TvFileTransferHub.receiveIncomingStream(
                            context = context,
                            inputStream = rawIn,
                            rawFileName = fileName,
                            expectedSizeBytes = fileSize,
                            mimeType = mimeType,
                            senderName = senderName
                        )
                        val resp = result.fold(
                            onSuccess = { saved ->
                                JSONObject().apply {
                                    put("success", true)
                                    put("id", saved.id)
                                    put("fileName", saved.name)
                                    put("sizeBytes", saved.sizeBytes)
                                    put("savedLocation", "${saved.savedLocationLabel}/${saved.name}")
                                }
                            },
                            onFailure = { err ->
                                JSONObject().apply {
                                    put("success", false)
                                    put("error", err.message ?: "Turbo receive failed")
                                }
                            }
                        )
                        writeJsonLine(rawOut, resp)
                    }

                    "INIT_MULTI" -> {
                        val fileName = header.optString("fileName", "SharedFile_${System.currentTimeMillis()}")
                        val fileSize = header.optLong("fileSize", -1L)
                        val mimeType = header.optString("mimeType", "application/octet-stream")
                        val senderName = header.optString("senderName", "Mobile Phone")

                        val session = TvFileTransferHub.beginMultiStreamSession(
                            context = context,
                            rawFileName = fileName,
                            expectedSizeBytes = fileSize,
                            mimeType = mimeType,
                            senderName = senderName
                        )
                        val resp = if (session != null) {
                            JSONObject().apply {
                                put("success", true)
                                put("supportsMulti", true)
                                put("sessionId", session)
                            }
                        } else {
                            JSONObject().apply {
                                put("success", true)
                                put("supportsMulti", false)
                            }
                        }
                        writeJsonLine(rawOut, resp)
                    }

                    "CHUNK" -> {
                        val sessionId = header.optString("sessionId", "")
                        val offset = header.optLong("offset", -1L)
                        val length = header.optLong("length", -1L)

                        val result = TvFileTransferHub.receiveMultiStreamChunk(
                            sessionId = sessionId,
                            inputStream = rawIn,
                            offset = offset,
                            length = length
                        )
                        val resp = result.fold(
                            onSuccess = { written ->
                                JSONObject().apply {
                                    put("success", true)
                                    put("bytes", written)
                                }
                            },
                            onFailure = { err ->
                                JSONObject().apply {
                                    put("success", false)
                                    put("error", err.message ?: "Chunk write failed")
                                }
                            }
                        )
                        writeJsonLine(rawOut, resp)
                    }

                    "COMMIT_MULTI" -> {
                        val sessionId = header.optString("sessionId", "")
                        val result = TvFileTransferHub.commitMultiStreamSession(context, sessionId)
                        val resp = result.fold(
                            onSuccess = { saved ->
                                JSONObject().apply {
                                    put("success", true)
                                    put("id", saved.id)
                                    put("fileName", saved.name)
                                    put("sizeBytes", saved.sizeBytes)
                                    put("savedLocation", "${saved.savedLocationLabel}/${saved.name}")
                                }
                            },
                            onFailure = { err ->
                                JSONObject().apply {
                                    put("success", false)
                                    put("error", err.message ?: "Commit failed")
                                }
                            }
                        )
                        writeJsonLine(rawOut, resp)
                    }

                    "ABORT_MULTI" -> {
                        val sessionId = header.optString("sessionId", "")
                        TvFileTransferHub.abortMultiStreamSession(context, sessionId)
                        writeJsonLine(rawOut, JSONObject().apply { put("success", true) })
                    }

                    else -> {
                        writeJsonLine(rawOut, JSONObject().apply {
                            put("success", false)
                            put("error", "Unknown op: $op")
                        })
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Turbo client handler error: ${e.message}")
            }
        }
    }

    /**
     * Reads a single '\n'-terminated UTF-8 header line directly from the raw socket InputStream
     * without buffering ahead into the binary file payload.
     */
    private fun readHeaderLine(input: InputStream): String? {
        val baos = ByteArrayOutputStream(256)
        var count = 0
        while (count < MAX_HEADER_BYTES) {
            val b = input.read()
            if (b == -1) return null
            if (b == '\n'.code) {
                return baos.toString(StandardCharsets.UTF_8.name()).trim()
            }
            if (b != '\r'.code) {
                baos.write(b)
            }
            count++
        }
        return null
    }

    private fun writeJsonLine(output: java.io.OutputStream, json: JSONObject) {
        val bytes = (json.toString() + "\n").toByteArray(StandardCharsets.UTF_8)
        output.write(bytes)
        output.flush()
    }

    companion object {
        private const val TAG = "TvTurboTransferServer"
        const val DEFAULT_TURBO_PORT = 8089
        private const val SOCKET_RCV_BUF_BYTES = 4 * 1024 * 1024
        private const val MAX_HEADER_BYTES = 16 * 1024
    }
}
