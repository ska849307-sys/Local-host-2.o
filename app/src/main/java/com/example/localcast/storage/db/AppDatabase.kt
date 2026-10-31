package com.example.localcast.storage.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.localcast.model.PlaybackProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION), VideoDao {

    private val _videosFlow = MutableStateFlow<List<VideoEntity>>(emptyList())

    init {
        reloadFromDb()
    }

    private fun reloadFromDb() {
        try {
            val db = writableDatabase
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS playback_history (
                    videoKey TEXT PRIMARY KEY NOT NULL,
                    videoId TEXT NOT NULL,
                    videoName TEXT NOT NULL,
                    positionMs INTEGER NOT NULL,
                    durationMs INTEGER NOT NULL,
                    lastPlayedTimestamp INTEGER NOT NULL,
                    thumbnailUri TEXT,
                    resolution TEXT NOT NULL,
                    sizeBytes INTEGER NOT NULL,
                    completed INTEGER NOT NULL
                )
                """.trimIndent()
            )
            val list = queryAllFromDb()
            _videosFlow.value = list
        } catch (_: Exception) {
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS indexed_videos (
                id TEXT PRIMARY KEY NOT NULL,
                mediaStoreId INTEGER NOT NULL,
                title TEXT NOT NULL,
                durationMs INTEGER NOT NULL,
                sizeBytes INTEGER NOT NULL,
                mimeType TEXT NOT NULL,
                resolution TEXT NOT NULL,
                contentUri TEXT NOT NULL,
                folderName TEXT NOT NULL,
                dateAddedSec INTEGER NOT NULL,
                dateModifiedSec INTEGER NOT NULL,
                isAuthorized INTEGER NOT NULL,
                relativePath TEXT NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS playback_history (
                videoKey TEXT PRIMARY KEY NOT NULL,
                videoId TEXT NOT NULL,
                videoName TEXT NOT NULL,
                positionMs INTEGER NOT NULL,
                durationMs INTEGER NOT NULL,
                lastPlayedTimestamp INTEGER NOT NULL,
                thumbnailUri TEXT,
                resolution TEXT NOT NULL,
                sizeBytes INTEGER NOT NULL,
                completed INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS playback_history (
                videoKey TEXT PRIMARY KEY NOT NULL,
                videoId TEXT NOT NULL,
                videoName TEXT NOT NULL,
                positionMs INTEGER NOT NULL,
                durationMs INTEGER NOT NULL,
                lastPlayedTimestamp INTEGER NOT NULL,
                thumbnailUri TEXT,
                resolution TEXT NOT NULL,
                sizeBytes INTEGER NOT NULL,
                completed INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    fun videoDao(): VideoDao = this

    override fun getAllVideos(): Flow<List<VideoEntity>> = _videosFlow.asStateFlow()

    override fun getAuthorizedVideos(): Flow<List<VideoEntity>> {
        return _videosFlow.map { list -> list.filter { it.isAuthorized } }
    }

    override suspend fun getAuthorizedVideosList(): List<VideoEntity> = withContext(Dispatchers.IO) {
        queryAllFromDb().filter { it.isAuthorized }
    }

    override suspend fun getVideoById(id: String): VideoEntity? = withContext(Dispatchers.IO) {
        val db = readableDatabase
        db.query(
            "indexed_videos",
            null,
            "id = ?",
            arrayOf(id),
            null,
            null,
            null,
            "1"
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                cursorToEntity(cursor)
            } else {
                null
            }
        }
    }

    override suspend fun insertVideos(videos: List<VideoEntity>) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (video in videos) {
                val cv = entityToContentValues(video)
                db.insertWithOnConflict(
                    "indexed_videos",
                    null,
                    cv,
                    SQLiteDatabase.CONFLICT_REPLACE
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        reloadFromDb()
    }

    override suspend fun insertVideo(video: VideoEntity) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val cv = entityToContentValues(video)
        db.insertWithOnConflict("indexed_videos", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        reloadFromDb()
    }

    override suspend fun updateAuthorization(id: String, authorized: Boolean) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("isAuthorized", if (authorized) 1 else 0)
        }
        db.update("indexed_videos", cv, "id = ?", arrayOf(id))
        reloadFromDb()
    }

    override suspend fun deletePrunedVideos(currentIds: List<String>) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        if (currentIds.isEmpty()) {
            db.delete("indexed_videos", null, null)
        } else {
            val placeholders = currentIds.joinToString(",") { "?" }
            db.delete("indexed_videos", "id NOT IN ($placeholders)", currentIds.toTypedArray())
        }
        reloadFromDb()
    }

    override suspend fun clearAll() = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.delete("indexed_videos", null, null)
        reloadFromDb()
    }

    override suspend fun getVideoCount(): Int = withContext(Dispatchers.IO) {
        val db = readableDatabase
        db.rawQuery("SELECT COUNT(*) FROM indexed_videos", null).use { cursor ->
            if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    private fun queryAllFromDb(): List<VideoEntity> {
        val db = readableDatabase
        val list = mutableListOf<VideoEntity>()
        db.query(
            "indexed_videos",
            null,
            null,
            null,
            null,
            null,
            "dateAddedSec DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(cursorToEntity(cursor))
            }
        }
        return list
    }

    private fun cursorToEntity(cursor: Cursor): VideoEntity {
        return VideoEntity(
            id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
            mediaStoreId = cursor.getLong(cursor.getColumnIndexOrThrow("mediaStoreId")),
            title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
            durationMs = cursor.getLong(cursor.getColumnIndexOrThrow("durationMs")),
            sizeBytes = cursor.getLong(cursor.getColumnIndexOrThrow("sizeBytes")),
            mimeType = cursor.getString(cursor.getColumnIndexOrThrow("mimeType")),
            resolution = cursor.getString(cursor.getColumnIndexOrThrow("resolution")),
            contentUri = cursor.getString(cursor.getColumnIndexOrThrow("contentUri")),
            folderName = cursor.getString(cursor.getColumnIndexOrThrow("folderName")),
            dateAddedSec = cursor.getLong(cursor.getColumnIndexOrThrow("dateAddedSec")),
            dateModifiedSec = cursor.getLong(cursor.getColumnIndexOrThrow("dateModifiedSec")),
            isAuthorized = cursor.getInt(cursor.getColumnIndexOrThrow("isAuthorized")) == 1,
            relativePath = cursor.getString(cursor.getColumnIndexOrThrow("relativePath"))
        )
    }

    private fun entityToContentValues(video: VideoEntity): ContentValues {
        return ContentValues().apply {
            put("id", video.id)
            put("mediaStoreId", video.mediaStoreId)
            put("title", video.title)
            put("durationMs", video.durationMs)
            put("sizeBytes", video.sizeBytes)
            put("mimeType", video.mimeType)
            put("resolution", video.resolution)
            put("contentUri", video.contentUri)
            put("folderName", video.folderName)
            put("dateAddedSec", video.dateAddedSec)
            put("dateModifiedSec", video.dateModifiedSec)
            put("isAuthorized", if (video.isAuthorized) 1 else 0)
            put("relativePath", video.relativePath)
        }
    }

    suspend fun savePlaybackProgress(progress: PlaybackProgress) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("videoKey", progress.videoKey)
            put("videoId", progress.videoId)
            put("videoName", progress.videoName)
            put("positionMs", progress.positionMs)
            put("durationMs", progress.durationMs)
            put("lastPlayedTimestamp", progress.lastPlayedTimestamp)
            put("thumbnailUri", progress.thumbnailUri ?: "")
            put("resolution", progress.resolution)
            put("sizeBytes", progress.sizeBytes)
            put("completed", if (progress.isCompleted) 1 else 0)
        }
        db.insertWithOnConflict("playback_history", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    suspend fun getAllPlaybackHistory(): List<PlaybackProgress> = withContext(Dispatchers.IO) {
        val db = readableDatabase
        val list = mutableListOf<PlaybackProgress>()
        try {
            db.query(
                "playback_history",
                null,
                null,
                null,
                null,
                null,
                "lastPlayedTimestamp DESC"
            ).use { cursor ->
                val keyIdx = cursor.getColumnIndex("videoKey")
                val idIdx = cursor.getColumnIndex("videoId")
                val nameIdx = cursor.getColumnIndex("videoName")
                val posIdx = cursor.getColumnIndex("positionMs")
                val durIdx = cursor.getColumnIndex("durationMs")
                val timeIdx = cursor.getColumnIndex("lastPlayedTimestamp")
                val thumbIdx = cursor.getColumnIndex("thumbnailUri")
                val resIdx = cursor.getColumnIndex("resolution")
                val sizeIdx = cursor.getColumnIndex("sizeBytes")
                val compIdx = cursor.getColumnIndex("completed")

                while (cursor.moveToNext()) {
                    list.add(
                        PlaybackProgress(
                            videoKey = cursor.getString(keyIdx),
                            videoId = cursor.getString(idIdx),
                            videoName = cursor.getString(nameIdx),
                            positionMs = cursor.getLong(posIdx),
                            durationMs = cursor.getLong(durIdx),
                            lastPlayedTimestamp = cursor.getLong(timeIdx),
                            thumbnailUri = cursor.getString(thumbIdx).ifEmpty { null },
                            resolution = cursor.getString(resIdx),
                            sizeBytes = cursor.getLong(sizeIdx),
                            isCompleted = cursor.getInt(compIdx) == 1
                        )
                    )
                }
            }
        } catch (_: Exception) {}
        list
    }

    suspend fun deletePlaybackProgress(videoKey: String) = withContext(Dispatchers.IO) {
        val db = writableDatabase
        try {
            db.delete("playback_history", "videoKey = ? OR videoId = ?", arrayOf(videoKey, videoKey))
        } catch (_: Exception) {}
    }

    suspend fun clearAllPlaybackHistory() = withContext(Dispatchers.IO) {
        val db = writableDatabase
        try {
            db.delete("playback_history", null, null)
        } catch (_: Exception) {}
    }

    companion object {
        private const val DATABASE_NAME = "localcast_database.db"
        private const val DATABASE_VERSION = 2

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}

