package ru.poryadok.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Один шаг операции-переименования (ТЗ п.8): oldPath -> newPath.
 * Окно перенумерации (п.4.5) и пакетные операции оформляются одной Operation
 * с множеством items и отменяются одним Undo (обратный порядок seq).
 */
@Entity(
    tableName = "operation_items",
    primaryKeys = ["operationId", "seq"],
    foreignKeys = [
        ForeignKey(
            entity = OperationEntity::class,
            parentColumns = ["id"],
            childColumns = ["operationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["operationId"]),
        Index(value = ["oldPath"]),
        Index(value = ["newPath"]),
    ],
)
data class OperationItemEntity(
    @ColumnInfo(name = "operationId") val operationId: Long,
    @ColumnInfo(name = "seq") val seq: Int,
    @ColumnInfo(name = "oldPath") val oldPath: String,
    @ColumnInfo(name = "newPath") val newPath: String,
    /** pending -> applied -> reverted | failed */
    @ColumnInfo(name = "status") val status: String = OperationItemStatus.PENDING,
)

object OperationItemStatus {
    const val PENDING = "pending"
    const val APPLIED = "applied"
    const val REVERTED = "reverted"
    const val FAILED = "failed"
}
