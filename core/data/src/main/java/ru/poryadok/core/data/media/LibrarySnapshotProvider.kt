package ru.poryadok.core.data.media

import ru.poryadok.core.data.db.FolderEntity
import ru.poryadok.core.data.db.MediaFileEntity

/**
 * Порт для сканера: доступ к текущему состоянию индекса Room и запись батчей.
 * Реализацию даёт [ru.poryadok.core.data.repo.LibraryRepository] (через MediaDao),
 * что позволяет протестировать логику батчей/инкрементальности fake-реализацией на JVM.
 */
interface LibrarySnapshotProvider {

    /** Есть ли уже индекс в БД (пустая таблица -> первичное сканирование). */
    suspend fun hasIndex(): Boolean

    /** Текущий индекс: path -> файл. Используется только для дельта-режима. */
    suspend fun knownFiles(): Map<String, MediaFileEntity>

    /** Все пары (path, folderPath) из media_files — для агрегации папок после записи. */
    suspend fun allFilePathsAndFolders(): List<PathFolder>

    /** Пересчёт fileCount / totalSize / hasNumbering по списку папок. */
    suspend fun folderStats(paths: List<String>): List<FolderStat>

    suspend fun upsertFiles(files: List<MediaFileEntity>)

    suspend fun upsertFolders(folders: List<FolderEntity>)

    /** Удаление строк индекса по исчезнувшим путям (файлы на диске НЕ трогаются). */
    suspend fun deleteByPaths(paths: List<String>)

    data class PathFolder(val path: String, val folderPath: String)

    data class FolderStat(
        val path: String,
        val fileCount: Int,
        val totalSize: Long,
        val hasNumbering: Boolean,
    )
}
