package ru.poryadok.core.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction

/**
 * DAO журнала операций (ТЗ п.8, write-ahead по п.5).
 * Порядок работы: planOperation (статус planned) -> markItemApplied по мере
 * применения -> finishOperation(done/failed). Undo — revertOperation.
 */
@Dao
interface OperationDao {

    @Insert
    suspend fun insertOperation(operation: OperationEntity): Long

    @Insert
    suspend fun insertItems(items: List<OperationItemEntity>)

    /** Атомарная запись плана: операция + все её шаги (write-ahead). */
    @Transaction
    suspend fun planOperation(
        operation: OperationEntity,
        items: List<OperationItemEntity>,
    ): Long {
        val id = insertOperation(operation.copy(itemsCount = items.size))
        insertItems(items.map { it.copy(operationId = id) })
        return id
    }

    @Query("UPDATE operations SET status = :status WHERE id = :operationId")
    suspend fun setStatus(operationId: Long, status: String)

    @Query(
        """
        UPDATE operations
        SET status = :status, finishedAt = :finishedAt
        WHERE id = :operationId
        """
    )
    suspend fun finishOperation(operationId: Long, status: String, finishedAt: Long)

    @Query("UPDATE operation_items SET status = :status WHERE operationId = :operationId AND seq = :seq")
    suspend fun setItemStatus(operationId: Long, seq: Int, status: String)

    @Query("SELECT * FROM operations WHERE id = :operationId LIMIT 1")
    suspend fun operationById(operationId: Long): OperationEntity?

    @Query("SELECT * FROM operation_items WHERE operationId = :operationId ORDER BY seq ASC")
    suspend fun itemsOf(operationId: Long): List<OperationItemEntity>

    /** Лента журнала: последние операции первыми (по индексу startedAt). */
    @Query("SELECT * FROM operations ORDER BY startedAt DESC LIMIT :limit")
    suspend fun recentOperations(limit: Int): List<OperationEntity>

    /** Операции папки (по индексу folderPath). */
    @Query("SELECT * FROM operations WHERE folderPath = :folderPath ORDER BY startedAt DESC")
    suspend fun operationsForFolder(folderPath: String): List<OperationEntity>

    /**
     * Последняя отменяемая операция для Undo. Отменяем только завершённые (done);
     * partially-failed операции требуют ручного разбора (не отдаём в Undo молча).
     */
    @Query(
        """
        SELECT * FROM operations
        WHERE status = 'done'
        ORDER BY startedAt DESC, id DESC
        LIMIT 1
        """
    )
    suspend fun lastUndoneCandidate(): OperationEntity?

    /** Незавершённые операции после краха процесса — кандидаты на восстановление. */
    @Query("SELECT * FROM operations WHERE status IN ('planned', 'inProgress') ORDER BY startedAt ASC, id ASC")
    suspend fun unfinishedOperations(): List<OperationEntity>

    @Transaction
    suspend fun revertOperation(operationId: Long, finishedAt: Long) {
        setStatus(operationId, OperationStatus.UNDONE)
        setAllItemsReverted(operationId)
    }

    @Query("UPDATE operation_items SET status = 'reverted' WHERE operationId = :operationId")
    suspend fun setAllItemsReverted(operationId: Long)
}
