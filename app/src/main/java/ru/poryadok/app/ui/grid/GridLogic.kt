package ru.poryadok.app.ui.grid

import androidx.paging.PagingConfig

/**
 * Чистая (не Compose) логика сетки папки — ТЗ п.7.2, п.9.
 * Вынесена в отдельный файл и покрыта юнит-тестами (GridLogicTest).
 */

/** Допустимое число колонок сетки (ТЗ п.7.2: по умолчанию 3, настройка 2–5). */
const val DEFAULT_GRID_COLUMNS = 3
const val MIN_GRID_COLUMNS = 2
const val MAX_GRID_COLUMNS = 5

fun clampGridColumns(columns: Int): Int = columns.coerceIn(MIN_GRID_COLUMNS, MAX_GRID_COLUMNS)

/**
 * Сторона ячейки в пикселях по ширине экрана и числу колонок.
 * Отступы между ячейками — [gutterPx] (делятся поровну на границы).
 * Используется как Exact-размер для Coil: битмап грузится ровно в размер ячейки,
 * не крупнее (ТЗ п.9 «битмапы только в размере ячейки»).
 */
fun cellSizePx(screenWidthPx: Int, columns: Int, gutterPx: Int = 2): Int {
    require(screenWidthPx > 0 && columns > 0)
    val totalGutter = gutterPx * (columns + 1)
    return ((screenWidthPx - totalGutter) / columns).coerceAtLeast(1)
}

/**
 * Конфиг Paging 3 для сетки (ТЗ п.9: предзагрузка, плавная прокрутка на Redmi 9).
 * pageSize кратен колонкам, чтобы страница докраивала ряды без «лесенок»;
 * placeholderCount = одна экранная страница — превью подгружаются из кэша.
 */
fun gridPagingConfig(columns: Int): PagingConfig {
    val c = clampGridColumns(columns)
    return PagingConfig(
        pageSize = c * 4,           // 8..20 ячеек на страницу
        prefetchDistance = c * 2,    // ~2 ряда запаса у нижнего края
        initialLoadSize = c * 6,     // первый экран с запасом
        maxSize = c * 40,            // ограничение окна памяти (~40 экранов)
        enablePlaceholders = true,
    )
}

/** Файлы без номера («хвост» папки) помечаются меткой (ТЗ п.7.2). */
fun showsUnnumberedLabel(prefixNumber: Int?): Boolean = prefixNumber == null
