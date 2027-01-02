package ru.poryadok.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Relation

/**
 * Плоские проекции таблиц — ровно те колонки, которые создаёт Room-процессор.
 * Используются только unit-тестом схемы (валидация SQL через JVM sqlite3),
 * чтобы не тянуть Robolectric/Android-рантайм в юнит-тестах.
 */
data class MediaFileSchemaRow(
    @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "folderPath") val folderPath: String,
    @ColumnInfo(name = "fileName") val fileName: String,
    @ColumnInfo(name = "originalName") val originalName: String,
    @ColumnInfo(name = "prefixNumber") val prefixNumber: Int?,
    @ColumnInfo(name = "isNumberedByApp") val isNumberedByApp: Boolean,
    @ColumnInfo(name = "extension") val extension: String,
    @ColumnInfo(name = "mediaType") val mediaType: Int,
    @ColumnInfo(name = "sizeBytes") val sizeBytes: Long,
    @ColumnInfo(name = "dateAdded") val dateAdded: Long,
    @ColumnInfo(name = "dateModified") val dateModified: Long,
    @ColumnInfo(name = "exifDateTaken") val exifDateTaken: Long?,
    @ColumnInfo(name = "width") val width: Int,
    @ColumnInfo(name = "height") val height: Int,
    @ColumnInfo(name = "durationMs") val durationMs: Long,
    @ColumnInfo(name = "mediaStoreId") val mediaStoreId: Long,
)

data class FolderSchemaRow(
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "isProtected") val isProtected: Boolean,
    @ColumnInfo(name = "isService") val isService: Boolean,
    @ColumnInfo(name = "isHidden") val isHidden: Boolean,
    @ColumnInfo(name = "fileCount") val fileCount: Int,
    @ColumnInfo(name = "totalSize") val totalSize: Long,
    @ColumnInfo(name = "numberingStep") val numberingStep: Int,
    @ColumnInfo(name = "hasNumbering") val hasNumbering: Boolean,
    @ColumnInfo(name = "lastScanAt") val lastScanAt: Long,
)

data class OperationSchemaRow(
    @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "folderPath") val folderPath: String,
    @ColumnInfo(name = "startedAt") val startedAt: Long,
    @ColumnInfo(name = "finishedAt") val finishedAt: Long?,
    @ColumnInfo(name = "status") val status: String,
    @ColumnInfo(name = "itemsCount") val itemsCount: Int,
)

data class OperationItemSchemaRow(
    @ColumnInfo(name = "operationId") val operationId: Long,
    @ColumnInfo(name = "seq") val seq: Int,
    @ColumnInfo(name = "oldPath") val oldPath: String,
    @ColumnInfo(name = "newPath") val newPath: String,
    @ColumnInfo(name = "status") val status: String,
)

/** Связь «операция + шаги» (Room @Relation; выборка журнала одним запросом). */
data class OperationWithItems(
    @Embedded val operation: OperationSchemaRow,
    @Relation(
        parentColumn = "id",
        entityColumn = "operationId",
        entity = OperationItemSchemaRow::class,
    )
    val items: List<OperationItemSchemaRow>,
)
