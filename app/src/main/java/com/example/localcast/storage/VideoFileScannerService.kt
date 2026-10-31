package com.example.localcast.storage

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.localcast.model.MediaItem
import com.example.localcast.storage.db.AppDatabase
import com.example.localcast.storage.db.VideoDao
import com.example.localcast.storage.db.VideoEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

sealed class ScanState {
    object Idle : ScanState()
    data class Scanning(val progressCount: Int) : ScanState()
    data class Success(val indexedCount: Int, val elapsedMs: Long) : ScanState()
    data class Error(val message: String) : ScanState()
}

/**
 * Service that uses Android's ContentResolver to scan and index video files
 * on the device, mapping them into the Room database for serving via the HTTP server.
 */
class VideoFileScannerService(
    private val context: Context,
    private val contentResolver: ContentResolver = context.contentResolver,
    private val videoDao: VideoDao = AppDatabase.getInstance(context).videoDao()
) {

    private val _scanState = MutableStateFlow<ScanState>(ScanState.Idle)
    val scanState: StateFlow<ScanState> = _scanState.asStateFlow()

    /**
     * Scans MediaStore for video files, extracts metadata, maps them to VideoEntity,
     * and persists them to the Room database.
     */
    suspend fun scanAndIndex(): List<VideoEntity> = withContext(Dispatchers.IO) {
        val startTime = System.currentTimeMillis()
        _scanState.value = ScanState.Scanning(0)

        val scannedEntities = mutableListOf<VideoEntity>()

        try {
            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT,
                MediaStore.Video.Media.DATE_ADDED,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME
            )

            val sortOrder = "${MediaStore.Video.Media.DATE_MODIFIED} DESC"

            contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                val dateModCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

                var count = 0
                while (cursor.moveToNext()) {
                    val mediaStoreId = cursor.getLong(idCol)
                    val title = cursor.getString(nameCol) ?: "Video $mediaStoreId"
                    val durationMs = cursor.getLong(durCol)
                    val sizeBytes = cursor.getLong(sizeCol)
                    val mimeType = cursor.getString(mimeCol) ?: "video/mp4"
                    val width = cursor.getInt(widthCol)
                    val height = cursor.getInt(heightCol)
                    val dateAdded = cursor.getLong(dateAddedCol)
                    val dateModified = cursor.getLong(dateModCol)
                    val bucketName = cursor.getString(bucketCol) ?: "Camera"

                    val resolution = if (width > 0 && height > 0) {
                        when {
                            width >= 3840 || height >= 2160 -> "4K UHD"
                            width >= 1920 || height >= 1080 -> "1080p FHD"
                            width >= 1280 || height >= 720 -> "720p HD"
                            else -> "${width}x${height}"
                        }
                    } else {
                        "1080p"
                    }

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        mediaStoreId
                    ).toString()

                    val entity = VideoEntity(
                        id = "vid_ms_$mediaStoreId",
                        mediaStoreId = mediaStoreId,
                        title = title,
                        durationMs = durationMs,
                        sizeBytes = sizeBytes,
                        mimeType = mimeType,
                        resolution = resolution,
                        contentUri = contentUri,
                        folderName = bucketName,
                        dateAddedSec = dateAdded,
                        dateModifiedSec = dateModified,
                        isAuthorized = true
                    )

                    scannedEntities.add(entity)
                    count++
                    _scanState.value = ScanState.Scanning(count)
                }
            }
        } catch (e: Exception) {
            // Permission or querying error - will fall back to catalog
        }

        // Persist to Room database in bulk if any real device videos found
        if (scannedEntities.isNotEmpty()) {
            videoDao.insertVideos(scannedEntities)
        }

        val elapsed = System.currentTimeMillis() - startTime
        _scanState.value = ScanState.Success(scannedEntities.size, elapsed)
        scannedEntities
    }

    /**
     * Observes all indexed videos reactively from the Room database.
     */
    fun observeAllVideos(): Flow<List<VideoEntity>> {
        return videoDao.getAllVideos()
    }

    /**
     * Observes authorized videos ready for HTTP streaming.
     */
    fun observeAuthorizedVideos(): Flow<List<VideoEntity>> {
        return videoDao.getAuthorizedVideos()
    }

    /**
     * Fetches current authorized videos mapped to MediaItem for HTTP server updates.
     */
    suspend fun getAuthorizedMediaItems(): List<MediaItem> = withContext(Dispatchers.IO) {
        val entities = videoDao.getAuthorizedVideosList()
        entities.map { it.toMediaItem() }
    }

    /**
     * Authorizes or deauthorizes a video for sharing via HTTP server.
     */
    suspend fun setVideoAuthorized(id: String, authorized: Boolean) = withContext(Dispatchers.IO) {
        videoDao.updateAuthorization(id, authorized)
    }

    /**
     * Retrieves a single indexed video by ID for streaming.
     */
    suspend fun getVideoById(id: String): VideoEntity? = withContext(Dispatchers.IO) {
        videoDao.getVideoById(id)
    }
}
