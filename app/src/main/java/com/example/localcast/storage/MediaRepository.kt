package com.example.localcast.storage

import android.content.ContentUris
import android.content.Context
import android.content.SharedPreferences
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

    private val prefs: SharedPreferences =
        context.getSharedPreferences("folder_permissions_prefs", Context.MODE_PRIVATE)

    private val _authorizedFolders = MutableStateFlow<List<MediaFolder>>(emptyList())
    val authorizedFolders: StateFlow<List<MediaFolder>> = _authorizedFolders.asStateFlow()

    private val _allScannedMediaItems = mutableListOf<MediaItem>()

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

    private fun getFolderPrefKey(folderName: String): String {
        return "folder_auth_" + folderName.trim().lowercase().replace(Regex("[^a-z0-9_]"), "_")
    }

    fun isFolderAuthorized(folderName: String): Boolean {
        val key = getFolderPrefKey(folderName)
        // Default is FALSE: if the user did not give permission, TV will NOT see it!
        return prefs.getBoolean(key, false)
    }

    suspend fun queryDeviceMediaStore(): List<MediaItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<MediaItem>()
        val foldersMap = mutableMapOf<String, Int>()

        // 1. Scan Real Device Videos safely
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
                val idCol = cursor.getColumnIndex(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
                val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
                val mimeCol = cursor.getColumnIndex(MediaStore.Video.Media.MIME_TYPE)
                val widthCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
                val heightCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
                val bucketCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    try {
                        val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                        val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                        val width = if (widthCol >= 0) cursor.getInt(widthCol) else 0
                        val height = if (heightCol >= 0) cursor.getInt(heightCol) else 0
                        val resolution = if (width > 0 && height > 0) "${width}x${height}" else "HD"
                        val folder = (if (bucketCol >= 0) cursor.getString(bucketCol) else null)?.ifBlank { "Videos" } ?: "Videos"
                        foldersMap[folder] = (foldersMap[folder] ?: 0) + 1

                        val name = (if (nameCol >= 0) cursor.getString(nameCol) else null) ?: "Video $id"
                        val dur = if (durCol >= 0) cursor.getLong(durCol) else 0L
                        var size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        if (size <= 0L) {
                            try {
                                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                                    if (pfd.statSize > 0L) size = pfd.statSize
                                }
                            } catch (_: Exception) {}
                        }
                        val mime = (if (mimeCol >= 0) cursor.getString(mimeCol) else null) ?: "video/mp4"

                        list.add(
                            MediaItem(
                                id = "vid_dev_$id",
                                name = name,
                                type = MediaType.VIDEO,
                                sizeBytes = size,
                                durationMs = dur,
                                resolution = resolution,
                                mimeType = mime,
                                contentUri = uri.toString(),
                                thumbnailUri = uri.toString(),
                                folderName = folder,
                                format = "Real Video",
                                isSample = false
                            )
                        )
                    } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) {}

        // 2. Scan Real Device Photos safely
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
                val idCol = cursor.getColumnIndex(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndex(MediaStore.Images.Media.SIZE)
                val mimeCol = cursor.getColumnIndex(MediaStore.Images.Media.MIME_TYPE)
                val widthCol = cursor.getColumnIndex(MediaStore.Images.Media.WIDTH)
                val heightCol = cursor.getColumnIndex(MediaStore.Images.Media.HEIGHT)
                val bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext()) {
                    try {
                        val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                        val uri = ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
                        val width = if (widthCol >= 0) cursor.getInt(widthCol) else 0
                        val height = if (heightCol >= 0) cursor.getInt(heightCol) else 0
                        val resolution = if (width > 0 && height > 0) "${width}x${height}" else ""
                        val folder = (if (bucketCol >= 0) cursor.getString(bucketCol) else null)?.ifBlank { "Camera" } ?: "Camera"
                        foldersMap[folder] = (foldersMap[folder] ?: 0) + 1

                        val name = (if (nameCol >= 0) cursor.getString(nameCol) else null) ?: "Photo $id"
                        val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        val mime = (if (mimeCol >= 0) cursor.getString(mimeCol) else null) ?: "image/jpeg"

                        list.add(
                            MediaItem(
                                id = "img_dev_$id",
                                name = name,
                                type = MediaType.PHOTO,
                                sizeBytes = size,
                                resolution = resolution,
                                mimeType = mime,
                                contentUri = uri.toString(),
                                thumbnailUri = uri.toString(),
                                folderName = folder,
                                format = "Real Photo",
                                isSample = false
                            )
                        )
                    } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) {}

        // 3. Scan Real Device Audio / Music safely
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
                val idCol = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndex(MediaStore.Audio.Media.ALBUM)
                val durCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
                val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)

                while (cursor.moveToNext()) {
                    try {
                        val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                        val uri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                        val title = (if (titleCol >= 0) cursor.getString(titleCol) else null)
                            ?: (if (nameCol >= 0) cursor.getString(nameCol) else null)
                            ?: "Audio $id"
                        val artist = (if (artistCol >= 0) cursor.getString(artistCol) else null) ?: "Unknown Artist"
                        val album = (if (albumCol >= 0) cursor.getString(albumCol) else null) ?: "Music"
                        foldersMap["Music"] = (foldersMap["Music"] ?: 0) + 1

                        val dur = if (durCol >= 0) cursor.getLong(durCol) else 0L
                        val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        val mime = (if (mimeCol >= 0) cursor.getString(mimeCol) else null) ?: "audio/mpeg"

                        list.add(
                            MediaItem(
                                id = "audio_dev_$id",
                                name = title,
                                type = MediaType.AUDIO,
                                sizeBytes = size,
                                durationMs = dur,
                                mimeType = mime,
                                contentUri = uri.toString(),
                                thumbnailUri = null,
                                folderName = "Music",
                                artist = artist,
                                album = album,
                                format = "Real Audio",
                                isSample = false
                            )
                        )
                    } catch (_: Exception) {}
                }
            }
        } catch (_: Exception) {}

        // Map real device folders with STRICT persistent authorization
        val realFolders = foldersMap.map { (name, count) ->
            val authorized = isFolderAuthorized(name)
            MediaFolder(
                id = "folder_${name.hashCode()}",
                name = name,
                path = "/storage/emulated/0/$name",
                itemCount = count,
                isAuthorized = authorized
            )
        }

        _authorizedFolders.value = realFolders

        synchronized(_allScannedMediaItems) {
            _allScannedMediaItems.clear()
            _allScannedMediaItems.addAll(list)
        }
        filterAuthorizedMedia()
        _mediaItems.value
    }

    /**
     * Filters all scanned media files. ONLY media items from folders that
     * have isAuthorized == true will appear in _mediaItems.
     * Items from unapproved folders (videos or photos) are completely removed!
     */
    fun filterAuthorizedMedia() {
        val authFolders = _authorizedFolders.value.filter { it.isAuthorized }
        val authFolderNames = authFolders.map { it.name.trim().lowercase() }.toSet()

        synchronized(_allScannedMediaItems) {
            _mediaItems.value = _allScannedMediaItems.filter { item ->
                val fName = item.folderName.trim().lowercase()
                fName in authFolderNames
            }
        }
    }

    fun toggleFolderAuthorization(folderId: String) {
        val currentList = _authorizedFolders.value
        val target = currentList.find { it.id == folderId } ?: return
        val newAuth = !target.isAuthorized

        // Persist asynchronously to SharedPreferences to avoid main-thread disk I/O
        val key = getFolderPrefKey(target.name)
        prefs.edit().putBoolean(key, newAuth).apply()

        _authorizedFolders.value = currentList.map {
            if (it.id == folderId) it.copy(isAuthorized = newAuth) else it
        }
        filterAuthorizedMedia()
    }

    fun saveFolderPermissions(): Boolean {
        val editor = prefs.edit()
        _authorizedFolders.value.forEach { folder ->
            editor.putBoolean(getFolderPrefKey(folder.name), folder.isAuthorized)
        }
        editor.apply()
        filterAuthorizedMedia()
        return true
    }

    fun setFolderAuthorization(folderName: String, isAuthorized: Boolean) {
        val key = getFolderPrefKey(folderName)
        prefs.edit().putBoolean(key, isAuthorized).apply()

        _authorizedFolders.value = _authorizedFolders.value.map {
            if (it.name.equals(folderName, ignoreCase = true)) it.copy(isAuthorized = isAuthorized) else it
        }
        filterAuthorizedMedia()
    }

    fun grantAllFolders(authorize: Boolean) {
        val editor = prefs.edit()
        val updated = _authorizedFolders.value.map {
            editor.putBoolean(getFolderPrefKey(it.name), authorize)
            it.copy(isAuthorized = authorize)
        }
        editor.apply()
        _authorizedFolders.value = updated
        filterAuthorizedMedia()
    }


    fun addPickedMedia(uri: Uri, mimeType: String, name: String, sizeBytes: Long, durationMs: Long = 0L) {
        val type = when {
            mimeType.startsWith("video/") -> MediaType.VIDEO
            mimeType.startsWith("image/") -> MediaType.PHOTO
            mimeType.startsWith("audio/") -> MediaType.AUDIO
            else -> MediaType.DOCUMENT
        }
        var resolvedSize = sizeBytes
        var resolvedDuration = durationMs
        var resolvedResolution = "HD"

        if (resolvedSize <= 0L) {
            try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    if (pfd.statSize > 0L) resolvedSize = pfd.statSize
                }
            } catch (_: Exception) {}
        }

        if ((type == MediaType.VIDEO || type == MediaType.AUDIO) && resolvedDuration <= 0L) {
            var retriever: android.media.MediaMetadataRetriever? = null
            var pfd: android.os.ParcelFileDescriptor? = null
            try {
                retriever = android.media.MediaMetadataRetriever()
                pfd = context.contentResolver.openFileDescriptor(uri, "r")
                if (pfd != null) {
                    retriever.setDataSource(pfd.fileDescriptor)
                } else {
                    retriever.setDataSource(context, uri)
                }
                val durStr = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)
                val parsedDur = durStr?.toLongOrNull() ?: 0L
                if (parsedDur > 0L) resolvedDuration = parsedDur
                if (type == MediaType.VIDEO) {
                    val w = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                    val h = retriever.extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                    if (w > 0 && h > 0) resolvedResolution = "${w}x${h}"
                }
            } catch (_: Throwable) {
            } finally {
                try { retriever?.release() } catch (_: Throwable) {}
                try { pfd?.close() } catch (_: Throwable) {}
            }
        }

        val item = MediaItem(
            id = "saf_picked_${uri.toString().hashCode().toUInt()}",
            name = name,
            type = type,
            sizeBytes = resolvedSize,
            durationMs = resolvedDuration,
            resolution = resolvedResolution,
            mimeType = mimeType,
            contentUri = uri.toString(),
            thumbnailUri = if (type == MediaType.PHOTO || type == MediaType.VIDEO) uri.toString() else null,
            folderName = "Phone Shared",
            format = mimeType.substringAfterLast("/", ""),
            isSample = false
        )
        // Ensure "Phone Shared" folder exists and is authorized
        val key = getFolderPrefKey("Phone Shared")
        prefs.edit().putBoolean(key, true).apply()

        val existingFolder = _authorizedFolders.value.find { it.name == "Phone Shared" }
        if (existingFolder == null) {
            val newFolder = MediaFolder(
                id = "folder_phone_shared",
                name = "Phone Shared",
                path = "/storage/emulated/0/Phone Shared",
                itemCount = 1,
                isAuthorized = true
            )
            _authorizedFolders.value = _authorizedFolders.value + newFolder
        }

        synchronized(_allScannedMediaItems) {
            _allScannedMediaItems.removeAll { it.contentUri == uri.toString() }
            _allScannedMediaItems.add(0, item)
        }
        filterAuthorizedMedia()
    }

    fun addSafAuthorizedFolder(uri: Uri, folderName: String) {
        val cleanFolderName = folderName.trim().ifBlank { "Shared Folder" }
        val key = getFolderPrefKey(cleanFolderName)
        prefs.edit().putBoolean(key, true).apply()

        val scannedFromTree = mutableListOf<MediaItem>()
        try {
            val rootDocId = android.provider.DocumentsContract.getTreeDocumentId(uri)
            scanSafTreeDocuments(
                treeUri = uri,
                parentDocumentId = rootDocId,
                folderName = cleanFolderName,
                depth = 0,
                outItems = scannedFromTree
            )
        } catch (_: Exception) {}

        if (scannedFromTree.isNotEmpty()) {
            synchronized(_allScannedMediaItems) {
                val existingUris = scannedFromTree.map { it.contentUri }.toHashSet()
                _allScannedMediaItems.removeAll { it.contentUri in existingUris }
                _allScannedMediaItems.addAll(0, scannedFromTree)
            }
        }

        val existing = _authorizedFolders.value.find { it.name.equals(cleanFolderName, ignoreCase = true) }
        if (existing != null) {
            _authorizedFolders.value = _authorizedFolders.value.map {
                if (it.id == existing.id) {
                    it.copy(
                        path = uri.toString(),
                        itemCount = maxOf(it.itemCount, scannedFromTree.size),
                        isAuthorized = true
                    )
                } else it
            }
        } else {
            val newFolder = MediaFolder(
                id = "saf_${cleanFolderName.hashCode()}_${System.currentTimeMillis()}",
                name = cleanFolderName,
                path = uri.toString(),
                itemCount = scannedFromTree.size,
                isAuthorized = true
            )
            _authorizedFolders.value = _authorizedFolders.value + newFolder
        }
        filterAuthorizedMedia()
    }

    private fun scanSafTreeDocuments(
        treeUri: Uri,
        parentDocumentId: String,
        folderName: String,
        depth: Int,
        outItems: MutableList<MediaItem>
    ) {
        if (depth > 2 || outItems.size >= 500) return
        val childrenUri = android.provider.DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocumentId)
        val projection = arrayOf(
            android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE,
            android.provider.DocumentsContract.Document.COLUMN_SIZE
        )
        try {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeCol = cursor.getColumnIndex(android.provider.DocumentsContract.Document.COLUMN_SIZE)

                while (cursor.moveToNext() && outItems.size < 500) {
                    val docId = if (idCol >= 0) cursor.getString(idCol).orEmpty() else continue
                    val name = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else continue
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else ""
                    val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L

                    if (mime == android.provider.DocumentsContract.Document.MIME_TYPE_DIR) {
                        scanSafTreeDocuments(treeUri, docId, folderName, depth + 1, outItems)
                        continue
                    }

                    val type = when {
                        mime.startsWith("video/") -> MediaType.VIDEO
                        mime.startsWith("image/") -> MediaType.PHOTO
                        mime.startsWith("audio/") -> MediaType.AUDIO
                        else -> continue
                    }

                    val docUri = android.provider.DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    outItems.add(
                        MediaItem(
                            id = "saf_${docUri.toString().hashCode()}_${name.hashCode()}",
                            name = name,
                            type = type,
                            sizeBytes = size.coerceAtLeast(0L),
                            durationMs = 0L,
                            resolution = if (type == MediaType.VIDEO || type == MediaType.PHOTO) "HD" else "",
                            mimeType = mime,
                            folderName = folderName,
                            contentUri = docUri.toString(),
                            thumbnailUri = docUri.toString(),
                            format = mime.substringAfterLast("/", name.substringAfterLast('.', "")),
                            isSample = false
                        )
                    )
                }
            }
        } catch (_: Exception) {}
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

    fun addTvDownloadedFile(
        file: File,
        originalItem: MediaItem,
        storageLabel: String? = null
    ) {
        val resolvedStorage = storageLabel?.takeIf { it.isNotBlank() }
            ?: if (StorageLocationHelper.isFileOnSdCard(context, file)) "SD Card" else "Internal Storage"
        val downloadedItem = originalItem.copy(
            id = "local_tv_${file.absolutePath.hashCode()}_${file.name}",
            originalId = originalItem.id,
            name = file.name,
            contentUri = Uri.fromFile(file).toString(),
            thumbnailUri = Uri.fromFile(file).toString(),
            sizeBytes = file.length(),
            folderName = resolvedStorage,
            format = "Downloaded Video",
            isSample = false
        )
        _tvDownloads.value = listOf(downloadedItem) + _tvDownloads.value.filter {
            it.contentUri != downloadedItem.contentUri && it.name != file.name
        }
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

        // 1. Scan ALL external Movies volumes (index 0 = Internal Storage, index >= 1 = SD Card / USB)
        val externalMovieDirs = try {
            context.getExternalFilesDirs(Environment.DIRECTORY_MOVIES)
        } catch (_: Exception) {
            emptyArray()
        }
        externalMovieDirs.forEachIndexed { index, moviesDir ->
            if (moviesDir != null && moviesDir.exists()) {
                val storageTag = if (index == 0) "Internal Storage" else "SD Card"
                scanDirectoryForVideos(moviesDir, list, storageTag)
                val sub = File(moviesDir, "LocalCast")
                if (sub.exists()) scanDirectoryForVideos(sub, list, storageTag)
            }
        }

        // 2. Scan App Internal filesDir downloads (legacy and fallback)
        val internalDir = File(context.filesDir, "downloads")
        scanDirectoryForVideos(internalDir, list, "Internal Storage")

        // 3. Scan Public Movies / LocalCast directory if readable
        try {
            val publicDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES), "LocalCast")
            if (publicDir.exists()) {
                scanDirectoryForVideos(publicDir, list, "Internal Storage")
            }
        } catch (_: Exception) {}

        _tvDownloads.value = list
        return list
    }

    private fun scanDirectoryForVideos(
        dir: File,
        list: MutableList<MediaItem>,
        storageLabel: String = "Internal Storage"
    ) {
        if (!dir.exists() || !dir.isDirectory) return
        val files = dir.listFiles() ?: return
        for (file in files) {
            if (file.isFile && file.length() > 0 && !file.name.endsWith(".tmp") && !file.name.contains(".part")) {
                val ext = file.extension.lowercase()
                if (ext in listOf("mp4", "mkv", "avi", "mov", "webm", "ts", "flv", "3gp", "m4v")) {
                    val fileUri = Uri.fromFile(file).toString()
                    if (list.none { it.contentUri == fileUri || it.name == file.name }) {
                        list.add(
                            MediaItem(
                                id = "local_tv_${file.absolutePath.hashCode()}_${file.name}",
                                name = file.name,
                                type = MediaType.VIDEO,
                                sizeBytes = file.length(),
                                durationMs = 600000L, // Fallback duration
                                resolution = "TV Local",
                                mimeType = guessMimeType(file.name),
                                contentUri = fileUri,
                                thumbnailUri = fileUri,
                                folderName = storageLabel,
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
