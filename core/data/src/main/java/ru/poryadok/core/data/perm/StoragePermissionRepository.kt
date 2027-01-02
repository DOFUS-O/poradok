package ru.poryadok.core.data.perm

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.core.app.ActivityCompat

/**
 * Проверка и запрос разрешений, нужных приложению (ТЗ п.3, QWEN.md «Жёсткие запреты»):
 * - MANAGE_EXTERNAL_STORAGE («Все файлы») — требуется для переименований;
 *   запрашивается ТОЛЬКО переходом в системный экран настроек
 *   (ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION), т.к. runtime-диалога для него нет.
 *   Environment.isExternalStorageManager() — источник истины.
 * - READ_MEDIA_IMAGES / READ_MEDIA_VIDEO — просмотр медиа через MediaStore на Android 13+ (API 33+).
 *   На Android 11–12.1 (API 30–32) эти разрешения не нужны: MediaStore доступен без них.
 */
class StoragePermissionRepository(private val context: Context) {

    /** Есть ли доступ ко всем файлам (нужен для переименований). */
    fun hasAllFilesAccess(): Boolean =
        Environment.isExternalStorageManager()

    /** Достаточно ли прав для ЧТЕНИЯ медиа из MediaStore на текущей версии ОС. */
    fun hasMediaReadAccess(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val images = ActivityCompat.checkSelfPermission(
                context, android.Manifest.permission.READ_MEDIA_IMAGES
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val videos = ActivityCompat.checkSelfPermission(
                context, android.Manifest.permission.READ_MEDIA_VIDEO
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            return images && videos
        }
        // API 30–32: чтение медиа из MediaStore доступно без runtime-разрешений.
        return true
    }

    /** Полностью ли приложение готово к работе (чтение + будущие переименования). */
    fun isFullyGranted(): Boolean = hasAllFilesAccess() && hasMediaReadAccess()

    /** Intent на экран системных настроек «Все файлы» для нашего пакета. */
    fun allFilesAccessSettingsIntent(): Intent {
        // Целенаправленный intent для конкретного приложения может отсутствовать
        // на некоторых прошивках — fallback на общий экран «Все файлы».
        val specific = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
            data = Uri.parse("package:${context.packageName}")
        }
        return if (specific.resolveActivity(context.packageManager) != null) {
            specific
        } else {
            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        }
    }

    /** Runtime-запрос READ_MEDIA_IMAGES/READ_MEDIA_VIDEO (эффективен только на Android 13+). */
    fun mediaReadPermissions(): Array<String> = arrayOf(
        android.Manifest.permission.READ_MEDIA_IMAGES,
        android.Manifest.permission.READ_MEDIA_VIDEO,
    )
}
