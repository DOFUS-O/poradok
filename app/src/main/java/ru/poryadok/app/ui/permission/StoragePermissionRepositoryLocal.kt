package ru.poryadok.app.ui.permission

import android.content.Context
import android.content.Intent
import ru.poryadok.core.data.perm.StoragePermissionRepository

/**
 * Тонкая обёртка над :core:data репозиторием разрешений.
 * Все проверки защищены runCatching — если система по какой-то причине
 * не отвечает (редкие ROM), приложение показывает экран-инструкцию, а не крашится.
 */
class StoragePermissionRepositoryLocal(context: Context) {

    private val delegate = StoragePermissionRepository(context.applicationContext)

    fun hasAllFilesAccess(): Boolean =
        runCatching { delegate.hasAllFilesAccess() }.getOrDefault(false)

    fun hasMediaReadAccess(): Boolean =
        runCatching { delegate.hasMediaReadAccess() }.getOrDefault(false)

    fun isFullyGranted(): Boolean = hasAllFilesAccess() && hasMediaReadAccess()

    fun allFilesAccessSettingsIntent(): Intent =
        delegate.allFilesAccessSettingsIntent()

    fun mediaReadPermissions(): Array<String> = delegate.mediaReadPermissions()
}
