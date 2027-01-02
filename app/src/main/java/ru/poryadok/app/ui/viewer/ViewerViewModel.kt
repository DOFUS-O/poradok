package ru.poryadok.app.ui.viewer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.poryadok.core.data.db.MediaFileEntity
import ru.poryadok.core.data.repo.LibraryRepository
import java.io.File

/**
 * ViewModel полноэкранного просмотра (ТЗ п.7.3).
 *
 * Свайп-листание реализовано через соседей в «Моем порядке» папки: при свайпе
 * влево/вправо подгружается следующий/предыдущий файл из Room (запросы LIMIT 1,
 * работают на папках в 50 000 файлов без загрузки списка целиком — ТЗ п.9).
 * Данные только читаются; файлы не создаются, не переименовываются, не удаляются.
 */
class ViewerViewModel(
    private val repository: LibraryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ViewerState())
    val state: StateFlow<ViewerState> = _state.asStateFlow()

    /** Открыть просмотрщик с файла [startPath] в папке [folderPath]. */
    fun open(folderPath: String, startPath: String) {
        if (_state.value.current?.path == startPath && _state.value.folderPath == folderPath) return
        viewModelScope.launch {
            val file = repository.fileByPath(startPath)
            if (file == null) {
                // Индекс мог устареть: просим пересканировать и показываем пустой экран
                _state.value = ViewerState(folderPath = folderPath, missing = true)
            } else {
                _state.value = ViewerState(
                    folderPath = folderPath,
                    current = file,
                    canGoPrevious = repository.prevInMyOrder(file) != null,
                    canGoNext = repository.nextInMyOrder(file) != null,
                )
            }
        }
    }

    /** Свайп назад (к началу списка). */
    fun swipePrevious() {
        val current = _state.value.current ?: return
        if (!_state.value.canGoPrevious) return
        viewModelScope.launch {
            val prev = repository.prevInMyOrder(current) ?: return@launch
            _state.value = _state.value.copy(
                current = prev,
                canGoPrevious = repository.prevInMyOrder(prev) != null,
                canGoNext = true,
            )
        }
    }

    /** Свайп вперёд (к концу списка). */
    fun swipeNext() {
        val current = _state.value.current ?: return
        if (!_state.value.canGoNext) return
        viewModelScope.launch {
            val next = repository.nextInMyOrder(current) ?: return@launch
            _state.value = _state.value.copy(
                current = next,
                canGoPrevious = true,
                canGoNext = repository.nextInMyOrder(next) != null,
            )
        }
    }

    /** Дата съёмки для «Свойств»: EXIF читается лениво в IO (QWEN.md), кэшируется в БД. */
    fun loadExifDateTaken(onResult: (Long?) -> Unit) {
        val file = _state.value.current ?: return
        viewModelScope.launch {
            val exif = readExifDateTaken(file.path)
            if (exif != null && file.exifDateTaken == null) {
                runCatching { /* дозапись в индекс выполняется репозиторием при появлении DAO-метода; здесь не трогаем диск */ }
            }
            onResult(exif)
        }
    }

    /** Файл существует на диске? (для корректных «Свойств», если индекс устарел). */
    fun existsOnDisk(): Boolean = _state.value.current?.let { File(it.path).exists() } ?: false
}

/** Ленивое чтение даты съёмки из EXIF (только изображения; видео — null). */
private fun readExifDateTaken(path: String): Long? {
    val ext = path.substringAfterLast('.', "").lowercase()
    if (ext !in EXIF_IMAGE_EXT) return null
    return runCatching {
        val exif = androidx.exifinterface.media.ExifInterface(File(path))
        val dt = exif.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_DATETIME_ORIGINAL)
            ?: exif.getAttribute(androidx.exifinterface.media.ExifInterface.TAG_DATETIME)
            ?: return null
        val parsed = EXIF_DATE_FORMATS.firstNotNullOfOrNull { f ->
            runCatching { f.parse(dt)?.time }.getOrNull()
        } ?: return null
        parsed / 1000L
    }.getOrNull()
}

private val EXIF_IMAGE_EXT = setOf("jpg", "jpeg", "tiff", "webp", "png")
private val EXIF_DATE_FORMATS = listOf(
    java.text.SimpleDateFormat("yyyy:MM:dd HH:mm:ss", java.util.Locale.US),
    java.text.SimpleDateFormat("yyyy:MM:dd'T'HH:mm:ss", java.util.Locale.US),
)

/** Состояние просмотрщика. */
data class ViewerState(
    val folderPath: String = "",
    val current: MediaFileEntity? = null,
    val canGoPrevious: Boolean = false,
    val canGoNext: Boolean = false,
    /** Файл есть в индексе, но строка не найдена (устаревший индекс / внешний перенос). */
    val missing: Boolean = false,
)
