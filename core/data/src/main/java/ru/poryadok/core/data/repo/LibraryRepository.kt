package ru.poryadok.core.data.repo

import android.content.ContentResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.poryadok.core.data.db.AppDatabase
import ru.poryadok.core.data.db.FolderEntity
import ru.poryadok.core.data.media.MediaStoreScanner

/**
 * Репозиторий библиотеки. Этап 0 — только чтение и индексация (ТЗ, этап 0).
 */
class LibraryRepository(
    private val db: AppDatabase,
    resolver: ContentResolver,
) {
    private val dao = db.mediaDao()
    private val scanner = MediaStoreScanner(resolver)

    suspend fun rescan(): Int = withContext(Dispatchers.IO) {
        val result = scanner.scan()
        // Upsert пачками, чтобы не перегружать память на слабом устройстве (ТЗ п.9)
        result.files.chunked(2000).forEach { dao.upsertFiles(it) }
        dao.upsertFolders(result.folders)
        result.files.size
    }

    fun foldersByName(): List<FolderEntity> = dao.foldersByName()

    fun foldersByCount(): List<FolderEntity> = dao.foldersByCount()

    fun filesPagingSource(folderPath: String) = dao.filesByMyOrder(folderPath)
}
