package ru.poryadok.app.ui.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Раздача медиа внешним приложениям через FileProvider (ТЗ п.5, п.7.3).
 *
 * Правила:
 * - НИКОГДА не отдаём file:// — только content:// от нашего FileProvider;
 * - FLAG_GRANT_READ_URI_PERMISSION даёт временный read-grant получателю;
 * - для явного приёмника дополнительно вызываем grantUriPermission;
 * - приложение ничего не удаляет и не перезаписывает: операция только читает файл.
 */
object MediaShare {

    /** Authority объявлен в AndroidManifest.xml (${applicationId}.fileprovider). */
    private fun authority(context: Context): String = "${context.packageName}.fileprovider"

    /**
     * content:// URI файла из общего хранилища. Путь берётся из индекса MediaStore
     * (DATA), поэтому файл лежит внутри внешнего накопителя и покрывается
     * external-path/root-path в res/xml/file_paths.xml.
     */
    fun uriForFile(context: Context, path: String): Uri {
        val file = File(path)
        return FileProvider.getUriForFile(context, authority(context), file)
    }

    private val VIDEO_EXT = setOf("mp4", "m4v", "mkv", "webm", "avi", "3gp", "mov", "flv", "wmv", "mpg", "mpeg", "ts")
    private val IMAGE_MIME = mapOf(
        "jpg" to "image/jpeg", "jpeg" to "image/jpeg", "png" to "image/png",
        "webp" to "image/webp", "gif" to "image/gif", "heic" to "image/heic",
        "heif" to "image/heif", "dng" to "image/dng", "bmp" to "image/bmp",
    )
    private val VIDEO_MIME = mapOf(
        "mp4" to "video/mp4", "m4v" to "video/x-m4v", "mkv" to "video/x-matroska",
        "webm" to "video/webm", "3gp" to "video/3gpp", "mov" to "video/quicktime",
    )

    /** MIME-тип по расширению; неизвестное видео -> video/*, прочее -> image/*. */
    fun mimeForPath(path: String): String {
        val ext = path.substringAfterLast('.', "").lowercase()
        VIDEO_MIME[ext]?.let { return it }
        IMAGE_MIME[ext]?.let { return it }
        return if (ext in VIDEO_EXT) "video/*" else "image/*"
    }

    /**
     * «Поделиться» (ТЗ п.7.3): ACTION_SEND с EXTRA_STREAM на content:// URI,
     * офлайн-интент без каких-либо сетевых компонентов. Возвращает chooser-intent;
     * запуск — ответственность вызывающего (context.startActivity).
     */
    fun shareIntent(context: Context, path: String): Intent {
        val uri = uriForFile(context, path)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = mimeForPath(path)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        // Явный grant на случай ROM, не пробрасывающих grant через chooser
        runCatching {
            context.grantUriPermission(context.packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, null)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    /**
     * Открытие видео во внешнем плеере (ТЗ п.5, п.7.3): ACTION_VIEW +
     * grantUriPermission выбранному приёмнику. Никаких file://-URI.
     *
     * @return true, если найден плеер и интент запущен; false — плеера нет
     *         (UI показывает сообщение пользователю).
     */
    fun openInExternalPlayer(context: Context, path: String): Boolean {
        val uri = uriForFile(context, path)
        val view = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeForPath(path))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val receiver = context.packageManager
            .resolveActivity(view, 0)
            ?.activityInfo?.packageName
        if (receiver == null) return false
        // Временный read-grant конкретному плееру (ТЗ п.5: grantUriPermission)
        runCatching {
            context.grantUriPermission(receiver, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return runCatching { context.startActivity(view) }.isSuccess
    }
}
