package ru.poryadok.core.`data`.db

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _mediaDao: Lazy<MediaDao> = lazy {
    MediaDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(1, "145d1ee66d8c3db41dcb4a453a34461c", "097841cb28cc13560bccc7f9b30f1312") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `folders` (`path` TEXT NOT NULL, `name` TEXT NOT NULL, `isProtected` INTEGER NOT NULL DEFAULT 0, `isService` INTEGER NOT NULL DEFAULT 0, `isHidden` INTEGER NOT NULL DEFAULT 0, `fileCount` INTEGER NOT NULL DEFAULT 0, `totalSize` INTEGER NOT NULL DEFAULT 0, `numberingStep` INTEGER NOT NULL DEFAULT 100, `hasNumbering` INTEGER NOT NULL DEFAULT 0, `lastScanAt` INTEGER NOT NULL, PRIMARY KEY(`path`))")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_folders_name` ON `folders` (`name`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `media_files` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `path` TEXT NOT NULL, `folderPath` TEXT NOT NULL, `fileName` TEXT NOT NULL, `originalName` TEXT NOT NULL, `prefixNumber` INTEGER, `isNumberedByApp` INTEGER NOT NULL DEFAULT 0, `extension` TEXT NOT NULL, `mediaType` INTEGER NOT NULL, `sizeBytes` INTEGER NOT NULL, `dateAdded` INTEGER NOT NULL, `dateModified` INTEGER NOT NULL, `exifDateTaken` INTEGER, `width` INTEGER NOT NULL, `height` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `mediaStoreId` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_media_files_path` ON `media_files` (`path`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_media_files_folderPath` ON `media_files` (`folderPath`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_media_files_prefixNumber` ON `media_files` (`prefixNumber`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_media_files_dateAdded` ON `media_files` (`dateAdded`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_media_files_sizeBytes` ON `media_files` (`sizeBytes`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_media_files_mediaType` ON `media_files` (`mediaType`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '145d1ee66d8c3db41dcb4a453a34461c')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `folders`")
        connection.execSQL("DROP TABLE IF EXISTS `media_files`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsFolders: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFolders.put("path", TableInfo.Column("path", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("isProtected", TableInfo.Column("isProtected", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("isService", TableInfo.Column("isService", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("isHidden", TableInfo.Column("isHidden", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("fileCount", TableInfo.Column("fileCount", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("totalSize", TableInfo.Column("totalSize", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("numberingStep", TableInfo.Column("numberingStep", "INTEGER", true, 0, "100", TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("hasNumbering", TableInfo.Column("hasNumbering", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsFolders.put("lastScanAt", TableInfo.Column("lastScanAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFolders: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFolders: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesFolders.add(TableInfo.Index("index_folders_name", false, listOf("name"), listOf("ASC")))
        val _infoFolders: TableInfo = TableInfo("folders", _columnsFolders, _foreignKeysFolders, _indicesFolders)
        val _existingFolders: TableInfo = read(connection, "folders")
        if (!_infoFolders.equals(_existingFolders)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |folders(ru.poryadok.core.data.db.FolderEntity).
              | Expected:
              |""".trimMargin() + _infoFolders + """
              |
              | Found:
              |""".trimMargin() + _existingFolders)
        }
        val _columnsMediaFiles: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMediaFiles.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("path", TableInfo.Column("path", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("folderPath", TableInfo.Column("folderPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("fileName", TableInfo.Column("fileName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("originalName", TableInfo.Column("originalName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("prefixNumber", TableInfo.Column("prefixNumber", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("isNumberedByApp", TableInfo.Column("isNumberedByApp", "INTEGER", true, 0, "0", TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("extension", TableInfo.Column("extension", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("mediaType", TableInfo.Column("mediaType", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("sizeBytes", TableInfo.Column("sizeBytes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("dateAdded", TableInfo.Column("dateAdded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("dateModified", TableInfo.Column("dateModified", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("exifDateTaken", TableInfo.Column("exifDateTaken", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("width", TableInfo.Column("width", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("height", TableInfo.Column("height", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("durationMs", TableInfo.Column("durationMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMediaFiles.put("mediaStoreId", TableInfo.Column("mediaStoreId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMediaFiles: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMediaFiles: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesMediaFiles.add(TableInfo.Index("index_media_files_path", true, listOf("path"), listOf("ASC")))
        _indicesMediaFiles.add(TableInfo.Index("index_media_files_folderPath", false, listOf("folderPath"), listOf("ASC")))
        _indicesMediaFiles.add(TableInfo.Index("index_media_files_prefixNumber", false, listOf("prefixNumber"), listOf("ASC")))
        _indicesMediaFiles.add(TableInfo.Index("index_media_files_dateAdded", false, listOf("dateAdded"), listOf("ASC")))
        _indicesMediaFiles.add(TableInfo.Index("index_media_files_sizeBytes", false, listOf("sizeBytes"), listOf("ASC")))
        _indicesMediaFiles.add(TableInfo.Index("index_media_files_mediaType", false, listOf("mediaType"), listOf("ASC")))
        val _infoMediaFiles: TableInfo = TableInfo("media_files", _columnsMediaFiles, _foreignKeysMediaFiles, _indicesMediaFiles)
        val _existingMediaFiles: TableInfo = read(connection, "media_files")
        if (!_infoMediaFiles.equals(_existingMediaFiles)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |media_files(ru.poryadok.core.data.db.MediaFileEntity).
              | Expected:
              |""".trimMargin() + _infoMediaFiles + """
              |
              | Found:
              |""".trimMargin() + _existingMediaFiles)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "folders", "media_files")
  }

  public override fun clearAllTables() {
    super.performClear(false, "folders", "media_files")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(MediaDao::class, MediaDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun mediaDao(): MediaDao = _mediaDao.value
}
