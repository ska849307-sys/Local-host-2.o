package com.example.localcast.storage

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import com.example.localcast.model.MediaFolder
import com.example.localcast.model.MediaItem
import com.example.localcast.model.MediaType
import com.example.localcast.model.TransferItem
import com.example.localcast.model.TransferStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File

class MediaRepository(private val context: Context) {

    private val _authorizedFolders = MutableStateFlow<List<MediaFolder>>(emptyList())
    val authorizedFolders: StateFlow<List<MediaFolder>> = _authorizedFolders.asStateFlow()

    private val _mediaItems = MutableStateFlow<List<MediaItem>>(emptyList())
    val mediaItems: StateFlow<List<MediaItem>> = _mediaItems.asStateFlow()

    private val _transfers = MutableStateFlow<List<TransferItem>>(emptyList())
    val transfers: StateFlow<List<TransferItem>> = _transfers.asStateFlow()

    private val _tvDownloads = MutableStateFlow<List<MediaItem>>(emptyList())
    val tvDownloads: StateFlow<List<MediaItem>> = _tvDownloads.asStateFlow()

    init {
        loadTvDownloadedFiles()
    }

    val videoScanner = VideoFileScannerService(context)
    val indexedVideosFlow = videoScanner.observeAllVideos()

    suspend fun queryDeviceMediaStore(): List<MediaItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<MediaItem>()
        val foldersMap = mutableMapOf<String, Int>()

        // 1. Scan Real Device Videos
        try {
            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.MIME_TYPE,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME
            )
            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                    val width = cursor.getInt(widthCol)
                    val height = cursor.getInt(heightCol)
                    val resolution = if (width > 0 && height > 0) "${width}x${height}" else "HD"
                    val folder = cursor.getString(bucketCol) ?: "Videos"
                    foldersMap[folder] = (foldersMap[folder] ?: 0) + 1

                    list.add(
                        MediaItem(
                            id = "vid_dev_$id",
                            name = cursor.getString(nameCol) ?: "Video $id",
                            type = MediaType.VIDEO,
                            sizeBytes = cursor.getLong(sizeCol),
                            durationMs = cursor.getLong(durCol),
                            resolution = resolution,
                            mimeType = cursor.getString(mimeCol) ?: "video/mp4",
                            contentUri = uri.toString(),
                            thumbnailUri = uri.toString(),
                            folderName = folder,
                            format = "Real Video",
                            isSample = false
                        )
                    )
                }
            }
        } catch (_: Exception) {}

        // 2. Scan Real Device Photos
        try {
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE,
                MediaStore.Images.Media.MIME_TYPE,
                MediaStore.Images.Media.WIDTH,
                MediaStore.Images.Media.HEIGHT,
                MediaStore.Images.Media.BUCKET_DISPLAY_NAME
            )
            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                    val width = cursor.getInt(widthCol)
                    val height = cursor.getInt(heightCol)
                    val resolution = if (width > 0 && height > 0) "${width}x${height}" else ""
                    val folder = cursor.getString(bucketCol) ?: "Camera"
                    foldersMap[folder] = (foldersMap[folder] ?: 0) + 1

                    list.add(
                        MediaItem(
                            id = "img_dev_$id",
                            name = cursor.getString(nameCol) ?: "Photo $id",
                            type = MediaType.PHOTO,
                            sizeBytes = cursor.getLong(sizeCol),
                            resolution = resolution,
                            mimeType = cursor.getString(mimeCol) ?: "image/jpeg",
                            contentUri = uri.toString(),
                            thumbnailUri = uri.toString(),
                            folderName = folder,
                            format = "Real Photo",
                            isSample = false
                        )
                    )
                }
            }
        } catch (_: Exception) {}

        // 3. Scan Real Device Audio / Music
        try {
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.MIME_TYPE
            )
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Audio.Media.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                    val title = cursor.getString(titleCol) ?: cursor.getString(nameCol) ?: "Audio $id"
                    val artist = cursor.getString(artistCol) ?: "Unknown Artist"
                    val album = cursor.getString(albumCol) ?: "Music"
                    foldersMap["Music"] = (foldersMap["Music"] ?: 0) + 1

                    list.add(
                        MediaItem(
                            id = "audio_dev_$id",
                            name = title,
                            type = MediaType.AUDIO,
                            sizeBytes = cursor.getLong(sizeCol),
                            durationMs = cursor.getLong(durCol),
                            mimeType = cursor.getString(mimeCol) ?: "audio/mpeg",
                            contentUri = uri.toString(),
                            thumbnailUri = null,
                            folderName = "Music",
                            artist = artist,
                            album = album,
                            format = "Real Audio",
                            isSample = false
                        )
                    )
                }
            }
        } catch (_: Exception) {}

        // Map real device folders
        val realFolders = foldersMap.map { (name, count) ->
            MediaFolder(
                id = "folder_${name.hashCode()}",
                name = name,
                path = "/storage/emulated/0/$name",
                itemCount = count,
                isAuthorized = true
            )
        }
        if (realFolders.isNotEmpty()) {
            _authorizedFolders.value = realFolders
        }

        _mediaItems.value = list
        list
    }

    fun addPickedMedia(uri: Uri, mimeType: String, name: String, sizeBytes: Long, durationMs: Long = 0L) {
        val type = when {
            mimeType.startsWith("video/") -> MediaType.VIDEO
            mimeType.startsWith("image/") -> MediaType.PHOTO
            mimeType.startsWith("audio/") -> MediaType.AUDIO
            else -> MediaType.DOCUMENT
        }
        val item = MediaItem(
            id = "saf_picked_${System.currentTimeMillis()}",
            name = name,
            type = type,
            sizeBytes = sizeBytes,
            durationMs = durationMs,
            mimeType = mimeType,
            contentUri = uri.toString(),
            thumbnailUri = if (type == MediaType.PHOTO || type == MediaType.VIDEO) uri.toString() else null,
            folderName = "Phone Storage",
            format = mimeType.substringAfterLast("/", ""),
            isSample = false
        )
        _mediaItems.value = listOf(item) + _mediaItems.value.filter { it.contentUri != uri.toString() }
    }

    fun toggleFolderAuthorization(folderId: String) {
        _authorizedFolders.value = _authorizedFolders.value.map {
            if (it.id == folderId) it.copy(isAuthorized = !it.isAuthorized) else it
        }
    }

    fun addSafAuthorizedFolder(uri: Uri, folderName: String) {
        val newFolder = MediaFolder(
            id = "saf_${System.currentTimeMillis()}",
            name = folderName,
            path = uri.toString(),
            itemCount = 0,
            isAuthorized = true
        )
        _authorizedFolders.value = _authorizedFolders.value + newFolder
    }

    fun addTransfer(item: TransferItem) {
        _transfers.value = listOf(item) + _transfers.value.filter { it.id != item.id }
    }

    fun updateTransferProgress(id: String, transferred: Long, speed: Long, total: Long = -1L) {
        _transfers.value = _transfers.value.map {
            if (it.id == id) {
                val newTotal = if (total > 0L) total else it.totalBytes
                it.copy(
                    totalBytes = newTotal,
                    transferredBytes = transferred,
                    speedBytesPerSec = speed,
                    status = if (newTotal > 0L && transferred >= newTotal) TransferStatus.COMPLETED else TransferStatus.ACTIVE
                )
            } else it
        }
    }

    fun completeTransfer(id: String, finalSize: Long) {
        _transfers.value = _transfers.value.map {
            if (it.id == id) {
                val total = if (it.totalBytes > 0L) it.totalBytes else finalSize
                it.copy(
                    totalBytes = total,
                    transferredBytes = total,
                    speedBytesPerSec = 0L,
                    status = TransferStatus.COMPLETED
                )
            } else it
        }
    }

    fun failTransfer(id: String, errorMessage: String) {
        _transfers.value = _transfers.value.map {
            if (it.id == id) {
                it.copy(
                    status = TransferStatus.FAILED,
                    speedBytesPerSec = 0L,
                    errorMessage = errorMessage
                )
            } else it
        }
    }

    fun addTvDownloadedFile(file: File, originalItem: MediaItem) {
        val downloadedItem = originalItem.copy(
            id = "local_tv_${file.name}",
            originalId = originalItem.id,
            name = file.name,
            contentUri = Uri.fromFile(file).toString(),
            thumbnailUri = Uri.fromFile(file).toString(),
            sizeBytes = file.length(),
            folderName = "TV Movies Storage",
            format = "Downloaded Video",
            isSample = false
        )
        _tvDownloads.value = listOf(downloadedItem) + _tvDownloads.value.filter { it.name != file.name }
    }

    fun deleteTvDownloadedFile(id: String) {
        val item = _tvDownloads.value.find { it.id == id }
        if (item != null && item.contentUri != null) {
            try {
                val uri = Uri.parse(item.contentUri)
                val file = File(uri.path ?: "")
                if (file.exists()) {
                    file.delete()
                }
            } catch (_: Exception) {}
        }
        _tvDownloads.value = _tvDownloads.value.filter { it.id != id }
    }

    fun loadTvDownloadedFiles(): List<MediaItem> {
        val list = mutableListOf<MediaItem>()
        
        // 1. Scan App External Movies directory and its LocalCast subfolder
        context.getExternalFilesDir(Environment.DIRECTORY_MOVIES)?.let { moviesDir ->
            scanDirectoryForVideos(moviesDir, list)
            val sub = File(moviesDir, "LocalCast")
            if (sub.exists()) scanDirectoryForVideos(sub, list)
        }

        // 2. Scan App Internal filesDir downloads (legacy and fallback)
        val internalDir = File(context.filesDir, "downloads")
        scanDirectoryForVideos(internalDir, list)

        // 3. Scan Public Movies / LocalCast directory if readable
        try {
            val publicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "LocalCast")
            if (publicDir.exists()) {
                scanDirectoryForVideos(publicDir, list)
            }
        } catch (_: Exception) {}

        _tvDownloads.value = list
        return list
    }

    private fun scanDirectoryForVideos(dir: File, list: MutableList<MediaItem>) {
        if (!dir.exists() || !dir.isDirectory) return
        val files = dir.listFiles() ?: return
        for (file in files) {
            if (file.isFile && file.length() > 0 && !file.name.endsWith(".tmp") && !file.name.contains(".part")) {
                val ext = file.extension.lowercase()
                if (ext in listOf("mp4", "mkv", "avi", "mov", "webm", "ts", "flv", "3gp", "m4v")) {
                    if (list.none { it.name == file.name }) {
                        list.add(
                            MediaItem(
                                id = "local_tv_${file.name}",
                                name = file.name,
                                type = MediaType.VIDEO,
                                sizeBytes = file.length(),
                                durationMs = 600000L, // Fallback duration
                                resolution = "TV Local",
                                mimeType = guessMimeType(file.name),
                                contentUri = Uri.fromFile(file).toString(),
                                thumbnailUri = Uri.fromFile(file).toString(),
                                folderName = "TV Movies Storage",
                                format = "Downloaded Video",
                                isSample = false
                            )
                        )
                    }
                }
            }
        }
    }

    private fun guessMimeType(filename: String): String {
        val ext = filename.substringAfterLast('.', "").lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "video/mp4"
    }
}
