package com.example.localcast.subtitle

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.zip.ZipInputStream

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val text: String
)

/**
 * Fast, dependency-free external subtitle parser supporting SRT, WebVTT (.vtt),
 * ASS/SSA (.ass/.ssa), and ZIP archives containing subtitle files.
 */
object SubtitleParser {

    private const val MAX_UNCOMPRESSED_BYTES = 5 * 1024 * 1024 // 5 MB safety limit

    private val SRT_VTT_TIME_REGEX = Regex(
        """(?:(\d{1,2}):)?(\d{1,2}):(\d{2})[.,](\d{1,3})\s*-->\s*(?:(\d{1,2}):)?(\d{1,2}):(\d{2})[.,](\d{1,3})"""
    )

    private val ASS_TIME_REGEX = Regex("""(\d+):(\d{2}):(\d{2})[.,](\d{1,3})""")
    private val HTML_TAG_REGEX = Regex("""</?[a-zA-Z][^>]*>""")
    private val ASS_TAG_REGEX = Regex("""\{[^}]*\}""")

    fun parseBytes(rawBytes: ByteArray, fileName: String = ""): Pair<String, List<SubtitleCue>> {
        if (rawBytes.isEmpty()) return fileName to emptyList()

        val isZip = fileName.endsWith(".zip", ignoreCase = true) ||
            (rawBytes.size >= 4 &&
                rawBytes[0] == 0x50.toByte() &&
                rawBytes[1] == 0x4B.toByte() &&
                rawBytes[2] == 0x03.toByte() &&
                rawBytes[3] == 0x04.toByte())

        val (effectiveName, contentBytes) = if (isZip) {
            extractSubtitleFromZip(rawBytes) ?: return fileName to emptyList()
        } else {
            fileName to rawBytes
        }

        val text = decodeTextSmart(contentBytes)
        val cues = parseText(text, effectiveName)
        return effectiveName to cues
    }

    fun parseText(rawText: String, fileName: String = ""): List<SubtitleCue> {
        val cleaned = rawText
            .removePrefix("\uFEFF")
            .replace("\r\n", "\n")
            .replace("\r", "\n")
            .trim()
        if (cleaned.isEmpty()) return emptyList()

        val lowerName = fileName.lowercase(Locale.US)
        val cues = when {
            lowerName.endsWith(".ass") || lowerName.endsWith(".ssa") ||
                (cleaned.contains("[Events]") && cleaned.contains("Dialogue:")) -> parseAss(cleaned)
            else -> parseSrtOrVtt(cleaned)
        }
        return cues.sortedBy { it.startMs }
    }

    /**
     * Looks up all subtitle cues visible at [positionMs] with timing shift [offsetMs].
     * Positive [offsetMs] (+500ms) delays subtitles (shows them later / "Aage").
     * Negative [offsetMs] (-500ms) advances subtitles (shows them earlier / "Piche").
     */
    fun findActiveSubtitleText(
        cues: List<SubtitleCue>,
        positionMs: Long,
        offsetMs: Long
    ): String? {
        if (cues.isEmpty()) return null
        val lookupMs = positionMs - offsetMs
        if (lookupMs < 0L) return null

        // Binary search for the last cue whose startMs <= lookupMs
        var lo = 0
        var hi = cues.lastIndex
        var candidateIdx = -1
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (cues[mid].startMs <= lookupMs) {
                candidateIdx = mid
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        if (candidateIdx < 0) return null

        // Walk back a small window to capture any overlapping simultaneous cues
        val activeLines = ArrayList<String>(2)
        val startScan = (candidateIdx - 8).coerceAtLeast(0)
        for (i in startScan..candidateIdx) {
            val cue = cues[i]
            if (lookupMs >= cue.startMs && lookupMs <= cue.endMs) {
                activeLines.add(cue.text)
            }
        }
        if (activeLines.isEmpty()) return null
        return activeLines.joinToString("\n")
    }

    fun formatOffsetMs(offsetMs: Long): String {
        if (offsetMs == 0L) return "0.0s"
        val sign = if (offsetMs > 0L) "+" else "-"
        val absSeconds = kotlin.math.abs(offsetMs) / 1000.0
        return String.format(Locale.US, "%s%.1fs", sign, absSeconds)
    }

    private fun parseSrtOrVtt(text: String): List<SubtitleCue> {
        val lines = text.split("\n")
        val result = ArrayList<SubtitleCue>()
        var i = 0
        while (i < lines.size) {
            val line = lines[i].trim()
            val match = SRT_VTT_TIME_REGEX.find(line)
            if (match != null) {
                val startMs = parseTimestampParts(
                    match.groupValues[1],
                    match.groupValues[2],
                    match.groupValues[3],
                    match.groupValues[4]
                )
                val endMs = parseTimestampParts(
                    match.groupValues[5],
                    match.groupValues[6],
                    match.groupValues[7],
                    match.groupValues[8]
                )
                i++
                val body = StringBuilder()
                while (i < lines.size) {
                    val bodyLine = lines[i]
                    if (bodyLine.isBlank()) {
                        i++
                        break
                    }
                    // Guard against missing blank line before next cue
                    if (SRT_VTT_TIME_REGEX.containsMatchIn(bodyLine)) {
                        break
                    }
                    if (body.isNotEmpty()) body.append('\n')
                    body.append(bodyLine.trim())
                    i++
                }
                val formatted = cleanCueText(body.toString())
                if (formatted.isNotEmpty() && endMs > startMs) {
                    result.add(SubtitleCue(startMs = startMs, endMs = endMs, text = formatted))
                }
            } else {
                i++
            }
        }
        return result
    }

    private fun parseAss(text: String): List<SubtitleCue> {
        val result = ArrayList<SubtitleCue>()
        val lines = text.split("\n")
        var startIdx = 1
        var endIdx = 2
        var textIdx = 9

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.startsWith("Format:", ignoreCase = true)) {
                val cols = line.substringAfter(":").split(",").map { it.trim().lowercase(Locale.US) }
                val s = cols.indexOf("start")
                val e = cols.indexOf("end")
                val t = cols.indexOf("text")
                if (s >= 0 && e >= 0 && t >= 0) {
                    startIdx = s
                    endIdx = e
                    textIdx = t
                }
            } else if (line.startsWith("Dialogue:", ignoreCase = true)) {
                val payload = line.substringAfter(":").trim()
                val parts = payload.split(",", limit = textIdx + 1)
                if (parts.size > textIdx) {
                    val startMs = parseAssTime(parts[startIdx].trim())
                    val endMs = parseAssTime(parts[endIdx].trim())
                    val dialogue = cleanCueText(
                        parts[textIdx]
                            .replace("\\N", "\n")
                            .replace("\\n", "\n")
                            .replace("\\h", " ")
                    )
                    if (dialogue.isNotEmpty() && endMs > startMs) {
                        result.add(SubtitleCue(startMs = startMs, endMs = endMs, text = dialogue))
                    }
                }
            }
        }
        return result
    }

    private fun parseTimestampParts(hStr: String, mStr: String, sStr: String, msStr: String): Long {
        val h = hStr.toLongOrNull() ?: 0L
        val m = mStr.toLongOrNull() ?: 0L
        val s = sStr.toLongOrNull() ?: 0L
        val normalizedMs = when (msStr.length) {
            1 -> (msStr.toLongOrNull() ?: 0L) * 100L
            2 -> (msStr.toLongOrNull() ?: 0L) * 10L
            else -> msStr.take(3).toLongOrNull() ?: 0L
        }
        return ((h * 3600L + m * 60L + s) * 1000L) + normalizedMs
    }

    private fun parseAssTime(raw: String): Long {
        val m = ASS_TIME_REGEX.find(raw) ?: return 0L
        val h = m.groupValues[1].toLongOrNull() ?: 0L
        val min = m.groupValues[2].toLongOrNull() ?: 0L
        val sec = m.groupValues[3].toLongOrNull() ?: 0L
        val frac = m.groupValues[4]
        val ms = when (frac.length) {
            1 -> (frac.toLongOrNull() ?: 0L) * 100L
            2 -> (frac.toLongOrNull() ?: 0L) * 10L // centiseconds (standard ASS)
            else -> frac.take(3).toLongOrNull() ?: 0L
        }
        return ((h * 3600L + min * 60L + sec) * 1000L) + ms
    }

    private fun cleanCueText(raw: String): String {
        return raw
            .replace(ASS_TAG_REGEX, "")
            .replace(HTML_TAG_REGEX, "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }

    private fun decodeTextSmart(bytes: ByteArray): String {
        val utf8 = String(bytes, StandardCharsets.UTF_8)
        // If replacement characters appear excessively, fallback to Windows-1252 / ISO-8859-1
        val replacementCount = utf8.count { it == '\uFFFD' }
        return if (replacementCount > 4) {
            try {
                String(bytes, Charset.forName("windows-1252"))
            } catch (_: Exception) {
                String(bytes, StandardCharsets.ISO_8859_1)
            }
        } else {
            utf8
        }
    }

    private fun extractSubtitleFromZip(zipBytes: ByteArray): Pair<String, ByteArray>? {
        return try {
            ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    val name = entry.name.substringAfterLast('/')
                    val lower = name.lowercase(Locale.US)
                    if (!entry.isDirectory &&
                        !entry.name.contains("__MACOSX") &&
                        (lower.endsWith(".srt") || lower.endsWith(".vtt") || lower.endsWith(".ass") || lower.endsWith(".ssa"))
                    ) {
                        val out = ByteArrayOutputStream()
                        val buf = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val read = zis.read(buf)
                            if (read <= 0) break
                            total += read
                            if (total > MAX_UNCOMPRESSED_BYTES) break
                            out.write(buf, 0, read)
                        }
                        return name to out.toByteArray()
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
