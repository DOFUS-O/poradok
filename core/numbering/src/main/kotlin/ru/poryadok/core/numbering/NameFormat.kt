package ru.poryadok.core.numbering

/**
 * Формат имени: NNNNN_исходноеИмя.расширение (ТЗ п.4.1).
 * Чистый Kotlin, без Android-зависимостей. Полная реализация движка — Этап 1.
 */
object NameFormat {

    const val DIGITS = 5
    const val MIN_NUMBER = 1
    const val MAX_NUMBER = 99_999
    const val SEPARATOR = '_'

    private val prefixRegex = Regex("""^(\d{$DIGITS})_""")

    fun format(number: Int, originalName: String): String {
        require(number in MIN_NUMBER..MAX_NUMBER) { "Номер вне диапазона: $number" }
        return "%0${DIGITS}d$SEPARATOR$originalName".format(number)
    }

    /** Резервный разбор префикса по имени (авторитет — БД, ТЗ п.4.7). */
    fun parsePrefix(fileName: String): Int? =
        prefixRegex.find(fileName)?.groupValues?.get(1)?.toIntOrNull()

    fun stripPrefix(fileName: String): String =
        prefixRegex.replace(fileName, "")
}
