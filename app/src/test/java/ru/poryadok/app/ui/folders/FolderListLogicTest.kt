package ru.poryadok.app.ui.folders

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.poryadok.core.data.db.FolderEntity

/**
 * Юнит-тесты чистой логики экрана списка папок (ТЗ п.7.1):
 * сортировка по имени / числу файлов, скрытие служебных по умолчанию,
 * human-форматирование объёма.
 */
class FolderListLogicTest {

    private fun folder(
        name: String,
        count: Int,
        size: Long = 0L,
        isService: Boolean = false,
        isProtected: Boolean = false,
        isHidden: Boolean = false,
    ) = FolderEntity(
        path = "/storage/emulated/0/$name",
        name = name,
        isProtected = isProtected,
        isService = isService,
        isHidden = isHidden,
        fileCount = count,
        totalSize = size,
    )

    // ---------- сортировка ----------

    @Test
    fun `sort by name is case-insensitive`() {
        val list = listOf(folder("camera", 1), folder("Apple", 2), folder("telegram", 3))
        val sorted = applyFolderSort(list, FolderSortOrder.BY_NAME)
        assertEquals(listOf("Apple", "camera", "telegram"), sorted.map { it.name })
    }

    @Test
    fun `sort by name falls back to path for equal names`() {
        val a = folder("Фото", 1).copy(path = "/storage/emulated/0/DCIM/Фото")
        val b = folder("Фото", 1).copy(path = "/storage/emulated/0/Pictures/Фото")
        val sorted = applyFolderSort(listOf(b, a), FolderSortOrder.BY_NAME)
        assertEquals(listOf(a.path, b.path), sorted.map { it.path })
    }

    @Test
    fun `sort by file count descending with name tie-break`() {
        val list = listOf(folder("a", 5), folder("b", 100), folder("c", 5), folder("d", 0))
        val sorted = applyFolderSort(list, FolderSortOrder.BY_FILE_COUNT)
        assertEquals(listOf("b", "a", "c", "d"), sorted.map { it.name })
    }

    // ---------- фильтр служебных ----------

    @Test
    fun `service and hidden folders filtered when showService is false`() {
        val list = listOf(
            folder("Camera", 10),
            folder(".thumbnails", 3, isService = true, isHidden = true),
            folder("Android", 7, isService = true),
            folder(".hidden", 1, isHidden = true),
        )
        val visible = filterFolders(list, showService = false)
        assertEquals(listOf("Camera"), visible.map { it.name })
    }

    @Test
    fun `showService true keeps everything`() {
        val list = listOf(folder("Camera", 10), folder(".thumbnails", 3, isService = true))
        assertEquals(2, filterFolders(list, showService = true).size)
    }

    @Test
    fun `default ui state hides service folders`() {
        assertFalse(FolderListUiState().showServiceFolders)
    }

    // ---------- метка защиты ----------

    @Test
    fun `protected flag maps to badge label`() {
        assertTrue(folder("Telegram", 5, isProtected = true).isProtected)
        assertFalse(folder("Camera", 5).isProtected)
    }

    // ---------- форматирование объёма ----------

    @Test
    fun `formatTotalSize covers all units and rounding`() {
        assertEquals("0 Б", formatTotalSize(0L))
        assertEquals("512 Б", formatTotalSize(512L))
        assertEquals("1023 Б", formatTotalSize(1023L))
        assertEquals("1,0 КБ", formatTotalSize(1024L))
        assertEquals("1,5 МБ", formatTotalSize((1.5 * 1024 * 1024).toLong()))
        assertEquals("2,3 ГБ", formatTotalSize((2.34 * 1024 * 1024 * 1024).toLong()))
        assertEquals("1,0 ТБ", formatTotalSize(1024L * 1024 * 1024 * 1024))
    }

    // ---------- счётчик файлов ----------

    @Test
    fun `formatFileCount uses russian plural forms`() {
        assertEquals("0 файлов", formatFileCount(0))
        assertEquals("1 файл", formatFileCount(1))
        assertEquals("2 файла", formatFileCount(2))
        assertEquals("5 файлов", formatFileCount(5))
        assertEquals("11 файлов", formatFileCount(11))
        assertEquals("21 файл", formatFileCount(21))
        assertEquals("24 файла", formatFileCount(24))
        assertEquals("112 файлов", formatFileCount(112))
        assertEquals("105 файлов", formatFileCount(105))
    }
}
