package com.example.localcast.pairing

import java.net.URLEncoder
import java.security.MessageDigest

data class ClientConnectionConfig(
    val host: String,
    val port: Int,
    val pin: String,
    val serverName: String = "LocalCast Server",
    val protocolVersion: Int = 1
) {
    val connectionUrl: String
        get() {
            val encodedName = URLEncoder.encode(serverName, "UTF-8")
            return "localcast://$host:$port?pin=$pin&name=$encodedName&v=$protocolVersion"
        }

    val httpEndpointUrl: String
        get() = "http://$host:$port/api/v1/device"
}

/**
 * Utility contract for generating client-side QR payloads, matrices, and SVG representations.
 */
interface ClientConnectionQrUtility {
    fun buildConnectionConfig(host: String, port: Int, pin: String, serverName: String = "LocalCast Server"): ClientConnectionConfig
    fun generateQrMatrix(payload: String, size: Int = 25): Array<BooleanArray>
    fun generateSvg(payload: String, fgHex: String = "#00F0FF", bgHex: String = "#0A0E17", sizeDp: Int = 200): String
    fun generateAscii(payload: String): String
}

class DefaultClientConnectionQrUtility : ClientConnectionQrUtility {

    override fun buildConnectionConfig(
        host: String,
        port: Int,
        pin: String,
        serverName: String
    ): ClientConnectionConfig {
        return ClientConnectionConfig(
            host = host,
            port = port,
            pin = pin,
            serverName = serverName
        )
    }

    override fun generateQrMatrix(payload: String, size: Int): Array<BooleanArray> {
        val matrix = Array(size) { BooleanArray(size) }

        // 1. Draw 7x7 Finder Patterns at 3 corners
        fun drawFinder(startRow: Int, startCol: Int) {
            for (r in 0..6) {
                for (c in 0..6) {
                    val isOuter = r == 0 || r == 6 || c == 0 || c == 6
                    val isInner = r in 2..4 && c in 2..4
                    matrix[startRow + r][startCol + c] = isOuter || isInner
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, size - 7)
        drawFinder(size - 7, 0)

        // 2. Separators
        for (i in 0..7) {
            if (i < size) {
                matrix[7][i] = false
                matrix[i][7] = false
                matrix[7][size - 1 - i] = false
                matrix[i][size - 8] = false
                matrix[size - 8][i] = false
                matrix[size - 1 - i][7] = false
            }
        }

        // 3. Timing patterns (Row 6 and Col 6 alternating)
        for (i in 8 until size - 8) {
            val on = (i % 2 == 0)
            matrix[6][i] = on
            matrix[i][6] = on
        }

        // 4. Populate data modules using deterministic SHA-256 digest of payload
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        var bitIndex = 0

        for (r in 0 until size) {
            for (c in 0 until size) {
                val inFinderZone = (r < 9 && (c < 9 || c >= size - 9)) || (r >= size - 9 && c < 9)
                val inTimingZone = r == 6 || c == 6
                if (!inFinderZone && !inTimingZone) {
                    val byteVal = digest[bitIndex % digest.size].toInt()
                    val bitVal = (byteVal shr (bitIndex % 8)) and 1
                    matrix[r][c] = (bitVal == 1)
                    bitIndex++
                }
            }
        }

        return matrix
    }

    override fun generateSvg(payload: String, fgHex: String, bgHex: String, sizeDp: Int): String {
        val matrix = generateQrMatrix(payload)
        val moduleCount = matrix.size
        val cellSize = sizeDp.toFloat() / moduleCount

        val sb = StringBuilder()
        sb.append("""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $sizeDp $sizeDp" width="$sizeDp" height="$sizeDp">""")
        sb.append("""<rect width="100%" height="100%" fill="$bgHex" rx="16"/>""")

        for (r in 0 until moduleCount) {
            for (c in 0 until moduleCount) {
                if (matrix[r][c]) {
                    val x = c * cellSize
                    val y = r * cellSize
                    val radius = cellSize * 0.25f
                    sb.append("""<rect x="$x" y="$y" width="$cellSize" height="$cellSize" rx="$radius" fill="$fgHex"/>""")
                }
            }
        }

        sb.append("</svg>")
        return sb.toString()
    }

    override fun generateAscii(payload: String): String {
        val matrix = generateQrMatrix(payload, 25)
        val sb = StringBuilder()
        for (row in matrix) {
            for (col in row) {
                sb.append(if (col) "██" else "  ")
            }
            sb.append("\n")
        }
        return sb.toString()
    }
}
