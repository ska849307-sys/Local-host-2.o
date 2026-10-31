package com.example.localcast.data

import com.example.localcast.model.MediaFolder
import com.example.localcast.model.MediaItem

/**
 * Catalog for real device media. Fake/sample mock media removed per user request.
 */
object SampleMediaCatalog {
    val sampleFolders: List<MediaFolder> = emptyList()
    val sampleVideos: List<MediaItem> = emptyList()
    val samplePhotos: List<MediaItem> = emptyList()
    val sampleMusic: List<MediaItem> = emptyList()
    val sampleDownloads: List<MediaItem> = emptyList()
    val sampleDocuments: List<MediaItem> = emptyList()

    fun getAllSampleItems(): List<MediaItem> = emptyList()
}
