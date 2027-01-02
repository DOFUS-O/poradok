package ru.poryadok.app.ui.grid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import ru.poryadok.core.data.db.MediaDao
import ru.poryadok.core.data.db.MediaFileEntity

/**
 * Режимы сортировки сетки (ТЗ п.1, п.7.2). По умолчанию — «Мой порядок».
 * EXIF-режим на Этапе 0 сортирует по уже заполненным exifDateTaken (NULL — в конец);
 * ленивое чтение EXIF — Этап 4, файлов не касаемся.
 */
enum class GridSortMode { MY_ORDER, DATE_ADDED, EXIF_DATE, NAME, SIZE, TYPE }

/**
 * ViewModel экрана «Сетка папки» (ТЗ п.7.2). Только чтение: никаких операций
 * с файлами (Этап 0 / жёсткие запреты QWEN.md №2).
 *
 * DI — простая фабрика (QWEN.md: без Hilt): MediaDao передаётся из Application-БД.
 * Paging 3: Pager + cachedIn(viewModelScope) — потоки переживают конфигурационные
 * изменения; при смене сортировки flatMapLatest пересобирает Pager (новый PagingSource).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FolderGridViewModel(
    private val dao: MediaDao,
    folderPath: String,
) : ViewModel() {

    private val folder = MutableStateFlow(folderPath)
    val sortMode = MutableStateFlow(GridSortMode.MY_ORDER)

    /** Число колонок (ТЗ п.7.2: 3 по умолчанию, настройка 2–5 в Этапе 4). */
    val columns = MutableStateFlow(DEFAULT_GRID_COLUMNS)

    val pagingFlow: Flow<PagingData<MediaFileEntity>> =
        combine(folder, sortMode) { path, mode -> path to mode }
            .flatMapLatest { (path, mode) ->
                Pager(
                    // pageSize кратен колонкам — ряды сетки докраиваются без «лесенок»
                    config = gridPagingConfig(columns.value),
                    pagingSourceFactory = { sourceFor(path, mode) },
                ).flow
            }
            .cachedIn(viewModelScope)

    private fun sourceFor(path: String, mode: GridSortMode) = when (mode) {
        GridSortMode.MY_ORDER -> dao.filesByMyOrderPaging(path)
        GridSortMode.DATE_ADDED -> dao.filesByDateAddedPaging(path)
        GridSortMode.EXIF_DATE -> dao.filesByExifDatePaging(path)
        GridSortMode.NAME -> dao.filesByNamePaging(path)
        GridSortMode.SIZE -> dao.filesBySizePaging(path)
        GridSortMode.TYPE -> dao.filesByTypePaging(path)
    }

    suspend fun fileCount(): Int = dao.countFiles(folder.value)
}

