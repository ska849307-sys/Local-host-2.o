package com.example.localcast.subtitle

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

data class LoadedExternalSubtitle(
    val displayName: String,
    val cues: List<SubtitleCue>,
    val offsetMs: Long = 0L
)

data class LocalSubtitleFile(
    val name: String,
    val file: File,
    val folderLabel: String
)

/**
 * Handles loading external subtitles from device storage (SAF URI), local Downloads folders,
 * direct HTTP/HTTPS URLs, and per-video persistence of both subtitle text and timing sync offset.
 */
object SubtitleManager {

    private const val PREFS_NAME = "localcast_external_subtitles_v1"
    private const val SUBTITLES_DIR = "external_subtitles"
    private const val MAX_SUBTITLE_BYTES = 5 * 1024 * 1024 // 5 MB safety cap

    private val SUPPORTED_EXTENSIONS = setOf("srt", "vtt", "ass", "ssa", "zip")

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    suspend fun loadFromUri(
        context: Context,
        uri: Uri,
        videoKey: String
    ): Result<LoadedExternalSubtitle> = withContext(Dispatchers.IO) {
        try {
            val fileName = resolveDisplayName(context, uri)
            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                readBoundedBytes(input)
            } ?: return@withContext Result.failure(IllegalStateException("Could not read subtitle file"))

            val (resolvedName, cues) = SubtitleParser.parseBytes(bytes, fileName)
            if (cues.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("No valid subtitles found in $fileName (supports .srt, .vtt, .ass, .zip)")
                )
            }

            val finalName = resolvedName.ifBlank { fileName.ifBlank { "External Subtitles.srt" } }
            persistSubtitle(context, videoKey, finalName, bytes, 0L)
            Result.success(LoadedExternalSubtitle(displayName = finalName, cues = cues, offsetMs = 0L))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadFromFile(
        context: Context,
        file: File,
        videoKey: String
    ): Result<LoadedExternalSubtitle> = withContext(Dispatchers.IO) {
        try {
            if (!file.exists() || !file.canRead()) {
                return@withContext Result.failure(IllegalStateException("Subtitle file cannot be read"))
            }
            val bytes = file.inputStream().use { readBoundedBytes(it) }
            val (resolvedName, cues) = SubtitleParser.parseBytes(bytes, file.name)
            if (cues.isEmpty()) {
                return@withContext Result.failure(
                    IllegalArgumentException("No valid subtitles found in ${file.name}")
                )
            }
            val finalName = resolvedName.ifBlank { file.name }
            persistSubtitle(context, videoKey, finalName, bytes, 0L)
            Result.success(LoadedExternalSubtitle(displayName = finalName, cues = cues, offsetMs = 0L))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadFromUrl(
        context: Context,
        rawUrl: String,
        videoKey: String
    ): Result<LoadedExternalSubtitle> = withContext(Dispatchers.IO) {
        try {
            val trimmed = rawUrl.trim()
            val parsedUri = Uri.parse(trimmed)
            val scheme = parsedUri.scheme?.lowercase(Locale.US)
            if ((scheme != "https" && scheme != "http") || parsedUri.host.isNullOrBlank()) {
                return@withContext Result.failure(
                    IllegalArgumentException("Please enter a valid http:// or https:// subtitle link")
                )
            }

            val request = Request.Builder()
                .url(trimmed)
                .header("User-Agent", "LocalCast/1.0 Android")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Download failed (HTTP ${response.code})")
                    )
                }
                val body = response.body ?: return@withContext Result.failure(
                    IllegalStateException("Empty subtitle response")
                )
                val bytes = body.byteStream().use { readBoundedBytes(it) }
                val dispositionName = response.header("Content-Disposition")
                    ?.let { Regex("""filename="?([^";]+)"?""", RegexOption.IGNORE_CASE).find(it)?.groupValues?.getOrNull(1) }
                    ?.trim()
                val urlName = parsedUri.lastPathSegment?.substringAfterLast('/')?.trim()
                val guessName = dispositionName?.takeIf { it.isNotBlank() }
                    ?: urlName?.takeIf { it.isNotBlank() }
                    ?: "Downloaded_Subtitle.srt"

                val (resolvedName, cues) = SubtitleParser.parseBytes(bytes, guessName)
                if (cues.isEmpty()) {
                    return@withContext Result.failure(
                        IllegalArgumentException("URL did not return a valid .srt, .vtt, .ass, or .zip subtitle file")
                    )
                }
                val finalName = resolvedName.ifBlank { guessName }
                persistSubtitle(context, videoKey, finalName, bytes, 0L)
                Result.success(LoadedExternalSubtitle(displayName = finalName, cues = cues, offsetMs = 0L))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreSavedSubtitle(
        context: Context,
        videoKey: String
    ): LoadedExternalSubtitle? = withContext(Dispatchers.IO) {
        try {
            val safeKey = sanitizeKey(videoKey)
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedName = prefs.getString("name_$safeKey", null) ?: return@withContext null
            val savedOffset = prefs.getLong("offset_$safeKey", 0L)
            val file = File(File(context.filesDir, SUBTITLES_DIR), "$safeKey.sub")
            if (!file.exists()) return@withContext null
            val bytes = file.inputStream().use { readBoundedBytes(it) }
            val (_, cues) = SubtitleParser.parseBytes(bytes, savedName)
            if (cues.isEmpty()) null else LoadedExternalSubtitle(savedName, cues, savedOffset)
        } catch (_: Exception) {
            null
        }
    }

    fun saveOffset(context: Context, videoKey: String, offsetMs: Long) {
        val safeKey = sanitizeKey(videoKey)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putLong("offset_$safeKey", offsetMs)
            .apply()
    }

    fun clearSavedSubtitle(context: Context, videoKey: String) {
        val safeKey = sanitizeKey(videoKey)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove("name_$safeKey")
            .remove("offset_$safeKey")
            .apply()
        runCatching {
            File(File(context.filesDir, SUBTITLES_DIR), "$safeKey.sub").delete()
        }
    }

    /**
     * Scans common Downloads and LocalCast folders for downloaded subtitle files (.srt, .vtt, .ass, .zip)
     * so users on both Phone and Android TV can pick them in 1 click without hunting through folders.
     */
    suspend fun scanLocalSubtitleFiles(context: Context): List<LocalSubtitleFile> = withContext(Dispatchers.IO) {
        val candidateDirs = linkedMapOf<File, String>()
        runCatching {
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)?.let { dir ->
                candidateDirs[dir] = "Downloads"
                candidateDirs[File(dir, "LocalCast")] = "LocalCast"
                candidateDirs[File(dir, "Subtitles")] = "Subtitles"
            }
        }
        runCatching {
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)?.let { dir ->
                candidateDirs[dir] = "App Downloads"
                candidateDirs[File(dir, "LocalCast")] = "LocalCast"
            }
        }
        runCatching {
            File(Environment.getExternalStorageDirectory(), "Subtitles").let { dir ->
                candidateDirs[dir] = "Subtitles"
            }
        }

        val seenPaths = HashSet<String>()
        val results = ArrayList<LocalSubtitleFile>()

        for ((dir, label) in candidateDirs) {
            if (!dir.exists() || !dir.isDirectory) continue
            val children = try {
                dir.listFiles()
            } catch (_: Exception) {
                null
            } ?: continue

            for (child in children) {
                if (!child.isFile || !child.canRead()) continue
                val ext = child.extension.lowercase(Locale.US)
                if (ext !in SUPPORTED_EXTENSIONS) continue
                if (child.length() <= 0L || child.length() > MAX_SUBTITLE_BYTES) continue
                val canonical = try {
                    child.canonicalPath
                } catch (_: Exception) {
                    child.absolutePath
                }
                if (seenPaths.add(canonical)) {
                    results.add(LocalSubtitleFile(name = child.name, file = child, folderLabel = label))
                }
            }
        }

        results.sortedByDescending { it.file.lastModified() }.take(40)
    }

    /**
     * Builds a clean online subtitle search URL for the current video title so users can quickly
     * download matching .srt/.zip subtitles when the video has no embedded subtitles.
     */
    fun buildSubtitleSearchUrl(rawVideoName: String): String {
        val cleanedTitle = rawVideoName
            .substringBeforeLast('.')
            .replace(Regex("""[\._\-]+"""), " ")
            .replace(Regex("""\b(1080p|720p|480p|2160p|4k|x264|x265|hevc|web-?dl|webrip|bluray|brrip|hdrip|dvdrip|aac|hindi|dual|audio|esub|hc)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .ifBlank { "movie" }
        val encoded = try {
            URLEncoder.encode("$cleanedTitle subtitle srt download", "UTF-8")
        } catch (_: Exception) {
            cleanedTitle.replace(" ", "+")
        }
        return "https://www.google.com/search?q=$encoded"
    }

    private fun persistSubtitle(
        context: Context,
        videoKey: String,
        displayName: String,
        bytes: ByteArray,
        offsetMs: Long
    ) {
        val safeKey = sanitizeKey(videoKey)
        val dir = File(context.filesDir, SUBTITLES_DIR)
        dir.mkdirs()
        File(dir, "$safeKey.sub").writeBytes(bytes)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("name_$safeKey", displayName)
            .putLong("offset_$safeKey", offsetMs)
            .apply()
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {}
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "subtitle.srt"
    }

    private fun readBoundedBytes(input: java.io.InputStream): ByteArray {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > MAX_SUBTITLE_BYTES) {
                throw IllegalArgumentException("Subtitle file is too large (max 5 MB)")
            }
            out.write(buf, 0, read)
        }
        return out.toByteArray()
    }

    private fun sanitizeKey(raw: String): String {
        return raw.hashCode().toUInt().toString(16)
    }
}
