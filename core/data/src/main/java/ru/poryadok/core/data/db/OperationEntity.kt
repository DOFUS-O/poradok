package ru.poryadok.core.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Журнал операций (ТЗ п.8, write-ahead по п.5): план пишется в БД до применения к файлам.
 * Типы — строковые коды из ТЗ: number / moveToTop / moveToPosition / drag /
 * renumberWindow / unnumber / copy / move / createFolder.
 * Статусы: planned -> inProgress -> done | failed; после отмены: undone.
 */
@Entity(
    tableName = "operations",
    indices = [
        Index(value = ["folderPath"]),
        Index(value = ["startedAt"]),
        Index(value = ["status"]),
    ],
)
data class OperationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "type") val type: String,
    @ColumnInfo(name = "folderPath") val folderPath: String,
    @ColumnInfo(name = "startedAt") val startedAt: Long,
    @ColumnInfo(name = "finishedAt") val finishedAt: Long? = null,
    @ColumnInfo(name = "status") val status: String = OperationStatus.PLANED,
    @ColumnInfo(name = "itemsCount", defaultValue = "0") val itemsCount: Int = 0,
)

object OperationType {
    const val NUMBER = "number"
    const val MOVE_TO_TOP = "moveToTop"
    const val MOVE_TO_POSITION = "moveToPosition"
    const val DRAG = "drag"
    const val RENUMBER_WINDOW = "renumberWindow"
    const val UNNUMBER = "unnumber"
    const val COPY = "copy"
    const val MOVE = "move"
    const val CREATE_FOLDER = "createFolder"
}

object OperationStatus {
    /** План записан в БД, файлы ещё не тронуты (write-ahead). */
    const val PLANED = "planned"
    const val IN_PROGRESS = "inProgress"
    const val DONE = "done"
    const val UNDONE = "undone"
    const val FAILED = "failed"
}
