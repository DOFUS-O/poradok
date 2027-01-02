package ru.poryadok.app.ui.folders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.poryadok.core.data.db.FolderRow
import ru.poryadok.core.data.media.MediaStoreScanner
import ru.poryadok.core.data.repo.LibraryRepository

/**
 * ViewModel экрана «Список папок» (ТЗ п.7.1, стартовый экран).
 *
 * DI — простая фабрика (QWEN.md: без Hilt). Данные реактивные: Flow из Room сам
 * обновляет список после фоновой индексации; сортировка и фильтр служебных живут
 * здесь, чтобы состояние переживало конфигурационные изменения экрана.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FolderListViewModel(
    private val repository: LibraryRepository,
) : ViewModel() {

    /** Порядок сортировки; меняется меню на тулбаре. */
    val sortOrder = MutableStateFlow(FolderSortOrder.BY_NAME)

    /** Показывать служебные папки (ТЗ п.6: по умолчанию скрыты). */
    val showServiceFolders = MutableStateFlow(false)

    /** Индексация идёт (первичная или принудительная повторная). */
    val isScanning = MutableStateFlow(true)

    /** Прогресс сканирования для индикатора под тулбаром. */
    val scanProgress = MutableStateFlow(ScanUiProgress.None)

    val uiState: StateFlow<FolderListUiState> = combine(
        sortOrder,
        // flatMapLatest: при смене фильтра переподписываемся на нужный SQL-запрос
        showServiceFolders.flatMapLatest { show -> repository.folderRowsFlow(show) },
    ) { order, rows ->
        FolderListUiState(
            folders = applyFolderSort(rows.map { it.folder }, order).map { f ->
                rows.first { it.path == f.path }
            },
            sortOrder = order,
            showServiceFolders = showServiceFolders.value,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FolderListUiState(),
    )

    fun onSortSelected(order: FolderSortOrder) {
        sortOrder.value = order
    }

    fun onToggleShowService(show: Boolean) {
        showServiceFolders.value = show
    }

    /**
     * Запуск индексации (один раз при открытии экрана). Повторный проход —
     * инкрементальный (сканер сам определяет дельту по индексу Room, ТЗ п.9).
     */
    fun startScan(fullRescan: Boolean = false) {
        if (isScanning.value && scanJobActive) return
        scanJobActive = true
        viewModelScope.launch {
            isScanning.value = true
            try {
                repository.scanFlow(fullRescan).collect { p ->
                    scanProgress.value = ScanUiProgress(p.processed, p.total, p.phase)
                }
            } catch (t: Throwable) {
                // сканер не должен ронять экран: при ошибке просто останавливаем прогресс
                scanProgress.value = ScanUiProgress.None
            } finally {
                isScanning.value = false
                scanJobActive = false
            }
        }
    }

    private var scanJobActive = false
}

/** Прогресс индексации для UI (тонкая обёртка над ScanProgress сканера). */
data class ScanUiProgress(
    val processed: Int,
    val total: Int,
    val phase: MediaStoreScanner.Phase,
) {
    companion object {
        val None = ScanUiProgress(0, 0, MediaStoreScanner.Phase.READING)
    }

    /** Доля 0f..1f для LinearProgressIndicator; если знаменатель ещё неизвестен — null (неопределённый режим). */
    val fraction: Float?
        get() = if (total > 0) (processed.toFloat() / total).coerceIn(0f, 1f) else null
}

/** Состояние экрана списка папок. */
data class FolderListUiState(
    val folders: List<FolderRow> = emptyList(),
    val sortOrder: FolderSortOrder = FolderSortOrder.BY_NAME,
    val showServiceFolders: Boolean = false,
)
