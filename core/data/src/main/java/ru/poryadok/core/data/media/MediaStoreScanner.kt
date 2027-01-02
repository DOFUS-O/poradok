package ru.poryadok.core.data.media

import android.content.ContentResolver
import android.database.Cursor
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import ru.poryadok.core.data.db.FolderEntity
import ru.poryadok.core.data.db.MediaFileEntity
import ru.poryadok.core.data.db.MediaType
import java.io.File
import kotlin.coroutines.coroutineContext

/**
 * Сканирование MediaStore (только чтение!). Первичный индекс библиотеки — отсюда (ТЗ п.8).
 * Никаких изменений файлов на диске: это противоречило бы жёсткому запрету №2
 * (из индекса Room исчезнувшие строки удаляются — сами файлы остаются).
 * EXIF не читается (ленивое чтение — Этап 4).
 *
 * Запись в Room идёт батчами по [BATCH_SIZE] через [LibrarySnapshotProvider];
 * состояние индекса (для инкрементальности) тоже берётся из провайдера,
 * поэтому вся логика тестируется на JVM без Android-рантайма.
 */
class MediaStoreScanner(
    private val resolver: ContentResolver,
    private val library: LibrarySnapshotProvider,
) {

    companion object {
        /** Батч записи в Room (и верхняя граница для списков delete-by-path). */
        const val BATCH_SIZE = 500
    }

    /** Фаза сканирования (для текста прогресса в UI). */
    enum class Phase { READING, WRITING, FINALIZING, DONE }

    /** Прогресс одного прохода сканирования; processed/total — по файлам. */
    data class ScanProgress(
        val phase: Phase,
        val processed: Int,
        val total: Int,
        val inserted: Int,
        val updated: Int,
        val removed: Int,
    )

    /** Итог прохода. incremental=true — применён дельта-режим (обновлены только изменившиеся). */
    data class ScanOutcome(
        val filesScanned: Int,
        val filesInserted: Int,
        val filesUpdated: Int,
        val filesRemoved: Int,
        val foldersWritten: Int,
        val incremental: Boolean,
    )

    /**
     * Индексация фото/видео из MediaStore в Room батчами по [BATCH_SIZE] с потоком прогресса.
     * Повторное сканирование (индекс уже заполнен и не запрошен полный пересканинг) —
     * инкрементальное: новые вставляются, изменившиеся (dateModified/size/name) обновляются,
     * отсутствующие в MediaStore пути удаляются из индекса.
     */
    fun scanFlow(fullRescan: Boolean = false): Flow<ScanProgress> = flow {
        val outcome = withContext(Dispatchers.IO) {
            val incremental = !fullRescan && library.hasIndex()
            val known = if (incremental) library.knownFiles() else emptyMap()

            var processed = 0
            var inserted = 0
            var updated = 0
            val estimatedTotal = estimateTotal().coerceAtLeast(1)

            val seenPaths = HashSet<String>(if (known.isEmpty()) 1024 else known.size + 1024)

            suspend fun applyChunk(chunk: List<MediaFileEntity>) {
                coroutineContext.ensureActive()
                if (known.isEmpty()) {
                    library.upsertFiles(chunk)
                    inserted += chunk.size
                } else {
                    val toWrite = ArrayList<MediaFileEntity>(chunk.size)
                    var ins = 0
                    var upd = 0
                    for (f in chunk) {
                        seenPaths += f.path
                        val prev = known[f.path]
                        when {
                            prev == null -> { toWrite += f; ins++ }
                            prev.dateModified != f.dateModified ||
                                prev.sizeBytes != f.sizeBytes ||
                                prev.fileName != f.fileName -> { toWrite += f; upd++ }
                            // файл не менялся — в БД не пишем (инкрементальный проход)
                        }
                    }
                    if (toWrite.isNotEmpty()) library.upsertFiles(toWrite)
                    inserted += ins
                    updated += upd
                }
                processed += chunk.size
            }

            // фаза чтения+записи: курсор обходится потоково, батчи по BATCH_SIZE
            emit(ScanProgress(Phase.READING, 0, estimatedTotal, 0, 0, 0))
            queryCollectionInto(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, MediaType.IMAGE) { chunk ->
                applyChunk(chunk)
                emit(ScanProgress(Phase.WRITING, processed, estimatedTotal, inserted, updated, 0))
            }
            queryCollectionInto(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, MediaType.VIDEO) { chunk ->
                applyChunk(chunk)
                emit(ScanProgress(Phase.WRITING, processed, estimatedTotal, inserted, updated, 0))
            }

            // папки: агрегат считаем по всему индексу (в дельта-режиме часть строк не перечитывалась)
            val folderPaths = LinkedHashSet<String>()
            for ((path, folderPath) in library.allFilePathsAndFolders()) {
                seenPaths += path
                folderPaths += folderPath
            }
            val now = System.currentTimeMillis()
            val folders = library.folderStats(folderPaths.toList()).map { s ->
                FolderEntity(
                    path = s.path,
                    name = FolderClassifier.folderName(s.path),
                    isProtected = FolderClassifier.isProtectedPath(s.path),
                    isService = FolderClassifier.isServicePath(s.path),
                    isHidden = FolderClassifier.isHiddenPath(s.path),
                    fileCount = s.fileCount,
                    totalSize = s.totalSize,
                    hasNumbering = s.hasNumbering,
                    lastScanAt = now,
                )
            }
            library.upsertFolders(folders)

            // удаление из ИНДЕКСА строк, которых больше нет в MediaStore (файлы на диске не трогаются)
            var removed = 0
            if (incremental) {
                val gone = known.keys - seenPaths
                if (gone.isNotEmpty()) {
                    emit(ScanProgress(Phase.FINALIZING, processed, estimatedTotal, inserted, updated, 0))
                    gone.chunked(BATCH_SIZE).forEach { part ->
                        library.deleteByPaths(part)
                        removed += part.size
                    }
                }
            }

            ScanOutcome(
                filesScanned = processed,
                filesInserted = inserted,
                filesUpdated = updated,
                filesRemoved = removed,
                foldersWritten = folders.size,
                incremental = incremental,
            )
        }
        emit(
            ScanProgress(
                phase = Phase.DONE,
                processed = outcome.filesScanned,
                total = outcome.filesScanned,
                inserted = outcome.filesInserted,
                updated = outcome.filesUpdated,
                removed = outcome.filesRemoved,
            )
        )
    }

    /** Подсчёт строк MediaStore через cursor.count (без обхода) — знаменатель прогресса. */
    private fun estimateTotal(): Int {
        val projection = arrayOf(MediaStore.MediaColumns._ID)
        var total = 0
        for (uri in listOf(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
        )) {
            runCatching {
                resolver.query(uri, projection, null, null, null)?.use { c -> total += c.count }
            }
        }
        return total
    }

    /**
     * Потоковый обход коллекции: строки накапливаются в батч по [BATCH_SIZE]
     * и передаются в [onBatch]. Память — O(BATCH_SIZE), а не O(N).
     */
    private suspend fun queryCollectionInto(
        uri: android.net.Uri,
        type: Int,
        onBatch: suspend (List<MediaFileEntity>) -> Unit,
    ) {
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATA,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.DATE_MODIFIED,
            MediaStore.MediaColumns.WIDTH,
            MediaStore.MediaColumns.HEIGHT,
            MediaStore.Video.Media.DURATION, // у изображений колонки нет -> 0
        )
        val batch = ArrayList<MediaFileEntity>(BATCH_SIZE)
        resolver.query(uri, projection, null, null, null)?.use { c ->
            val idxId = c.idx(MediaStore.MediaColumns._ID)
            val idxName = c.idx(MediaStore.MediaColumns.DISPLAY_NAME)
            val idxData = c.idx(MediaStore.MediaColumns.DATA)
            val idxSize = c.idx(MediaStore.MediaColumns.SIZE)
            val idxAdded = c.idx(MediaStore.MediaColumns.DATE_ADDED)
            val idxModified = c.idx(MediaStore.MediaColumns.DATE_MODIFIED)
            val idxWidth = c.idx(MediaStore.MediaColumns.WIDTH)
            val idxHeight = c.idx(MediaStore.MediaColumns.HEIGHT)
            val idxDuration = c.idx(MediaStore.Video.Media.DURATION)
            while (c.moveToNext()) {
                coroutineContext.ensureActive()
                val path = c.getStringOrNull(idxData) ?: continue
                val parent = File(path).parent ?: continue
                val name = c.getStringOrNull(idxName) ?: File(path).name
                val dot = name.lastIndexOf('.')
                val ext = if (dot >= 0) name.substring(dot + 1).lowercase() else ""
                batch += MediaFileEntity(
                    path = path,
                    folderPath = parent,
                    fileName = name,
                    originalName = name, // Этап 1: разбор префиксов и авторитетная БД (ТЗ п.4.7)
                    prefixNumber = null,
                    isNumberedByApp = false,
                    extension = ext,
                    mediaType = type,
                    sizeBytes = c.getLongOrZero(idxSize),
                    dateAdded = c.getLongOrZero(idxAdded) * 1000L,
                    dateModified = c.getLongOrZero(idxModified) * 1000L,
                    width = c.getIntOrZero(idxWidth),
                    height = c.getIntOrZero(idxHeight),
                    durationMs = c.getLongOrZero(idxDuration),
                    mediaStoreId = c.getLongOrZero(idxId),
                )
                if (batch.size >= BATCH_SIZE) {
                    onBatch(batch.toList())
                    batch.clear()
                }
            }
        }
        if (batch.isNotEmpty()) onBatch(batch.toList())
    }

    // ---------- безопасные доступы к колонкам (ROM-исключения не должны ронять скан) ----------

    private fun Cursor.idx(column: String): Int =
        runCatching { getColumnIndexOrThrow(column) }.getOrElse { getColumnIndex(column) }

    private fun Cursor.getStringOrNull(i: Int): String? =
        if (i < 0 || isNull(i)) null else runCatching { getString(i) }.getOrNull()

    private fun Cursor.getLongOrZero(i: Int): Long =
        if (i < 0 || isNull(i)) 0L else runCatching { getLong(i) }.getOrDefault(0L)

    private fun Cursor.getIntOrZero(i: Int): Int =
        if (i < 0 || isNull(i)) 0 else runCatching { getInt(i) }.getOrDefault(0)
}
