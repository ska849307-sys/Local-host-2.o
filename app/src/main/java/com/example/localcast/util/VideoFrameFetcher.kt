package com.example.localcast.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Size
import coil.ImageLoader
import coil.decode.DataSource
import coil.fetch.DrawableResult
import coil.fetch.FetchResult
import coil.fetch.Fetcher
import coil.request.Options
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Built-in Video Frame Fetcher for Coil.
 * Enables zero-dependency video thumbnail rendering in Jetpack Compose AsyncImage
 * for all device local video content:// and file:// URIs.
 */
class VideoFrameFetcher(
    private val context: Context,
    private val data: Uri
) : Fetcher {

    override suspend fun fetch(): FetchResult? = withContext(Dispatchers.IO) {
        val bitmap = extractVideoFrame(context, data)
        if (bitmap != null) {
            DrawableResult(
                drawable = BitmapDrawable(context.resources, bitmap),
                isSampled = false,
                dataSource = DataSource.DISK
            )
        } else {
            null
        }
    }

    class Factory(private val context: Context) : Fetcher.Factory<Uri> {
        override fun create(data: Uri, options: Options, imageLoader: ImageLoader): Fetcher? {
            val scheme = data.scheme
            val str = data.toString().lowercase()
            val isVideo = (scheme == "content" || scheme == "file") &&
                    (str.contains("video") || str.endsWith(".mp4") || str.endsWith(".mkv") ||
                            str.endsWith(".avi") || str.endsWith(".mov") || str.endsWith(".3gp") ||
                            str.endsWith(".webm") || str.endsWith(".ts"))
            return if (isVideo) VideoFrameFetcher(context, data) else null
        }
    }

    companion object {
        fun extractVideoFrame(context: Context, uri: Uri): Bitmap? {
            // Android Q+ hardware MediaStore thumbnail
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content") {
                try {
                    val bmp = context.contentResolver.loadThumbnail(uri, Size(512, 288), null)
                    if (bmp != null) return bmp
                } catch (_: Throwable) {}
            }

            // Universal MediaMetadataRetriever fallback
            var retriever: MediaMetadataRetriever? = null
            var pfd: ParcelFileDescriptor? = null
            try {
                retriever = MediaMetadataRetriever()
                if (uri.scheme == "content") {
                    pfd = context.contentResolver.openFileDescriptor(uri, "r")
                    if (pfd != null) {
                        retriever.setDataSource(pfd.fileDescriptor)
                    } else {
                        retriever.setDataSource(context, uri)
                    }
                } else {
                    retriever.setDataSource(uri.path)
                }

                var bmp: Bitmap? = null
                try {
                    bmp = retriever.getFrameAtTime(1_500_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } catch (_: Throwable) {}

                if (bmp == null) {
                    try {
                        bmp = retriever.frameAtTime
                    } catch (_: Throwable) {}
                }
                return bmp
            } catch (_: Throwable) {
                return null
            } finally {
                try { retriever?.release() } catch (_: Throwable) {}
                try { pfd?.close() } catch (_: Throwable) {}
            }
        }
    }
}
