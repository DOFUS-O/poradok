package ru.poryadok.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Папка с медиафайлами (ТЗ п.8). Первичный ключ — абсолютный путь.
 */
@Entity(
    tableName = "folders",
    indices = [Index(value = ["name"])],
)
data class FolderEntity(
    @PrimaryKey
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "isProtected", defaultValue = "0") val isProtected: Boolean = false,
    @ColumnInfo(name = "isService", defaultValue = "0") val isService: Boolean = false,
    @ColumnInfo(name = "isHidden", defaultValue = "0") val isHidden: Boolean = false,
    @ColumnInfo(name = "fileCount", defaultValue = "0") val fileCount: Int = 0,
    @ColumnInfo(name = "totalSize", defaultValue = "0") val totalSize: Long = 0,
    @ColumnInfo(name = "numberingStep", defaultValue = "100") val numberingStep: Int = 100,
    @ColumnInfo(name = "hasNumbering", defaultValue = "0") val hasNumbering: Boolean = false,
    @ColumnInfo(name = "lastScanAt") val lastScanAt: Long = 0,
)
