package ru.poryadok.app.ui.viewer

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Чистая (не Compose, не Android) логика полноэкранного просмотра (ТЗ п.7.3),
 * вынесена для unit-тестов (QWEN.md: покрытие тестами новой логики).
 */

/** Формат имени с префиксом: NNNNN_исходноеИмя.расширение (ТЗ п.4.1). */
private val NUMBER_PREFIX = Regex("""^(\d{5})_(.+)$""")

/**
 * «Исходное имя» для экрана «Свойства»: если файл пронумерован приложением
 * (prefixNumber != null — авторитет из БД, ТЗ п.4.7), убираем префикс;
 * иначе показываем имя как есть. Имена на диске при этом НЕ меняются.
 */
fun originalNameOf(fileName: String, prefixNumber: Int?): String {
    if (prefixNumber == null) return fileName
    val match = NUMBER_PREFIX.matchEntire(fileName) ?: return fileName
    return match.groupValues[2]
}

/** Русские формы множественного числа для мегапикселей/разрешения не нужны; здесь — для строк свойств. */
fun pluralPhotos(count: Int): String {
    val mod10 = count % 10
    val mod100 = count % 100
    return when {
        mod10 == 1 && mod100 != 11 -> "фотография"
        mod10 in 2..4 && mod100 !in 12..14 -> "фотографии"
        else -> "фотографий"
    }
}

/**
 * Разрешение для «Свойств» (ТЗ п.7.3): "4000 × 3000 (12 Мп)".
 * При отсутствии данных (0) — null: строка в свойствах просто не показывается.
 */
fun formatResolution(width: Int, height: Int): String? {
    if (width <= 0 || height <= 0) return null
    val megapixels = width.toLong() * height.toLong()
    val mp = megapixels / 1_000_000.0
    val mpText = if (mp >= 10) "${megapixels / 1_000_000} Мп"
    else {
        val tenths = ((mp * 10) + 0.5).toLong()
        "${tenths / 10},${tenths % 10} Мп"
    }
    return "$width × $height ($mpText)"
}

/** Дата в человекочитаемом виде, системная локаль интерфейса (русский по умолчанию). */
fun formatDate(epochSecondsOrMillis: Long, millis: Boolean = false): String {
    val ts = if (millis) epochSecondsOrMillis else epochSecondsOrMillis * 1000L
    return SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(ts))
}

/** Длительность видео для бейджа/свойств: "1:05:08" или "3:47". */
fun formatDuration(ms: Long): String {
    if (ms <= 0) return "0:00"
    val totalSec = ms / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}
