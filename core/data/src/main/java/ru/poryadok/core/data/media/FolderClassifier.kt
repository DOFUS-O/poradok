package ru.poryadok.core.data.media

import java.io.File

/**
 * Классификация папок по ТЗ п.6 (чистая логика, без Android — юнит-тестируется на JVM).
 *
 * Служебные (скрыты по умолчанию): любая составляющая пути начинается с точки
 * (включая .thumbnails), а также Android/ и кэши приложений.
 * Защищённые (переименование запрещено): пути Telegram и WhatsApp из ТЗ п.6 +
 * прочие мессенджеры по списку шаблонов.
 */
object FolderClassifier {

    /**
     * Имена сегментов папок мессенджеров (сравниваются без учёта регистра).
     * Покрывают пути из ТЗ: /Pictures/Telegram, /Movies/Telegram,
     * /Download/Telegram, /Telegram; WhatsApp лежит в Android/media/com.whatsapp
     * и ловится шаблоном ниже.
     */
    private val MESSENGER_DIR_NAMES = setOf(
        "telegram",
        "whatsapp",
        "signal",
        "viber",
        "line",
        "wechat",
        "kakaotalk",
        "discord",
    )

    /** Шаблоны защищённых путей (подстроки, регистронезависимо) — «прочие папки мессенджеров» ТЗ п.6. */
    private val PROTECTED_PATH_PATTERNS = listOf(
        "/android/media/com.whatsapp/",
        "/android/media/com.telegram.",        // альтернативные сборки Telegram (messenger etc.)
        "/android/media/org.telegram.",        // fdroid-сборки
        "/android/media/com.whatsapp.w4b/",    // WhatsApp Business
    )

    /**
     * Служебная ли папка: точка в начале имени любой составляющей пути
     * (.thumbnails и т.п.), Android/, кэши приложений.
     */
    fun isServicePath(path: String): Boolean {
        val segments = path.split('/')
        for ((index, seg) in segments.withIndex()) {
            if (seg.isEmpty() || seg == ".") continue
            if (seg.startsWith(".")) return true
            if (seg.equals("Android", ignoreCase = true) && index <= 1) return true
            if (seg.equals("cache", ignoreCase = true)) return true
        }
        return false
    }

    /** Скрытая ли папка (имя самой папки или предка начинается с точки). */
    fun isHiddenPath(path: String): Boolean =
        path.split('/').any { it.isNotEmpty() && it != "." && it.startsWith(".") }

    /** Защищённая ли папка (мессенджеры, ТЗ п.6). Проверяются все сегменты пути. */
    fun isProtectedPath(path: String): Boolean {
        val normalized = if (path.endsWith("/")) path else "$path/"
        if (PROTECTED_PATH_PATTERNS.any { normalized.contains(it, ignoreCase = true) }) return true
        return path.split('/').any { it.lowercase() in MESSENGER_DIR_NAMES }
    }

    /** Имя папки для отображения — последний сегмент пути. */
    fun folderName(path: String): String = File(path).name.ifEmpty { path }
}
