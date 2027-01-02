package ru.poryadok.app.ui.grid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Юнит-тесты чистой логики сетки (ТЗ п.7.2, п.9): колонки, размер ячейки,
 * конфиг Paging 3, метка «без номера».
 */
class GridLogicTest {

    @Test
    fun `default columns is three`() {
        assertEquals(3, DEFAULT_GRID_COLUMNS)
    }

    @Test
    fun `columns clamped to range 2..5`() {
        assertEquals(2, clampGridColumns(1))
        assertEquals(2, clampGridColumns(2))
        assertEquals(3, clampGridColumns(3))
        assertEquals(5, clampGridColumns(5))
        assertEquals(5, clampGridColumns(6))
        assertEquals(5, clampGridColumns(100))
    }

    @Test
    fun `cell size divides screen width into columns`() {
        // 1080px, 3 колонки, gutter 2 => (1080 - 2*4) / 3 = 357
        assertEquals(357, cellSizePx(1080, 3, gutterPx = 2))
        // 1 колонка: (1080 - 2*2) / 1 = 1076
        assertEquals(1076, cellSizePx(1080, 1, gutterPx = 2))
    }

    @Test
    fun `cell size never below one pixel`() {
        // экстремально узкий экран / много колонок — минимум 1px, без нуля и отрицательных
        assertTrue(cellSizePx(10, 5, gutterPx = 2) >= 1)
    }

    @Test
    fun `paging config page size is multiple of columns`() {
        for (c in MIN_GRID_COLUMNS..MAX_GRID_COLUMNS) {
            val cfg = gridPagingConfig(c)
            assertEquals(0, cfg.pageSize % c)
            assertEquals(0, cfg.prefetchDistance % c)
            assertEquals(0, cfg.initialLoadSize % c)
            assertTrue("prefetch must be positive", cfg.prefetchDistance > 0)
            assertTrue("initial load must cover first screen", cfg.initialLoadSize >= cfg.pageSize)
            assertTrue("placeholders enabled for smooth rows", cfg.enablePlaceholders)
        }
    }

    @Test
    fun `paging config clamps out-of-range columns`() {
        val cfg = gridPagingConfig(99)
        assertEquals(MAX_GRID_COLUMNS * 4, cfg.pageSize)
        val cfgLow = gridPagingConfig(0)
        assertEquals(MIN_GRID_COLUMNS * 4, cfgLow.pageSize)
    }

    @Test
    fun `unnumbered label shown only for null prefix`() {
        assertTrue(showsUnnumberedLabel(null))
        assertFalse(showsUnnumberedLabel(100))
        assertFalse(showsUnnumberedLabel(1))
    }
}
