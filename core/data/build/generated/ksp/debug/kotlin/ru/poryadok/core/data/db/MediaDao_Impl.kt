package ru.poryadok.core.`data`.db

import androidx.paging.PagingSource
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.EntityUpsertAdapter
import androidx.room.RoomDatabase
import androidx.room.RoomRawQuery
import androidx.room.paging.LimitOffsetPagingSource
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performBlocking
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class MediaDao_Impl(
  __db: RoomDatabase,
) : MediaDao {
  private val __db: RoomDatabase

  private val __upsertAdapterOfFolderEntity: EntityUpsertAdapter<FolderEntity>

  private val __upsertAdapterOfMediaFileEntity: EntityUpsertAdapter<MediaFileEntity>
  init {
    this.__db = __db
    this.__upsertAdapterOfFolderEntity = EntityUpsertAdapter<FolderEntity>(object : EntityInsertAdapter<FolderEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `folders` (`path`,`name`,`isProtected`,`isService`,`isHidden`,`fileCount`,`totalSize`,`numberingStep`,`hasNumbering`,`lastScanAt`) VALUES (?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: FolderEntity) {
        statement.bindText(1, entity.path)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.isProtected) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        val _tmp_1: Int = if (entity.isService) 1 else 0
        statement.bindLong(4, _tmp_1.toLong())
        val _tmp_2: Int = if (entity.isHidden) 1 else 0
        statement.bindLong(5, _tmp_2.toLong())
        statement.bindLong(6, entity.fileCount.toLong())
        statement.bindLong(7, entity.totalSize)
        statement.bindLong(8, entity.numberingStep.toLong())
        val _tmp_3: Int = if (entity.hasNumbering) 1 else 0
        statement.bindLong(9, _tmp_3.toLong())
        statement.bindLong(10, entity.lastScanAt)
      }
    }, object : EntityDeleteOrUpdateAdapter<FolderEntity>() {
      protected override fun createQuery(): String = "UPDATE `folders` SET `path` = ?,`name` = ?,`isProtected` = ?,`isService` = ?,`isHidden` = ?,`fileCount` = ?,`totalSize` = ?,`numberingStep` = ?,`hasNumbering` = ?,`lastScanAt` = ? WHERE `path` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: FolderEntity) {
        statement.bindText(1, entity.path)
        statement.bindText(2, entity.name)
        val _tmp: Int = if (entity.isProtected) 1 else 0
        statement.bindLong(3, _tmp.toLong())
        val _tmp_1: Int = if (entity.isService) 1 else 0
        statement.bindLong(4, _tmp_1.toLong())
        val _tmp_2: Int = if (entity.isHidden) 1 else 0
        statement.bindLong(5, _tmp_2.toLong())
        statement.bindLong(6, entity.fileCount.toLong())
        statement.bindLong(7, entity.totalSize)
        statement.bindLong(8, entity.numberingStep.toLong())
        val _tmp_3: Int = if (entity.hasNumbering) 1 else 0
        statement.bindLong(9, _tmp_3.toLong())
        statement.bindLong(10, entity.lastScanAt)
        statement.bindText(11, entity.path)
      }
    })
    this.__upsertAdapterOfMediaFileEntity = EntityUpsertAdapter<MediaFileEntity>(object : EntityInsertAdapter<MediaFileEntity>() {
      protected override fun createQuery(): String = "INSERT INTO `media_files` (`id`,`path`,`folderPath`,`fileName`,`originalName`,`prefixNumber`,`isNumberedByApp`,`extension`,`mediaType`,`sizeBytes`,`dateAdded`,`dateModified`,`exifDateTaken`,`width`,`height`,`durationMs`,`mediaStoreId`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MediaFileEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.path)
        statement.bindText(3, entity.folderPath)
        statement.bindText(4, entity.fileName)
        statement.bindText(5, entity.originalName)
        val _tmpPrefixNumber: Int? = entity.prefixNumber
        if (_tmpPrefixNumber == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpPrefixNumber.toLong())
        }
        val _tmp: Int = if (entity.isNumberedByApp) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindText(8, entity.extension)
        statement.bindLong(9, entity.mediaType.toLong())
        statement.bindLong(10, entity.sizeBytes)
        statement.bindLong(11, entity.dateAdded)
        statement.bindLong(12, entity.dateModified)
        val _tmpExifDateTaken: Long? = entity.exifDateTaken
        if (_tmpExifDateTaken == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpExifDateTaken)
        }
        statement.bindLong(14, entity.width.toLong())
        statement.bindLong(15, entity.height.toLong())
        statement.bindLong(16, entity.durationMs)
        statement.bindLong(17, entity.mediaStoreId)
      }
    }, object : EntityDeleteOrUpdateAdapter<MediaFileEntity>() {
      protected override fun createQuery(): String = "UPDATE `media_files` SET `id` = ?,`path` = ?,`folderPath` = ?,`fileName` = ?,`originalName` = ?,`prefixNumber` = ?,`isNumberedByApp` = ?,`extension` = ?,`mediaType` = ?,`sizeBytes` = ?,`dateAdded` = ?,`dateModified` = ?,`exifDateTaken` = ?,`width` = ?,`height` = ?,`durationMs` = ?,`mediaStoreId` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: MediaFileEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.path)
        statement.bindText(3, entity.folderPath)
        statement.bindText(4, entity.fileName)
        statement.bindText(5, entity.originalName)
        val _tmpPrefixNumber: Int? = entity.prefixNumber
        if (_tmpPrefixNumber == null) {
          statement.bindNull(6)
        } else {
          statement.bindLong(6, _tmpPrefixNumber.toLong())
        }
        val _tmp: Int = if (entity.isNumberedByApp) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindText(8, entity.extension)
        statement.bindLong(9, entity.mediaType.toLong())
        statement.bindLong(10, entity.sizeBytes)
        statement.bindLong(11, entity.dateAdded)
        statement.bindLong(12, entity.dateModified)
        val _tmpExifDateTaken: Long? = entity.exifDateTaken
        if (_tmpExifDateTaken == null) {
          statement.bindNull(13)
        } else {
          statement.bindLong(13, _tmpExifDateTaken)
        }
        statement.bindLong(14, entity.width.toLong())
        statement.bindLong(15, entity.height.toLong())
        statement.bindLong(16, entity.durationMs)
        statement.bindLong(17, entity.mediaStoreId)
        statement.bindLong(18, entity.id)
      }
    })
  }

  public override suspend fun upsertFolders(folders: List<FolderEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfFolderEntity.upsert(_connection, folders)
  }

  public override suspend fun upsertFiles(files: List<MediaFileEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __upsertAdapterOfMediaFileEntity.upsert(_connection, files)
  }

  public override fun foldersByName(): List<FolderEntity> {
    val _sql: String = "SELECT * FROM folders ORDER BY name COLLATE NOCASE ASC"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsProtected: Int = getColumnIndexOrThrow(_stmt, "isProtected")
        val _columnIndexOfIsService: Int = getColumnIndexOrThrow(_stmt, "isService")
        val _columnIndexOfIsHidden: Int = getColumnIndexOrThrow(_stmt, "isHidden")
        val _columnIndexOfFileCount: Int = getColumnIndexOrThrow(_stmt, "fileCount")
        val _columnIndexOfTotalSize: Int = getColumnIndexOrThrow(_stmt, "totalSize")
        val _columnIndexOfNumberingStep: Int = getColumnIndexOrThrow(_stmt, "numberingStep")
        val _columnIndexOfHasNumbering: Int = getColumnIndexOrThrow(_stmt, "hasNumbering")
        val _columnIndexOfLastScanAt: Int = getColumnIndexOrThrow(_stmt, "lastScanAt")
        val _result: MutableList<FolderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FolderEntity
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsProtected: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsProtected).toInt()
          _tmpIsProtected = _tmp != 0
          val _tmpIsService: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsService).toInt()
          _tmpIsService = _tmp_1 != 0
          val _tmpIsHidden: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsHidden).toInt()
          _tmpIsHidden = _tmp_2 != 0
          val _tmpFileCount: Int
          _tmpFileCount = _stmt.getLong(_columnIndexOfFileCount).toInt()
          val _tmpTotalSize: Long
          _tmpTotalSize = _stmt.getLong(_columnIndexOfTotalSize)
          val _tmpNumberingStep: Int
          _tmpNumberingStep = _stmt.getLong(_columnIndexOfNumberingStep).toInt()
          val _tmpHasNumbering: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfHasNumbering).toInt()
          _tmpHasNumbering = _tmp_3 != 0
          val _tmpLastScanAt: Long
          _tmpLastScanAt = _stmt.getLong(_columnIndexOfLastScanAt)
          _item = FolderEntity(_tmpPath,_tmpName,_tmpIsProtected,_tmpIsService,_tmpIsHidden,_tmpFileCount,_tmpTotalSize,_tmpNumberingStep,_tmpHasNumbering,_tmpLastScanAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun foldersByCount(): List<FolderEntity> {
    val _sql: String = "SELECT * FROM folders ORDER BY fileCount DESC"
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsProtected: Int = getColumnIndexOrThrow(_stmt, "isProtected")
        val _columnIndexOfIsService: Int = getColumnIndexOrThrow(_stmt, "isService")
        val _columnIndexOfIsHidden: Int = getColumnIndexOrThrow(_stmt, "isHidden")
        val _columnIndexOfFileCount: Int = getColumnIndexOrThrow(_stmt, "fileCount")
        val _columnIndexOfTotalSize: Int = getColumnIndexOrThrow(_stmt, "totalSize")
        val _columnIndexOfNumberingStep: Int = getColumnIndexOrThrow(_stmt, "numberingStep")
        val _columnIndexOfHasNumbering: Int = getColumnIndexOrThrow(_stmt, "hasNumbering")
        val _columnIndexOfLastScanAt: Int = getColumnIndexOrThrow(_stmt, "lastScanAt")
        val _result: MutableList<FolderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FolderEntity
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsProtected: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsProtected).toInt()
          _tmpIsProtected = _tmp != 0
          val _tmpIsService: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsService).toInt()
          _tmpIsService = _tmp_1 != 0
          val _tmpIsHidden: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsHidden).toInt()
          _tmpIsHidden = _tmp_2 != 0
          val _tmpFileCount: Int
          _tmpFileCount = _stmt.getLong(_columnIndexOfFileCount).toInt()
          val _tmpTotalSize: Long
          _tmpTotalSize = _stmt.getLong(_columnIndexOfTotalSize)
          val _tmpNumberingStep: Int
          _tmpNumberingStep = _stmt.getLong(_columnIndexOfNumberingStep).toInt()
          val _tmpHasNumbering: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfHasNumbering).toInt()
          _tmpHasNumbering = _tmp_3 != 0
          val _tmpLastScanAt: Long
          _tmpLastScanAt = _stmt.getLong(_columnIndexOfLastScanAt)
          _item = FolderEntity(_tmpPath,_tmpName,_tmpIsProtected,_tmpIsService,_tmpIsHidden,_tmpFileCount,_tmpTotalSize,_tmpNumberingStep,_tmpHasNumbering,_tmpLastScanAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun folderByPath(path: String): FolderEntity? {
    val _sql: String = "SELECT * FROM folders WHERE path = ? LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, path)
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsProtected: Int = getColumnIndexOrThrow(_stmt, "isProtected")
        val _columnIndexOfIsService: Int = getColumnIndexOrThrow(_stmt, "isService")
        val _columnIndexOfIsHidden: Int = getColumnIndexOrThrow(_stmt, "isHidden")
        val _columnIndexOfFileCount: Int = getColumnIndexOrThrow(_stmt, "fileCount")
        val _columnIndexOfTotalSize: Int = getColumnIndexOrThrow(_stmt, "totalSize")
        val _columnIndexOfNumberingStep: Int = getColumnIndexOrThrow(_stmt, "numberingStep")
        val _columnIndexOfHasNumbering: Int = getColumnIndexOrThrow(_stmt, "hasNumbering")
        val _columnIndexOfLastScanAt: Int = getColumnIndexOrThrow(_stmt, "lastScanAt")
        val _result: FolderEntity?
        if (_stmt.step()) {
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsProtected: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsProtected).toInt()
          _tmpIsProtected = _tmp != 0
          val _tmpIsService: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsService).toInt()
          _tmpIsService = _tmp_1 != 0
          val _tmpIsHidden: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsHidden).toInt()
          _tmpIsHidden = _tmp_2 != 0
          val _tmpFileCount: Int
          _tmpFileCount = _stmt.getLong(_columnIndexOfFileCount).toInt()
          val _tmpTotalSize: Long
          _tmpTotalSize = _stmt.getLong(_columnIndexOfTotalSize)
          val _tmpNumberingStep: Int
          _tmpNumberingStep = _stmt.getLong(_columnIndexOfNumberingStep).toInt()
          val _tmpHasNumbering: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfHasNumbering).toInt()
          _tmpHasNumbering = _tmp_3 != 0
          val _tmpLastScanAt: Long
          _tmpLastScanAt = _stmt.getLong(_columnIndexOfLastScanAt)
          _result = FolderEntity(_tmpPath,_tmpName,_tmpIsProtected,_tmpIsService,_tmpIsHidden,_tmpFileCount,_tmpTotalSize,_tmpNumberingStep,_tmpHasNumbering,_tmpLastScanAt)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun filesByMyOrder(folderPath: String): PagingSource<Int, MediaFileEntity> {
    val _sql: String = """
        |
        |        SELECT * FROM media_files
        |        WHERE folderPath = ?
        |        ORDER BY
        |            CASE WHEN prefixNumber IS NULL THEN 1 ELSE 0 END ASC,
        |            prefixNumber ASC,
        |            dateAdded DESC
        |        
        """.trimMargin()
    val _rawQuery: RoomRawQuery = RoomRawQuery(_sql) { _stmt ->
      var _argIndex: Int = 1
      _stmt.bindText(_argIndex, folderPath)
    }
    return object : LimitOffsetPagingSource<MediaFileEntity>(_rawQuery, __db, "media_files") {
      protected override suspend fun convertRows(limitOffsetQuery: RoomRawQuery, itemCount: Int): List<MediaFileEntity> = performSuspending(__db, true, false) { _connection ->
        val _stmt: SQLiteStatement = _connection.prepare(limitOffsetQuery.sql)
        limitOffsetQuery.getBindingFunction().invoke(_stmt)
        try {
          val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
          val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
          val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
          val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
          val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
          val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
          val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
          val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
          val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
          val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
          val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
          val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
          val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
          val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
          val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
          val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
          val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
          val _result: MutableList<MediaFileEntity> = mutableListOf()
          while (_stmt.step()) {
            val _item: MediaFileEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpPath: String
            _tmpPath = _stmt.getText(_columnIndexOfPath)
            val _tmpFolderPath: String
            _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
            val _tmpFileName: String
            _tmpFileName = _stmt.getText(_columnIndexOfFileName)
            val _tmpOriginalName: String
            _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
            val _tmpPrefixNumber: Int?
            if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
              _tmpPrefixNumber = null
            } else {
              _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
            }
            val _tmpIsNumberedByApp: Boolean
            val _tmp: Int
            _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
            _tmpIsNumberedByApp = _tmp != 0
            val _tmpExtension: String
            _tmpExtension = _stmt.getText(_columnIndexOfExtension)
            val _tmpMediaType: Int
            _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
            val _tmpSizeBytes: Long
            _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
            val _tmpDateAdded: Long
            _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
            val _tmpDateModified: Long
            _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
            val _tmpExifDateTaken: Long?
            if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
              _tmpExifDateTaken = null
            } else {
              _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
            }
            val _tmpWidth: Int
            _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
            val _tmpHeight: Int
            _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
            val _tmpDurationMs: Long
            _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
            val _tmpMediaStoreId: Long
            _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
            _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
            _result.add(_item)
          }
          _result
        } finally {
          _stmt.close()
        }
      }
    }
  }

  public override suspend fun countFiles(folderPath: String): Int {
    val _sql: String = "SELECT COUNT(*) FROM media_files WHERE folderPath = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderPath)
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun unnumberedFiles(folderPath: String): List<MediaFileEntity> {
    val _sql: String = """
        |
        |        SELECT * FROM media_files
        |        WHERE folderPath = ? AND prefixNumber IS NULL
        |        ORDER BY dateAdded DESC
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderPath)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
        val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
        val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
        val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
        val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
        val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
        val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
        val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
        val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
        val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
        val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
        val _result: MutableList<MediaFileEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MediaFileEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpFolderPath: String
          _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
          val _tmpFileName: String
          _tmpFileName = _stmt.getText(_columnIndexOfFileName)
          val _tmpOriginalName: String
          _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
          val _tmpPrefixNumber: Int?
          if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
            _tmpPrefixNumber = null
          } else {
            _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
          }
          val _tmpIsNumberedByApp: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
          _tmpIsNumberedByApp = _tmp != 0
          val _tmpExtension: String
          _tmpExtension = _stmt.getText(_columnIndexOfExtension)
          val _tmpMediaType: Int
          _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
          val _tmpSizeBytes: Long
          _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpDateModified: Long
          _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
          val _tmpExifDateTaken: Long?
          if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
            _tmpExifDateTaken = null
          } else {
            _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
          }
          val _tmpWidth: Int
          _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
          val _tmpHeight: Int
          _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun numberedByAppFiles(folderPath: String): List<MediaFileEntity> {
    val _sql: String = """
        |
        |        SELECT * FROM media_files
        |        WHERE folderPath = ? AND isNumberedByApp = 1
        |        ORDER BY prefixNumber ASC
        |        
        """.trimMargin()
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, folderPath)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
        val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
        val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
        val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
        val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
        val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
        val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
        val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
        val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
        val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
        val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
        val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
        val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
        val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
        val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
        val _result: MutableList<MediaFileEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: MediaFileEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpFolderPath: String
          _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
          val _tmpFileName: String
          _tmpFileName = _stmt.getText(_columnIndexOfFileName)
          val _tmpOriginalName: String
          _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
          val _tmpPrefixNumber: Int?
          if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
            _tmpPrefixNumber = null
          } else {
            _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
          }
          val _tmpIsNumberedByApp: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
          _tmpIsNumberedByApp = _tmp != 0
          val _tmpExtension: String
          _tmpExtension = _stmt.getText(_columnIndexOfExtension)
          val _tmpMediaType: Int
          _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
          val _tmpSizeBytes: Long
          _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
          val _tmpDateAdded: Long
          _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
          val _tmpDateModified: Long
          _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
          val _tmpExifDateTaken: Long?
          if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
            _tmpExifDateTaken = null
          } else {
            _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
          }
          val _tmpWidth: Int
          _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
          val _tmpHeight: Int
          _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
          val _tmpDurationMs: Long
          _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
          val _tmpMediaStoreId: Long
          _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
          _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun visibleFoldersByName(): List<FolderEntity> {
    val _sql: String = """
        |
        |        SELECT * FROM folders
        |        WHERE isService = 0 AND isHidden = 0
        |        ORDER BY name COLLATE NOCASE ASC
        |        
        """.trimMargin()
    return performBlocking(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfIsProtected: Int = getColumnIndexOrThrow(_stmt, "isProtected")
        val _columnIndexOfIsService: Int = getColumnIndexOrThrow(_stmt, "isService")
        val _columnIndexOfIsHidden: Int = getColumnIndexOrThrow(_stmt, "isHidden")
        val _columnIndexOfFileCount: Int = getColumnIndexOrThrow(_stmt, "fileCount")
        val _columnIndexOfTotalSize: Int = getColumnIndexOrThrow(_stmt, "totalSize")
        val _columnIndexOfNumberingStep: Int = getColumnIndexOrThrow(_stmt, "numberingStep")
        val _columnIndexOfHasNumbering: Int = getColumnIndexOrThrow(_stmt, "hasNumbering")
        val _columnIndexOfLastScanAt: Int = getColumnIndexOrThrow(_stmt, "lastScanAt")
        val _result: MutableList<FolderEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: FolderEntity
          val _tmpPath: String
          _tmpPath = _stmt.getText(_columnIndexOfPath)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpIsProtected: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsProtected).toInt()
          _tmpIsProtected = _tmp != 0
          val _tmpIsService: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsService).toInt()
          _tmpIsService = _tmp_1 != 0
          val _tmpIsHidden: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsHidden).toInt()
          _tmpIsHidden = _tmp_2 != 0
          val _tmpFileCount: Int
          _tmpFileCount = _stmt.getLong(_columnIndexOfFileCount).toInt()
          val _tmpTotalSize: Long
          _tmpTotalSize = _stmt.getLong(_columnIndexOfTotalSize)
          val _tmpNumberingStep: Int
          _tmpNumberingStep = _stmt.getLong(_columnIndexOfNumberingStep).toInt()
          val _tmpHasNumbering: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfHasNumbering).toInt()
          _tmpHasNumbering = _tmp_3 != 0
          val _tmpLastScanAt: Long
          _tmpLastScanAt = _stmt.getLong(_columnIndexOfLastScanAt)
          _item = FolderEntity(_tmpPath,_tmpName,_tmpIsProtected,_tmpIsService,_tmpIsHidden,_tmpFileCount,_tmpTotalSize,_tmpNumberingStep,_tmpHasNumbering,_tmpLastScanAt)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun filesByMyOrderPaging(folderPath: String): PagingSource<Int, MediaFileEntity> {
    val _sql: String = """
        |
        |        SELECT * FROM media_files
        |        WHERE folderPath = ?
        |        ORDER BY
        |            CASE WHEN prefixNumber IS NULL THEN 1 ELSE 0 END ASC,
        |            prefixNumber ASC,
        |            dateAdded DESC
        |        
        """.trimMargin()
    val _rawQuery: RoomRawQuery = RoomRawQuery(_sql) { _stmt ->
      var _argIndex: Int = 1
      _stmt.bindText(_argIndex, folderPath)
    }
    return object : LimitOffsetPagingSource<MediaFileEntity>(_rawQuery, __db, "media_files") {
      protected override suspend fun convertRows(limitOffsetQuery: RoomRawQuery, itemCount: Int): List<MediaFileEntity> = performSuspending(__db, true, false) { _connection ->
        val _stmt: SQLiteStatement = _connection.prepare(limitOffsetQuery.sql)
        limitOffsetQuery.getBindingFunction().invoke(_stmt)
        try {
          val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
          val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
          val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
          val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
          val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
          val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
          val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
          val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
          val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
          val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
          val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
          val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
          val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
          val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
          val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
          val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
          val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
          val _result: MutableList<MediaFileEntity> = mutableListOf()
          while (_stmt.step()) {
            val _item: MediaFileEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpPath: String
            _tmpPath = _stmt.getText(_columnIndexOfPath)
            val _tmpFolderPath: String
            _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
            val _tmpFileName: String
            _tmpFileName = _stmt.getText(_columnIndexOfFileName)
            val _tmpOriginalName: String
            _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
            val _tmpPrefixNumber: Int?
            if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
              _tmpPrefixNumber = null
            } else {
              _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
            }
            val _tmpIsNumberedByApp: Boolean
            val _tmp: Int
            _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
            _tmpIsNumberedByApp = _tmp != 0
            val _tmpExtension: String
            _tmpExtension = _stmt.getText(_columnIndexOfExtension)
            val _tmpMediaType: Int
            _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
            val _tmpSizeBytes: Long
            _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
            val _tmpDateAdded: Long
            _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
            val _tmpDateModified: Long
            _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
            val _tmpExifDateTaken: Long?
            if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
              _tmpExifDateTaken = null
            } else {
              _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
            }
            val _tmpWidth: Int
            _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
            val _tmpHeight: Int
            _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
            val _tmpDurationMs: Long
            _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
            val _tmpMediaStoreId: Long
            _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
            _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
            _result.add(_item)
          }
          _result
        } finally {
          _stmt.close()
        }
      }
    }
  }

  public override fun filesByDateAddedPaging(folderPath: String): PagingSource<Int, MediaFileEntity> {
    val _sql: String = "SELECT * FROM media_files WHERE folderPath = ? ORDER BY dateAdded DESC"
    val _rawQuery: RoomRawQuery = RoomRawQuery(_sql) { _stmt ->
      var _argIndex: Int = 1
      _stmt.bindText(_argIndex, folderPath)
    }
    return object : LimitOffsetPagingSource<MediaFileEntity>(_rawQuery, __db, "media_files") {
      protected override suspend fun convertRows(limitOffsetQuery: RoomRawQuery, itemCount: Int): List<MediaFileEntity> = performSuspending(__db, true, false) { _connection ->
        val _stmt: SQLiteStatement = _connection.prepare(limitOffsetQuery.sql)
        limitOffsetQuery.getBindingFunction().invoke(_stmt)
        try {
          val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
          val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
          val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
          val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
          val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
          val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
          val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
          val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
          val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
          val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
          val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
          val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
          val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
          val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
          val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
          val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
          val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
          val _result: MutableList<MediaFileEntity> = mutableListOf()
          while (_stmt.step()) {
            val _item: MediaFileEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpPath: String
            _tmpPath = _stmt.getText(_columnIndexOfPath)
            val _tmpFolderPath: String
            _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
            val _tmpFileName: String
            _tmpFileName = _stmt.getText(_columnIndexOfFileName)
            val _tmpOriginalName: String
            _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
            val _tmpPrefixNumber: Int?
            if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
              _tmpPrefixNumber = null
            } else {
              _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
            }
            val _tmpIsNumberedByApp: Boolean
            val _tmp: Int
            _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
            _tmpIsNumberedByApp = _tmp != 0
            val _tmpExtension: String
            _tmpExtension = _stmt.getText(_columnIndexOfExtension)
            val _tmpMediaType: Int
            _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
            val _tmpSizeBytes: Long
            _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
            val _tmpDateAdded: Long
            _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
            val _tmpDateModified: Long
            _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
            val _tmpExifDateTaken: Long?
            if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
              _tmpExifDateTaken = null
            } else {
              _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
            }
            val _tmpWidth: Int
            _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
            val _tmpHeight: Int
            _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
            val _tmpDurationMs: Long
            _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
            val _tmpMediaStoreId: Long
            _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
            _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
            _result.add(_item)
          }
          _result
        } finally {
          _stmt.close()
        }
      }
    }
  }

  public override fun filesByExifDatePaging(folderPath: String): PagingSource<Int, MediaFileEntity> {
    val _sql: String = "SELECT * FROM media_files WHERE folderPath = ? ORDER BY exifDateTaken DESC"
    val _rawQuery: RoomRawQuery = RoomRawQuery(_sql) { _stmt ->
      var _argIndex: Int = 1
      _stmt.bindText(_argIndex, folderPath)
    }
    return object : LimitOffsetPagingSource<MediaFileEntity>(_rawQuery, __db, "media_files") {
      protected override suspend fun convertRows(limitOffsetQuery: RoomRawQuery, itemCount: Int): List<MediaFileEntity> = performSuspending(__db, true, false) { _connection ->
        val _stmt: SQLiteStatement = _connection.prepare(limitOffsetQuery.sql)
        limitOffsetQuery.getBindingFunction().invoke(_stmt)
        try {
          val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
          val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
          val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
          val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
          val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
          val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
          val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
          val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
          val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
          val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
          val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
          val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
          val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
          val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
          val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
          val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
          val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
          val _result: MutableList<MediaFileEntity> = mutableListOf()
          while (_stmt.step()) {
            val _item: MediaFileEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpPath: String
            _tmpPath = _stmt.getText(_columnIndexOfPath)
            val _tmpFolderPath: String
            _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
            val _tmpFileName: String
            _tmpFileName = _stmt.getText(_columnIndexOfFileName)
            val _tmpOriginalName: String
            _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
            val _tmpPrefixNumber: Int?
            if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
              _tmpPrefixNumber = null
            } else {
              _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
            }
            val _tmpIsNumberedByApp: Boolean
            val _tmp: Int
            _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
            _tmpIsNumberedByApp = _tmp != 0
            val _tmpExtension: String
            _tmpExtension = _stmt.getText(_columnIndexOfExtension)
            val _tmpMediaType: Int
            _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
            val _tmpSizeBytes: Long
            _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
            val _tmpDateAdded: Long
            _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
            val _tmpDateModified: Long
            _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
            val _tmpExifDateTaken: Long?
            if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
              _tmpExifDateTaken = null
            } else {
              _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
            }
            val _tmpWidth: Int
            _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
            val _tmpHeight: Int
            _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
            val _tmpDurationMs: Long
            _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
            val _tmpMediaStoreId: Long
            _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
            _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
            _result.add(_item)
          }
          _result
        } finally {
          _stmt.close()
        }
      }
    }
  }

  public override fun filesByNamePaging(folderPath: String): PagingSource<Int, MediaFileEntity> {
    val _sql: String = "SELECT * FROM media_files WHERE folderPath = ? ORDER BY fileName COLLATE NOCASE ASC"
    val _rawQuery: RoomRawQuery = RoomRawQuery(_sql) { _stmt ->
      var _argIndex: Int = 1
      _stmt.bindText(_argIndex, folderPath)
    }
    return object : LimitOffsetPagingSource<MediaFileEntity>(_rawQuery, __db, "media_files") {
      protected override suspend fun convertRows(limitOffsetQuery: RoomRawQuery, itemCount: Int): List<MediaFileEntity> = performSuspending(__db, true, false) { _connection ->
        val _stmt: SQLiteStatement = _connection.prepare(limitOffsetQuery.sql)
        limitOffsetQuery.getBindingFunction().invoke(_stmt)
        try {
          val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
          val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
          val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
          val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
          val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
          val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
          val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
          val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
          val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
          val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
          val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
          val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
          val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
          val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
          val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
          val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
          val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
          val _result: MutableList<MediaFileEntity> = mutableListOf()
          while (_stmt.step()) {
            val _item: MediaFileEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpPath: String
            _tmpPath = _stmt.getText(_columnIndexOfPath)
            val _tmpFolderPath: String
            _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
            val _tmpFileName: String
            _tmpFileName = _stmt.getText(_columnIndexOfFileName)
            val _tmpOriginalName: String
            _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
            val _tmpPrefixNumber: Int?
            if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
              _tmpPrefixNumber = null
            } else {
              _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
            }
            val _tmpIsNumberedByApp: Boolean
            val _tmp: Int
            _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
            _tmpIsNumberedByApp = _tmp != 0
            val _tmpExtension: String
            _tmpExtension = _stmt.getText(_columnIndexOfExtension)
            val _tmpMediaType: Int
            _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
            val _tmpSizeBytes: Long
            _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
            val _tmpDateAdded: Long
            _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
            val _tmpDateModified: Long
            _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
            val _tmpExifDateTaken: Long?
            if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
              _tmpExifDateTaken = null
            } else {
              _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
            }
            val _tmpWidth: Int
            _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
            val _tmpHeight: Int
            _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
            val _tmpDurationMs: Long
            _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
            val _tmpMediaStoreId: Long
            _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
            _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
            _result.add(_item)
          }
          _result
        } finally {
          _stmt.close()
        }
      }
    }
  }

  public override fun filesBySizePaging(folderPath: String): PagingSource<Int, MediaFileEntity> {
    val _sql: String = "SELECT * FROM media_files WHERE folderPath = ? ORDER BY sizeBytes DESC"
    val _rawQuery: RoomRawQuery = RoomRawQuery(_sql) { _stmt ->
      var _argIndex: Int = 1
      _stmt.bindText(_argIndex, folderPath)
    }
    return object : LimitOffsetPagingSource<MediaFileEntity>(_rawQuery, __db, "media_files") {
      protected override suspend fun convertRows(limitOffsetQuery: RoomRawQuery, itemCount: Int): List<MediaFileEntity> = performSuspending(__db, true, false) { _connection ->
        val _stmt: SQLiteStatement = _connection.prepare(limitOffsetQuery.sql)
        limitOffsetQuery.getBindingFunction().invoke(_stmt)
        try {
          val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
          val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
          val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
          val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
          val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
          val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
          val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
          val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
          val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
          val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
          val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
          val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
          val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
          val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
          val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
          val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
          val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
          val _result: MutableList<MediaFileEntity> = mutableListOf()
          while (_stmt.step()) {
            val _item: MediaFileEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpPath: String
            _tmpPath = _stmt.getText(_columnIndexOfPath)
            val _tmpFolderPath: String
            _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
            val _tmpFileName: String
            _tmpFileName = _stmt.getText(_columnIndexOfFileName)
            val _tmpOriginalName: String
            _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
            val _tmpPrefixNumber: Int?
            if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
              _tmpPrefixNumber = null
            } else {
              _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
            }
            val _tmpIsNumberedByApp: Boolean
            val _tmp: Int
            _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
            _tmpIsNumberedByApp = _tmp != 0
            val _tmpExtension: String
            _tmpExtension = _stmt.getText(_columnIndexOfExtension)
            val _tmpMediaType: Int
            _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
            val _tmpSizeBytes: Long
            _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
            val _tmpDateAdded: Long
            _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
            val _tmpDateModified: Long
            _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
            val _tmpExifDateTaken: Long?
            if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
              _tmpExifDateTaken = null
            } else {
              _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
            }
            val _tmpWidth: Int
            _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
            val _tmpHeight: Int
            _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
            val _tmpDurationMs: Long
            _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
            val _tmpMediaStoreId: Long
            _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
            _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
            _result.add(_item)
          }
          _result
        } finally {
          _stmt.close()
        }
      }
    }
  }

  public override fun filesByTypePaging(folderPath: String): PagingSource<Int, MediaFileEntity> {
    val _sql: String = "SELECT * FROM media_files WHERE folderPath = ? ORDER BY mediaType ASC, fileName COLLATE NOCASE ASC"
    val _rawQuery: RoomRawQuery = RoomRawQuery(_sql) { _stmt ->
      var _argIndex: Int = 1
      _stmt.bindText(_argIndex, folderPath)
    }
    return object : LimitOffsetPagingSource<MediaFileEntity>(_rawQuery, __db, "media_files") {
      protected override suspend fun convertRows(limitOffsetQuery: RoomRawQuery, itemCount: Int): List<MediaFileEntity> = performSuspending(__db, true, false) { _connection ->
        val _stmt: SQLiteStatement = _connection.prepare(limitOffsetQuery.sql)
        limitOffsetQuery.getBindingFunction().invoke(_stmt)
        try {
          val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
          val _columnIndexOfPath: Int = getColumnIndexOrThrow(_stmt, "path")
          val _columnIndexOfFolderPath: Int = getColumnIndexOrThrow(_stmt, "folderPath")
          val _columnIndexOfFileName: Int = getColumnIndexOrThrow(_stmt, "fileName")
          val _columnIndexOfOriginalName: Int = getColumnIndexOrThrow(_stmt, "originalName")
          val _columnIndexOfPrefixNumber: Int = getColumnIndexOrThrow(_stmt, "prefixNumber")
          val _columnIndexOfIsNumberedByApp: Int = getColumnIndexOrThrow(_stmt, "isNumberedByApp")
          val _columnIndexOfExtension: Int = getColumnIndexOrThrow(_stmt, "extension")
          val _columnIndexOfMediaType: Int = getColumnIndexOrThrow(_stmt, "mediaType")
          val _columnIndexOfSizeBytes: Int = getColumnIndexOrThrow(_stmt, "sizeBytes")
          val _columnIndexOfDateAdded: Int = getColumnIndexOrThrow(_stmt, "dateAdded")
          val _columnIndexOfDateModified: Int = getColumnIndexOrThrow(_stmt, "dateModified")
          val _columnIndexOfExifDateTaken: Int = getColumnIndexOrThrow(_stmt, "exifDateTaken")
          val _columnIndexOfWidth: Int = getColumnIndexOrThrow(_stmt, "width")
          val _columnIndexOfHeight: Int = getColumnIndexOrThrow(_stmt, "height")
          val _columnIndexOfDurationMs: Int = getColumnIndexOrThrow(_stmt, "durationMs")
          val _columnIndexOfMediaStoreId: Int = getColumnIndexOrThrow(_stmt, "mediaStoreId")
          val _result: MutableList<MediaFileEntity> = mutableListOf()
          while (_stmt.step()) {
            val _item: MediaFileEntity
            val _tmpId: Long
            _tmpId = _stmt.getLong(_columnIndexOfId)
            val _tmpPath: String
            _tmpPath = _stmt.getText(_columnIndexOfPath)
            val _tmpFolderPath: String
            _tmpFolderPath = _stmt.getText(_columnIndexOfFolderPath)
            val _tmpFileName: String
            _tmpFileName = _stmt.getText(_columnIndexOfFileName)
            val _tmpOriginalName: String
            _tmpOriginalName = _stmt.getText(_columnIndexOfOriginalName)
            val _tmpPrefixNumber: Int?
            if (_stmt.isNull(_columnIndexOfPrefixNumber)) {
              _tmpPrefixNumber = null
            } else {
              _tmpPrefixNumber = _stmt.getLong(_columnIndexOfPrefixNumber).toInt()
            }
            val _tmpIsNumberedByApp: Boolean
            val _tmp: Int
            _tmp = _stmt.getLong(_columnIndexOfIsNumberedByApp).toInt()
            _tmpIsNumberedByApp = _tmp != 0
            val _tmpExtension: String
            _tmpExtension = _stmt.getText(_columnIndexOfExtension)
            val _tmpMediaType: Int
            _tmpMediaType = _stmt.getLong(_columnIndexOfMediaType).toInt()
            val _tmpSizeBytes: Long
            _tmpSizeBytes = _stmt.getLong(_columnIndexOfSizeBytes)
            val _tmpDateAdded: Long
            _tmpDateAdded = _stmt.getLong(_columnIndexOfDateAdded)
            val _tmpDateModified: Long
            _tmpDateModified = _stmt.getLong(_columnIndexOfDateModified)
            val _tmpExifDateTaken: Long?
            if (_stmt.isNull(_columnIndexOfExifDateTaken)) {
              _tmpExifDateTaken = null
            } else {
              _tmpExifDateTaken = _stmt.getLong(_columnIndexOfExifDateTaken)
            }
            val _tmpWidth: Int
            _tmpWidth = _stmt.getLong(_columnIndexOfWidth).toInt()
            val _tmpHeight: Int
            _tmpHeight = _stmt.getLong(_columnIndexOfHeight).toInt()
            val _tmpDurationMs: Long
            _tmpDurationMs = _stmt.getLong(_columnIndexOfDurationMs)
            val _tmpMediaStoreId: Long
            _tmpMediaStoreId = _stmt.getLong(_columnIndexOfMediaStoreId)
            _item = MediaFileEntity(_tmpId,_tmpPath,_tmpFolderPath,_tmpFileName,_tmpOriginalName,_tmpPrefixNumber,_tmpIsNumberedByApp,_tmpExtension,_tmpMediaType,_tmpSizeBytes,_tmpDateAdded,_tmpDateModified,_tmpExifDateTaken,_tmpWidth,_tmpHeight,_tmpDurationMs,_tmpMediaStoreId)
            _result.add(_item)
          }
          _result
        } finally {
          _stmt.close()
        }
      }
    }
  }

  public override suspend fun deleteMissingExcept(keptPaths: List<String>) {
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("DELETE FROM media_files WHERE path NOT IN (")
    val _inputSize: Int = keptPaths.size
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        for (_item: String in keptPaths) {
          _stmt.bindText(_argIndex, _item)
          _argIndex++
        }
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateFilePath(
    oldPath: String,
    newPath: String,
    newFileName: String,
    prefixNumber: Int?,
    isNumberedByApp: Boolean,
  ) {
    val _sql: String = """
        |
        |        UPDATE media_files
        |        SET path = ?,
        |            fileName = ?,
        |            prefixNumber = ?,
        |            isNumberedByApp = ?
        |        WHERE path = ?
        |        
        """.trimMargin()
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindText(_argIndex, newPath)
        _argIndex = 2
        _stmt.bindText(_argIndex, newFileName)
        _argIndex = 3
        if (prefixNumber == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, prefixNumber.toLong())
        }
        _argIndex = 4
        val _tmp: Int = if (isNumberedByApp) 1 else 0
        _stmt.bindLong(_argIndex, _tmp.toLong())
        _argIndex = 5
        _stmt.bindText(_argIndex, oldPath)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun updateExifDateTaken(id: Long, exifDateTaken: Long?) {
    val _sql: String = "UPDATE media_files SET exifDateTaken = ? WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        if (exifDateTaken == null) {
          _stmt.bindNull(_argIndex)
        } else {
          _stmt.bindLong(_argIndex, exifDateTaken)
        }
        _argIndex = 2
        _stmt.bindLong(_argIndex, id)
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
