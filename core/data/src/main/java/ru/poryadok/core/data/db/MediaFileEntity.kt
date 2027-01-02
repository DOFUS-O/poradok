package ru.poryadok.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Файл изображения/видео (ТЗ п.8).
 * originalName хранится в БД как авторитетный источник (ТЗ п.4.7):
 * по одному имени нельзя отличить наш префикс от «похожего» исходного имени.
 */
@Entity(
    tableName = "media_files",
    indices = [
        Index(value = ["path"], unique = true),
        // Индексы из ТЗ п.8: folderPath, prefixNumber, dateAdded, sizeBytes, mediaType.
        // exifDateTaken — отдельным индексом (сортировка «Дата съёмки», ленивое чтение EXIF).
        Index(value = ["folderPath"]),
        Index(value = ["prefixNumber"]),
        Index(value = ["dateAdded"]),
        Index(value = ["exifDateTaken"]),
        Index(value = ["sizeBytes"]),
        Index(value = ["mediaType"]),
        // Основной горячий путь: сетка папки с сортировками по всем полям индекса.
        Index(value = ["folderPath", "prefixNumber", "dateAdded", "sizeBytes", "mediaType"]),
    ],
)
data class MediaFileEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "folderPath") val folderPath: String,
    @ColumnInfo(name = "fileName") val fileName: String,
    @ColumnInfo(name = "originalName") val originalName: String,
    @ColumnInfo(name = "prefixNumber") val prefixNumber: Int? = null,
    @ColumnInfo(name = "isNumberedByApp", defaultValue = "0") val isNumberedByApp: Boolean = false,
    @ColumnInfo(name = "extension") val extension: String,
    /** 1 = изображение, 2 = видео */
    @ColumnInfo(name = "mediaType") val mediaType: Int,
    @ColumnInfo(name = "sizeBytes") val sizeBytes: Long,
    @ColumnInfo(name = "dateAdded") val dateAdded: Long,
    @ColumnInfo(name = "dateModified") val dateModified: Long,
    @ColumnInfo(name = "exifDateTaken") val exifDateTaken: Long? = null,
    @ColumnInfo(name = "width") val width: Int = 0,
    @ColumnInfo(name = "height") val height: Int = 0,
    @ColumnInfo(name = "durationMs") val durationMs: Long = 0,
    @ColumnInfo(name = "mediaStoreId") val mediaStoreId: Long,
)

object MediaType {
    const val IMAGE = 1
    const val VIDEO = 2
}
