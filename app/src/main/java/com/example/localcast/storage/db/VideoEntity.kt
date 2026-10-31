package com.example.localcast.storage.db

import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType

data class VideoEntity(
    val id: String,
    val mediaStoreId: Long,
    val title: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val mimeType: String,
    val resolution: String,
    val contentUri: String,
    val folderName: String,
    val dateAddedSec: Long,
    val dateModifiedSec: Long,
    val isAuthorized: Boolean = true,
    val relativePath: String = ""
) {
    fun toMediaItem(): MediaItem {
        return MediaItem(
            id = id,
            name = title,
            type = MediaType.VIDEO,
            sizeBytes = sizeBytes,
            durationMs = durationMs,
            resolution = resolution.ifEmpty { "1080p" },
            mimeType = mimeType.ifEmpty { "video/mp4" },
            folderName = folderName.ifEmpty { "Camera Videos" },
            format = mimeType.substringAfterLast("/", "MP4").uppercase(),
            contentUri = contentUri
        )
    }

    companion object {
        fun fromMediaItem(item: MediaItem, mediaStoreId: Long = 0L): VideoEntity {
            return VideoEntity(
                id = item.id,
                mediaStoreId = mediaStoreId,
                title = item.name,
                durationMs = item.durationMs,
                sizeBytes = item.sizeBytes,
                mimeType = item.mimeType,
                resolution = item.resolution,
                contentUri = item.contentUri ?: "",
                folderName = item.folderName,
                dateAddedSec = System.currentTimeMillis() / 1000,
                dateModifiedSec = System.currentTimeMillis() / 1000,
                isAuthorized = true
            )
        }
    }
}
