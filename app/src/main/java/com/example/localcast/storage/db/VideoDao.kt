package com.example.localcast.storage.db

import kotlinx.coroutines.flow.Flow

interface VideoDao {

    fun getAllVideos(): Flow<List<VideoEntity>>

    suspend fun getVideoById(id: String): VideoEntity?

    fun getAuthorizedVideos(): Flow<List<VideoEntity>>

    suspend fun getAuthorizedVideosList(): List<VideoEntity>

    suspend fun insertVideos(videos: List<VideoEntity>)

    suspend fun insertVideo(video: VideoEntity)

    suspend fun updateAuthorization(id: String, authorized: Boolean)

    suspend fun deletePrunedVideos(currentIds: List<String>)

    suspend fun clearAll()

    suspend fun getVideoCount(): Int
}
