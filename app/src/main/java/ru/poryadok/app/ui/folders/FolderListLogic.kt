package ru.poryadok.app.ui.folders

import ru.poryadok.core.data.db.FolderEntity
import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Чистая (не Compose) логика списка папок — ТЗ п.7.1:
 * сортировка по имени и по числу файлов, фильтр служебных, human-форматы.
 * Вынесена в отдельный файл и покрыта юнит-тестами (FolderListLogicTest).
 */

/** Порядок сортировки списка папок (меню на тулбаре экрана). */
enum class FolderSortOrder { BY_NAME, BY_FILE_COUNT }

/**
 * Сортировка папок:
 * - BY_NAME — без учёта регистра (как COLLATE NOCASE в Room), при равенстве имён
 *   вторичный ключ — путь (в библиотеке встречаются одноимённые папки из разных мест);
 * - BY_FILE_COUNT — по убыванию числа файлов (крупные сверху), при равенстве — по имени.
 */
fun applyFolderSort(folders: List<FolderEntity>, order: FolderSortOrder): List<FolderEntity> =
    when (order) {
        FolderSortOrder.BY_NAME -> folders.sortedWith(
            compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }
                .thenBy { it.path },
        )
        FolderSortOrder.BY_FILE_COUNT -> folders.sortedWith(
            compareByDescending<FolderEntity> { it.fileCount }
                .thenCompareBy(String.CASE_INSENSITIVE_ORDER) { it.name },
        )
    }

private fun <T> Comparator<T>.thenCompareBy(selector: Comparator<String>, key: (T) -> String): Comparator<T> =
    thenComparator { a, b -> selector.compare(key(a), key(b)) }

/**
 * Фильтр служебных папок (ТЗ п.6): при showService=false скрыты и служебные
 * (точка в начале имени, .thumbnails, Android/, кэши), и просто скрытые.
 */
fun filterFolders(folders: List<FolderEntity>, showService: Boolean): List<FolderEntity> =
    if (showService) folders
    else folders.filter { !it.isService && !it.isHidden }

/** Объём в человекочитаемом виде: «824 МБ», «2,3 ГБ» (русский интерфейс, запятая). */
fun formatTotalSize(bytes: Long): String {
    if (bytes < 1024L) return "$bytes Б"
    val units = arrayOf("КБ", "МБ", "ГБ", "ТБ")
    var value = bytes.toDouble()
    var unit = -1
    do {
        value /= 1024.0
        unit++
    } while (value >= 1024.0 && unit < units.size - 1)
    // <10 показываем один знак после запятой («2,3 ГБ»), дальше — округление до целого («512 МБ»)
    val text = if (value < 10.0) {
        (abs(value) * 10).roundToLong().let { intPart ->
            "${intPart / 10},${intPart % 10}"
        }
    } else {
        value.roundToLong().toString()
    }
    return "$text ${units[unit]}"
}

/** Русские формы множественного числа: 1 файл, 2 файла, 5 файлов. */
fun pluralFiles(count: Int): String {
    val mod10 = count % 10
    val mod100 = count % 100
    return when {
        mod10 == 1 && mod100 != 11 -> "файл"
        mod10 in 2..4 && mod100 !in 12..14 -> "файла"
        else -> "файлов"
    }
}

fun formatFileCount(count: Int): String = "$count ${pluralFiles(count)}"
