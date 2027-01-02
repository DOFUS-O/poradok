package ru.poryadok.core.`data`.db

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class OperationDao_Impl(
  __db: RoomDatabase,
) : OperationDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfOperationEntity: EntityInsertAdapter<OperationEntity>

  private val __insertAdapterOfOperationItemEntity: EntityInsertAdapter<OperationItemEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfOperationEntity = object : EntityInsertAdapter<OperationEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `operations` (`id`,`type`,`folderPath`,`startedAt`,`finishedAt`,`status`,`itemsCount`) VALUES (nullif(?, 0),?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OperationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.type)
        statement.bindText(3, entity.folderPath)
        statement.bindLong(4, entity.startedAt)
        val _tmpFinishedAt: Long? = entity.finishedAt
        if (_tmpFinishedAt == null) {
          statement.bindNull(5)
        } else {
          statement.bindLong(5, _tmpFinishedAt)
        }
        statement.bindText(6, entity.status)
        statement.bindLong(7, entity.itemsCount.toLong())
      }
    }
    this.__insertAdapterOfOperationItemEntity = object : EntityInsertAdapter<OperationItemEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `operation_items` (`operationId`,`seq`,`oldPath`,`newPath`,`status`) VALUES (?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: OperationItemEntity) {
        statement.bindLong(1, entity.operationId)
        statement.bindLong(2, entity.seq.toLong())
        statement.bindText(3, entity.oldPath)
        statement.bindText(4, entity.newPath)
        statement.bindText(5, entity.status)
      }
    }
  }

  public override suspend fun insertOperation(operation: OperationEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfOperationEntity.insertAndReturnId(_connection, operation)
    _result
  }

  public override suspend fun insertItems(items: List<OperationItemEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfOperationItemEntity.insert(_connection, items)
  }

  public override suspend fun planOperation(operation: OperationEntity, items: List<OperationItemEntity>): Long = performInTransactionSuspending(__db) {
    super@OperationDao_Impl.planOperation(operation, items)
  }

  public override suspend fun revertOperation(operationId: Long, finishedAt: Long): Unit = performInTransactionSuspending(__db) {
    super@OperationDao_Impl.revertOperation(operationId, finishedAt)
  }

  public override suspend fun operationById(operationId: Long): OperationEntity? {
    val _sql: String = "SELECT * FROM operations WHERE id = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, operationId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfFinishedAt: Int = getColumnIndexOrThrow(_stmt, "finishedAt")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfItemsCount: Int = getColumnIndexOrThrow(_stmt, "itemsCount")
        val _result: OperationEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpFolderPath: String
          _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpFinishedAt: Long?
          if (_stmt.isNull(_columnIndexOfFinishedAt)) {
            _tmpFinishedAt = null
          } else {
            _tmpFinishedAt = _stmt.getLong(_columnIndexOfFinishedAt)
          }
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpItemsCount: Int
          _tmpItemsCount = _stmt.getLong(_columnIndexOfItemsCount).toInt()
          _result = OperationEntity(_tmpId,_tmpType,_tmpFolderPath,_tmpStartedAt,_tmpFinishedAt,_tmpStatus,_tmpItemsCount)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun itemsOf(operationId: Long): List<OperationItemEntity> {
    val _sql: String = "SELECT * FROM operation_items WHERE operationId = ? ORDER BY seq ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, operationId)
        val _columnIndexOfOperationId: Int = getColumnIndexOrThrow(_stmt, "operationId")
        val _columnIndexOfSeq: Int = getColumnIndexOrThrow(_stmt, "seq")
        val _columnIndexOfOldPath: Int = getColumnIndexOrThrow(_stmt, "oldPath")
        val _columnIndexOfNewPath: Int = getColumnIndexOrThrow(_stmt, "newPath")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _result: MutableList<OperationItemEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: OperationItemEntity
          val _tmpOperationId: Long
          _tmpOperationId = _stmt.getLong(_columnIndexOfOperationId)
          val _tmpSeq: Int
          _tmpSeq = _stmt.getLong(_columnIndexOfSeq).toInt()
          val _tmpOldPath: String
          _tmpOldPath = _stmt.getText(_columnIndexOfOldPath)
          val _tmpNewPath: String
          _tmpNewPath = _stmt.getText(_columnIndexOfNewPath)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          _item = OperationItemEntity(_tmpOperationId,_tmpSeq,_tmpOldPath,_tmpNewPath,_tmpStatus)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun recentOperations(limit: Int): List<OperationEntity> {
    val _sql: String = "SELECT * FROM operations ORDER BY startedAt DESC LIMIT ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, limit.toLong())
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfFinishedAt: Int = getColumnIndexOrThrow(_stmt, "finishedAt")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfItemsCount: Int = getColumnIndexOrThrow(_stmt, "itemsCount")
        val _result: MutableList<OperationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: OperationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpFolderPath: String
          _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpFinishedAt: Long?
          if (_stmt.isNull(_columnIndexOfFinishedAt)) {
            _tmpFinishedAt = null
          } else {
            _tmpFinishedAt = _stmt.getLong(_columnIndexOfFinishedAt)
          }
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpItemsCount: Int
          _tmpItemsCount = _stmt.getLong(_columnIndexOfItemsCount).toInt()
          _item = OperationEntity(_tmpId,_tmpType,_tmpFolderPath,_tmpStartedAt,_tmpFinishedAt,_tmpStatus,_tmpItemsCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun operationsForFolder(folderPath: String): List<OperationEntity> {
    val _sql: String = "SELECT * FROM operations WHERE folderPath = ? ORDER BY startedAt DESC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderPath)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfFinishedAt: Int = getColumnIndexOrThrow(_stmt, "finishedAt")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfItemsCount: Int = getColumnIndexOrThrow(_stmt, "itemsCount")
        val _result: MutableList<OperationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: OperationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpFolderPath: String
          _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpFinishedAt: Long?
          if (_stmt.isNull(_columnIndexOfFinishedAt)) {
            _tmpFinishedAt = null
          } else {
            _tmpFinishedAt = _stmt.getLong(_columnIndexOfFinishedAt)
          }
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpItemsCount: Int
          _tmpItemsCount = _stmt.getLong(_columnIndexOfItemsCount).toInt()
          _item = OperationEntity(_tmpId,_tmpType,_tmpFolderPath,_tmpStartedAt,_tmpFinishedAt,_tmpStatus,_tmpItemsCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun lastUndoneCandidate(): OperationEntity? {
    val _sql: String = """
        |
        |        SELECT * FROM operations
        |        WHERE status = 'done'
        |        ORDER BY startedAt DESC, id DESC
        |        LIMIT 1
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfFinishedAt: Int = getColumnIndexOrThrow(_stmt, "finishedAt")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfItemsCount: Int = getColumnIndexOrThrow(_stmt, "itemsCount")
        val _result: OperationEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpFolderPath: String
          _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpFinishedAt: Long?
          if (_stmt.isNull(_columnIndexOfFinishedAt)) {
            _tmpFinishedAt = null
          } else {
            _tmpFinishedAt = _stmt.getLong(_columnIndexOfFinishedAt)
          }
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpItemsCount: Int
          _tmpItemsCount = _stmt.getLong(_columnIndexOfItemsCount).toInt()
          _result = OperationEntity(_tmpId,_tmpType,_tmpFolderPath,_tmpStartedAt,_tmpFinishedAt,_tmpStatus,_tmpItemsCount)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun unfinishedOperations(): List<OperationEntity> {
    val _sql: String = "SELECT * FROM operations WHERE status IN ('planned', 'inProgress') ORDER BY startedAt ASC, id ASC"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfType: Int = getColumnIndexOrThrow(_stmt, "type")
        val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfFinishedAt: Int = getColumnIndexOrThrow(_stmt, "finishedAt")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfItemsCount: Int = getColumnIndexOrThrow(_stmt, "itemsCount")
        val _result: MutableList<OperationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: OperationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpType: String
          _tmpType = _stmt.getText(_columnIndexOfType)
          val _tmpFolderPath: String
          _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
          val _tmpStartedAt: Long
          _tmpStartedAt = _stmt.getLong(_columnIndexOfStartedAt)
          val _tmpFinishedAt: Long?
          if (_stmt.isNull(_columnIndexOfFinishedAt)) {
            _tmpFinishedAt = null
          } else {
            _tmpFinishedAt = _stmt.getLong(_columnIndexOfFinishedAt)
          }
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpItemsCount: Int
          _tmpItemsCount = _stmt.getLong(_columnIndexOfItemsCount).toInt()
          _item = OperationEntity(_tmpId,_tmpType,_tmpFolderPath,_tmpStartedAt,_tmpFinishedAt,_tmpStatus,_tmpItemsCount)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setStatus(operationId: Long, status: String) {
    val _sql: String = "UPDATE operations SET status = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        _stmt.bindLong(_argIndex, operationId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun finishOperation(
    operationId: Long,
    status: String,
    finishedAt: Long,
  ) {
    val _sql: String = """
        |
        |        UPDATE operations
        |        SET status = ?, finishedAt = ?
        |        WHERE id = ?
        |        
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        _stmt.bindLong(_argIndex, finishedAt)
        _argIndex = 3
        _stmt.bindLong(_argIndex, operationId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setItemStatus(
    operationId: Long,
    seq: Int,
    status: String,
  ) {
    val _sql: String = "UPDATE operation_items SET status = ? WHERE operationId = ? AND seq = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, status)
        _argIndex = 2
        _stmt.bindLong(_argIndex, operationId)
        _argIndex = 3
        _stmt.bindLong(_argIndex, seq.toLong())
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun setAllItemsReverted(operationId: Long) {
    val _sql: String = "UPDATE operation_items SET status = 'reverted' WHERE operationId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, operationId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
