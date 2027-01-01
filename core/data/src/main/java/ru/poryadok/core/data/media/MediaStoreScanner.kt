package ru.poryadok.core.data.media

import android.content.ContentResolver
import android.content.ContentUris
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.poryadok.core.data.db.FolderEntity
import ru.poryadok.core.data.db.MediaFileEntity
import ru.poryadok.core.data.db.MediaType
import java.io.File

/**
 * Сканирование MediaStore (только чтение!). Первичный индекс библиотеки — отсюда (ТЗ п.8).
 * Никаких изменений файлов: это противоречило бы жёсткому запрету №2.
 */
class MediaStoreScanner(private val resolver: ContentResolver) {

    data class ScanResult(
        val folders: List<FolderEntity>,
        val files: List<MediaFileEntity>,
    )

    suspend fun scan(): ScanResult = withContext(Dispatchers.IO) {
        val files = ArrayList<MediaFileEntity>()
        files += queryCollection(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaType.IMAGE)
        files += queryCollection(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, MediaType.VIDEO)

        val folders = files
            .groupBy { it.folderPath }
            .map { (path, list) ->
                FolderEntity(
                    path = path,
                    name = File(path).name.ifEmpty { path },
                    isService = isServicePath(path),
                    isHidden = isHiddenPath(path),
                    fileCount = list.size,
                    totalSize = list.sumOf { it.sizeBytes },
                    hasNumbering = list.any { it.prefixNumber != null },
                    lastScanAt = System.currentTimeMillis(),
                )
            }

        ScanResult(folders = folders, files = files)
    }

    private fun queryCollection(uri: android.net.Uri, type: Int): List<MediaFileEntity> {
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATA,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.WIDTH,
            MediaStore.MediaColumns.HEIGHT,
        )
        val result = ArrayList<MediaFileEntity>()
        resolver.query(uri, projection, null, null, null)?.use { c ->
            val idIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val dataIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATA)
            val sizeIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val addedIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val modIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
            val wIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.WIDTH)
            val hIdx = c.getColumnIndexOrThrow(MediaStore.MediaColumns.HEIGHT)
            while (c.moveToNext()) {
                val path = c.getString(dataIdx) ?: continue
                val name = c.getString(nameIdx) ?: File(path).name
                val dot = name.lastIndexOf('.')
                val ext = if (dot >= 0) name.substring(dot + 1).lowercase() else ""
                result += MediaFileEntity(
                    path = path,
                    folderPath = File(path).parent ?: continue,
                    fileName = name,
                    originalName = name, // Этап 1: разбор префиксов и авторитетная БД
                    prefixNumber = null,
                    isNumberedByApp = false,
                    extension = ext,
                    mediaType = type,
                    sizeBytes = c.getLong(sizeIdx),
                    dateAdded = c.getLong(addedIdx) * 1000L,
                    dateModified = c.getLong(modIdx) * 1000L,
                    width = c.getInt(wIdx),
                    height = c.getInt(hIdx),
                    durationMs = 0,
                    mediaStoreId = c.getLong(idIdx),
                )
            }
        }
        return result
    }

    fun contentUri(file: MediaFileEntity): android.net.Uri =
        ContentUris.withAppendedId(
            if (file.mediaType == MediaType.VIDEO) {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            },
            file.mediaStoreId,
        )

    /** Служебные пути, скрытые по умолчанию (ТЗ п.6). */
    private fun isServicePath(path: String): Boolean {
        val internal = Environment.getExternalStorageDirectory().absolutePath
        return path.startsWith(File(internal, "Android").absolutePath) ||
            "/Android/" in path ||
            path.contains("/cache/", ignoreCase = true)
    }

    /** Точки в начале имени папки (ТЗ п.6). */
    private fun isHiddenPath(path: String): Boolean =
        path.split(File.separatorChar).any { it.startsWith(".") && it != "." }
}
