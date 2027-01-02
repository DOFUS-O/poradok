package ru.poryadok.core.data.repo

import android.content.ContentResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import ru.poryadok.core.data.db.AppDatabase
import ru.poryadok.core.data.db.FolderEntity
import ru.poryadok.core.data.db.FolderRow
import ru.poryadok.core.data.db.MediaFileEntity
import ru.poryadok.core.data.media.LibrarySnapshotProvider
import ru.poryadok.core.data.media.MediaStoreScanner

/**
 * Репозиторий библиотеки. Этап 0 — только чтение и индексация (ТЗ, этап 0).
 *
 * Индексация фото/видео: MediaStore -> Room, батчами по 500 (MediaStoreScanner.BATCH_SIZE),
 * с потоком прогресса. Повторное сканирование — инкрементальное (дельта по
 * dateModified/size/fileName; исчезнувшие пути удаляются из индекса, файлы на диске не трогаются).
 * EXIF не читается (Этап 4).
 */
class LibraryRepository(
    private val db: AppDatabase,
    resolver: ContentResolver,
) : LibrarySnapshotProvider {

    private val dao = db.mediaDao()
    private val scanner = MediaStoreScanner(resolver, this)

    /** Прогресс сканирования ([MediaStoreScanner.ScanProgress]); полный пересканинг — по требованию настроек. */
    fun scanFlow(fullRescan: Boolean = false): Flow<MediaStoreScanner.ScanProgress> =
        scanner.scanFlow(fullRescan).flowOn(Dispatchers.IO)

    /** Проход «до конца» без подписки на прогресс (для простых вызовов); возвращает число обработанных файлов. */
    suspend fun rescan(fullRescan: Boolean = false): Int = withContext(Dispatchers.IO) {
        var last = 0
        scanner.scanFlow(fullRescan).collect { p -> last = p.processed }
        last
    }

    // ---------- LibrarySnapshotProvider: реализация через MediaDao ----------

    override suspend fun hasIndex(): Boolean = dao.totalFiles() > 0

    override suspend fun knownFiles(): Map<String, MediaFileEntity> =
        dao.knownFileStamps().associate { s ->
            // Для дельта-сравнения используются только path/fileName/sizeBytes/dateModified.
            // При upsert строка обновляется по unique(path), поэтому остальные поля здесь не нужны.
            MediaFileEntity(
                id = 0L,
                path = s.path,
                folderPath = s.path.substringBeforeLast('/', ""),
                fileName = s.fileName,
                originalName = s.fileName,
                prefixNumber = null,
                isNumberedByApp = false,
                extension = s.fileName.substringAfterLast('.', ""),
                mediaType = 0,
                sizeBytes = s.sizeBytes,
                dateAdded = 0L,
                dateModified = s.dateModified,
                width = 0,
                height = 0,
                durationMs = 0L,
                mediaStoreId = 0L,
            )
        }

    override suspend fun allFilePathsAndFolders(): List<LibrarySnapshotProvider.PathFolder> =
        dao.allPathsAndFolders().map { LibrarySnapshotProvider.PathFolder(it.path, it.folderPath) }

    override suspend fun folderStats(paths: List<String>): List<LibrarySnapshotProvider.FolderStat> {
        val wanted = paths.toHashSet()
        return dao.folderStats()
            .filter { wanted.isEmpty() || it.path in wanted }
            .map { LibrarySnapshotProvider.FolderStat(it.path, it.fileCount, it.totalSize, it.hasNumbering) }
    }

    override suspend fun upsertFiles(files: List<MediaFileEntity>) {
        // Батчи уже сформированы сканером (по 500); дополнительный chunk — страховка от больших списков.
        files.chunked(MediaStoreScanner.BATCH_SIZE).forEach { dao.upsertFiles(it) }
    }

    override suspend fun upsertFolders(folders: List<FolderEntity>) {
        folders.chunked(MediaStoreScanner.BATCH_SIZE).forEach { dao.upsertFolders(it) }
    }

    override suspend fun deleteByPaths(paths: List<String>) {
        paths.chunked(MediaStoreScanner.BATCH_SIZE).forEach { dao.deleteByPaths(it) }
    }

    // ---------- Чтение для UI ----------

    /** Реактивный поток папок с обложками (экран списка, ТЗ п.7.1). */
    fun folderRowsFlow(showService: Boolean): Flow<List<FolderRow>> =
        if (showService) dao.folderRowsFlow() else dao.visibleFolderRowsFlow()

    fun foldersByName(): List<FolderEntity> = dao.foldersByName()

    fun foldersByCount(): List<FolderEntity> = dao.foldersByCount()

    fun visibleFoldersByName(): List<FolderEntity> = dao.visibleFoldersByName()

    fun filesPagingSource(folderPath: String) = dao.filesByMyOrder(folderPath)

    /** Строка файла по пути для просмотрщика / «Свойств» (ТЗ п.7.3). */
    suspend fun fileByPath(path: String): MediaFileEntity? = dao.fileByPath(path)

    /** Сосед сверху в «Моем порядке» — свайп-листание просмотрщика (ТЗ п.7.3). */
    suspend fun prevInMyOrder(file: MediaFileEntity): MediaFileEntity? =
        dao.prevInMyOrder(file.folderPath, file.prefixNumber, file.dateAdded)

    /** Сосед снизу в «Моем порядке» — свайп-листание просмотрщика (ТЗ п.7.3). */
    suspend fun nextInMyOrder(file: MediaFileEntity): MediaFileEntity? =
        dao.nextInMyOrder(file.folderPath, file.prefixNumber, file.dateAdded)
}
