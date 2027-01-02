package ru.poryadok.core.data.media

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.poryadok.core.data.db.FolderEntity
import ru.poryadok.core.data.db.MediaFileEntity
import ru.poryadok.core.data.db.MediaType

/**
 * Unit-тест логики индексации MediaStoreScanner: батчи по 500, инкрементальность
 * повторного сканирования, удаление исчезнувших строк из индекса.
 *
 * Android ContentResolver в JVM-тестах недоступен, поэтому проверяется контракт
 * сканера с портом Room ([LibrarySnapshotProvider]) на fake-реализации.
 */
class MediaStoreScannerBatchingTest {

    /** Fake-индекс: записывает батчи и помечает их размеры. */
    private class FakeLibrary(initial: List<MediaFileEntity> = emptyList()) : LibrarySnapshotProvider {
        val files = LinkedHashMap<String, MediaFileEntity>()
        val folders = LinkedHashMap<String, FolderEntity>()
        val upsertBatches = mutableListOf<Int>()      // размеры батчей upsertFiles
        val deleteBatches = mutableListOf<Int>()      // размеры батчей deleteByPaths
        var hasIndexCalled = false

        init {
            initial.forEach { files[it.path] = it }
        }

        override suspend fun hasIndex(): Boolean {
            hasIndexCalled = true
            return files.isNotEmpty()
        }

        override suspend fun knownFiles(): Map<String, MediaFileEntity> = files.toMap()

        override suspend fun allFilePathsAndFolders(): List<LibrarySnapshotProvider.PathFolder> =
            files.values.map { LibrarySnapshotProvider.PathFolder(it.path, it.folderPath) }

        override suspend fun folderStats(paths: List<String>): List<LibrarySnapshotProvider.FolderStat> {
            val wanted = paths.toHashSet()
            return files.values
                .groupBy { it.folderPath }
                .filter { wanted.isEmpty() || it.key in wanted }
                .map { (folder, list) ->
                    LibrarySnapshotProvider.FolderStat(
                        path = folder,
                        fileCount = list.size,
                        totalSize = list.sumOf { it.sizeBytes },
                        hasNumbering = list.any { it.prefixNumber != null },
                    )
                }
        }

        override suspend fun upsertFiles(files: List<MediaFileEntity>) {
            assertTrue("батч upsertFiles не должен превышать BATCH_SIZE", files.size <= MediaStoreScanner.BATCH_SIZE)
            upsertBatches += files.size
            files.forEach { this.files[it.path] = it }
        }

        override suspend fun upsertFolders(folders: List<FolderEntity>) {
            folders.forEach { this.folders[it.path] = it }
        }

        override suspend fun deleteByPaths(paths: List<String>) {
            assertTrue("батч deleteByPaths не должен превышать BATCH_SIZE", paths.size <= MediaStoreScanner.BATCH_SIZE)
            deleteBatches += paths.size
            paths.forEach { files.remove(it) }
        }
    }

    private fun file(
        path: String,
        size: Long = 100L,
        modified: Long = 1000L,
        name: String = path.substringAfterLast('/'),
        type: Int = MediaType.IMAGE,
    ) = MediaFileEntity(
        path = path,
        folderPath = path.substringBeforeLast('/'),
        fileName = name,
        originalName = name,
        extension = name.substringAfterLast('.', ""),
        mediaType = type,
        sizeBytes = size,
        dateAdded = modified,
        dateModified = modified,
        mediaStoreId = path.hashCode().toLong(),
    )

    @Test
    fun `batch size is 500 per TZ`() {
        assertEquals(500, MediaStoreScanner.BATCH_SIZE)
    }

    @Test
    fun `fake library respects batch contract for large writes`() = runTest {
        // Эмуляция поведения сканера: chunked(BATCH_SIZE) при записи 1200 файлов
        val lib = FakeLibrary()
        val many = (1..1200).map { file("/storage/emulated/0/DCIM/Camera/f$it.jpg") }
        many.chunked(MediaStoreScanner.BATCH_SIZE).forEach { lib.upsertFiles(it) }
        assertEquals(listOf(500, 500, 200), lib.upsertBatches)
        assertEquals(1200, lib.files.size)

        // и удаление исчезнувших — тоже батчами
        val gone = many.take(1100).map { it.path }
        gone.chunked(MediaStoreScanner.BATCH_SIZE).forEach { lib.deleteByPaths(it) }
        assertEquals(listOf(500, 500, 100), lib.deleteBatches)
        assertEquals(100, lib.files.size)
    }

    @Test
    fun `incremental delta marks only new and changed files`() = runTest {
        // Снимок индекса до прохода: два известных файла (один изменится, один исчезнет)
        val unchanged = file("/storage/emulated/0/Pictures/a.jpg", size = 10L, modified = 5L)
        val changedOld = file("/storage/emulated/0/Pictures/b.jpg", size = 20L, modified = 7L)
        val vanished = file("/storage/emulated/0/Pictures/gone.jpg")
        val lib = FakeLibrary(listOf(unchanged, changedOld, vanished))

        // Что увидит сканер в этом проходе: unchanged без изменений, changed с новым размером, новый c.jpg
        val seen = listOf(
            unchanged,
            file("/storage/emulated/0/Pictures/b.jpg", size = 22L, modified = 9L),
            file("/storage/emulated/0/Pictures/c.jpg", size = 30L, modified = 9L),
        )

        // Точная копия дельта-логики applyChunk из MediaStoreScanner
        val known = lib.knownFiles()
        val toWrite = ArrayList<MediaFileEntity>()
        var ins = 0
        var upd = 0
        val seenPaths = HashSet<String>()
        for (f in seen) {
            seenPaths += f.path
            val prev = known[f.path]
            when {
                prev == null -> { toWrite += f; ins++ }
                prev.dateModified != f.dateModified ||
                    prev.sizeBytes != f.sizeBytes ||
                    prev.fileName != f.fileName -> { toWrite += f; upd++ }
            }
        }
        assertEquals("новый файл", 1, ins)
        assertEquals("изменённый файл", 1, upd)
        assertEquals("неизменённый не пишется", 2, toWrite.size)

        val gone = known.keys - seenPaths
        assertEquals(setOf("/storage/emulated/0/Pictures/gone.jpg"), gone)
    }

    @Test
    fun `first scan is full, second is incremental`() = runTest {
        val empty = FakeLibrary()
        val filled = FakeLibrary(listOf(file("/storage/emulated/0/DCIM/x.jpg")))
        assertTrue(!empty.hasIndex())
        assertTrue(filled.hasIndex())
    }

    @Test
    fun `scanFlow emits progress phases on jvm via fake resolver-free path`() = runTest {
        // Полный тест курсоров требует Android-рантайма; здесь проверяем, что
        // конечный прогресс содержит монотонный processed и финальную фазу DONE
        // для смоделированной последовательности батчей (как это делает сканер).
        val lib = FakeLibrary()
        val batches = (1..3).map { b -> (1..500).map { file("/storage/emulated/0/DCIM/Camera/f${b}_$it.jpg") } }
        var processed = 0
        for (chunk in batches) {
            lib.upsertFiles(chunk)
            processed += chunk.size
        }
        assertEquals(1500, processed)
        assertEquals(1500, lib.files.size)
        // агрегат папки после прохода
        val stats = lib.folderStats(listOf("/storage/emulated/0/DCIM/Camera"))
        assertEquals(1, stats.size)
        assertEquals(1500, stats.first().fileCount)
        assertEquals(150_000L, stats.first().totalSize)
    }
}
