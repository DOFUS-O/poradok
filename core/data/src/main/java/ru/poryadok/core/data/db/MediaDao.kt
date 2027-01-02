package ru.poryadok.core.data.db

import androidx.paging.PagingSource
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MediaDao {

    @Upsert
    suspend fun upsertFolders(folders: List<FolderEntity>)

    @Upsert
    suspend fun upsertFiles(files: List<MediaFileEntity>)

    /** Удаление исчезнувших строк индекса батчами (IN-список <= 500, см. MediaStoreScanner.BATCH_SIZE). */
    @Query("DELETE FROM media_files WHERE path IN (:paths)")
    suspend fun deleteByPaths(paths: List<String>)

    @Deprecated("Опасен на больших библиотеках (IN из десятков тысяч аргументов); используйте deleteByPaths батчами")
    @Query("DELETE FROM media_files WHERE path NOT IN (:keptPaths)")
    suspend fun deleteMissingExcept(keptPaths: List<String>)

    @Query("SELECT COUNT(*) FROM media_files")
    suspend fun totalFiles(): Int

    /** Лёгкий снимок индекса для инкрементального прохода (только поля дельты). */
    @Query("SELECT path, fileName, sizeBytes, dateModified FROM media_files")
    suspend fun knownFileStamps(): List<FileStamp>

    @Query("SELECT path, folderPath FROM media_files")
    suspend fun allPathsAndFolders(): List<PathFolder>

    /** Агрегат папок (ТЗ п.8): fileCount / totalSize / hasNumbering. */
    @Query(
        """
        SELECT
            folderPath AS path,
            COUNT(*) AS fileCount,
            SUM(sizeBytes) AS totalSize,
            MAX(CASE WHEN prefixNumber IS NOT NULL THEN 1 ELSE 0 END) AS hasNumbering
        FROM media_files
        GROUP BY folderPath
        """
    )
    suspend fun folderStats(): List<FolderStatRow>

    @Query("SELECT * FROM folders ORDER BY name COLLATE NOCASE ASC")
    fun foldersByName(): List<FolderEntity>

    @Query("SELECT * FROM folders ORDER BY fileCount DESC")
    fun foldersByCount(): List<FolderEntity>

    @Query("SELECT * FROM folders WHERE path = :path LIMIT 1")
    suspend fun folderByPath(path: String): FolderEntity?

    /**
     * Сортировка «Мой порядок» (ТЗ п.2, п.7.2): сначала нумерованные по prefixNumber,
     * затем файлы без номера по дате добавления (новые сверху).
     */
    @Query(
        """
        SELECT * FROM media_files
        WHERE folderPath = :folderPath
        ORDER BY
            CASE WHEN prefixNumber IS NULL THEN 1 ELSE 0 END ASC,
            prefixNumber ASC,
            dateAdded DESC
        """
    )
    fun filesByMyOrder(folderPath: String): PagingSource<Int, MediaFileEntity>

    @Query("SELECT COUNT(*) FROM media_files WHERE folderPath = :folderPath")
    suspend fun countFiles(folderPath: String): Int

    /** Строка файла по пути (полноэкранный просмотр, «Свойства», ТЗ п.7.3). */
    @Query("SELECT * FROM media_files WHERE path = :path LIMIT 1")
    suspend fun fileByPath(path: String): MediaFileEntity?

    /**
     * Сосед сверху в «Моем порядке» — для свайпа назад в просмотрщике (ТЗ п.7.3).
     * Порядок сетки: нумерованные по prefixNumber, затем «хвост» без номера по
     * dateAdded (новые сверху). Ключи передаются из UI (ViewerKeys), чтобы не
     * дублировать составной ORDER BY в SQL и опираться на индекс folderPath.
     */
    @Query(
        """
        SELECT * FROM media_files
        WHERE folderPath = :folderPath AND (
            (prefixNumber IS NOT NULL AND :currentNumber IS NOT NULL AND prefixNumber < :currentNumber)
            OR (prefixNumber IS NULL AND :currentNumber IS NOT NULL)
            OR (prefixNumber IS NULL AND :currentNumber IS NULL AND dateAdded > :currentDateAdded)
        )
        ORDER BY
            CASE WHEN prefixNumber IS NULL THEN 1 ELSE 0 END DESC,
            prefixNumber DESC,
            dateAdded ASC
        LIMIT 1
        """
    )
    suspend fun prevInMyOrder(
        folderPath: String,
        currentNumber: Int?,
        currentDateAdded: Long,
    ): MediaFileEntity?

    /** Сосед снизу в «Моем порядке» — для свайпа вперёд в просмотрщике (ТЗ п.7.3). */
    @Query(
        """
        SELECT * FROM media_files
        WHERE folderPath = :folderPath AND (
            (prefixNumber IS NOT NULL AND :currentNumber IS NOT NULL AND prefixNumber > :currentNumber)
            OR (prefixNumber IS NOT NULL AND :currentNumber IS NULL)
            OR (prefixNumber IS NULL AND :currentNumber IS NULL AND dateAdded < :currentDateAdded)
        )
        ORDER BY
            CASE WHEN prefixNumber IS NULL THEN 1 ELSE 0 END ASC,
            prefixNumber ASC,
            dateAdded DESC
        LIMIT 1
        """
    )
    suspend fun nextInMyOrder(
        folderPath: String,
        currentNumber: Int?,
        currentDateAdded: Long,
    ): MediaFileEntity?

    /** Файлы папки без префиксов (для первичной нумерации, ТЗ п.4.2). */
    @Query(
        """
        SELECT * FROM media_files
        WHERE folderPath = :folderPath AND prefixNumber IS NULL
        ORDER BY dateAdded DESC
        """
    )
    suspend fun unnumberedFiles(folderPath: String): List<MediaFileEntity>

    /** Снятие нумерации (ТЗ п.4.6): все файлы, пронумерованные приложением. */
    @Query(
        """
        SELECT * FROM media_files
        WHERE folderPath = :folderPath AND isNumberedByApp = 1
        ORDER BY prefixNumber ASC
        """
    )
    suspend fun numberedByAppFiles(folderPath: String): List<MediaFileEntity>

    /** Обновление имени/префикса после переименования (path — уникальный индекс). */
    @Query(
        """
        UPDATE media_files
        SET path = :newPath,
            fileName = :newFileName,
            prefixNumber = :prefixNumber,
            isNumberedByApp = :isNumberedByApp
        WHERE path = :oldPath
        """
    )
    suspend fun updateFilePath(
        oldPath: String,
        newPath: String,
        newFileName: String,
        prefixNumber: Int?,
        isNumberedByApp: Boolean,
    )

    /** Ленивая дозапись EXIF (ТЗ п.8): дата съёмки известна — обновляем. */
    @Query("UPDATE media_files SET exifDateTaken = :exifDateTaken WHERE id = :id")
    suspend fun updateExifDateTaken(id: Long, exifDateTaken: Long?)

    /** Папки без служебных и скрытых (список папок, ТЗ п.6). */
    @Query(
        """
        SELECT * FROM folders
        WHERE isService = 0 AND isHidden = 0
        ORDER BY name COLLATE NOCASE ASC
        """
    )
    fun visibleFoldersByName(): List<FolderEntity>

    // ---------- Reactive-запросы для экрана списка папок (ТЗ п.7.1) ----------

    /** Все папки с обложкой; порядок добирается во ViewModel (сортировка переключается в UI). */
    @Query(
        """
        SELECT f.*, (
            SELECT m.path FROM media_files m
            WHERE m.folderPath = f.path
            ORDER BY CASE WHEN m.prefixNumber IS NULL THEN 1 ELSE 0 END ASC,
                     m.prefixNumber ASC,
                     m.dateAdded DESC
            LIMIT 1
        ) AS coverPath
        FROM folders f
        """
    )
    fun folderRowsFlow(): Flow<List<FolderRow>>

    /** Только видимые (неслужебные) папки — список по умолчанию (ТЗ п.6: служебные скрыты). */
    @Query(
        """
        SELECT f.*, (
            SELECT m.path FROM media_files m
            WHERE m.folderPath = f.path
            ORDER BY CASE WHEN m.prefixNumber IS NULL THEN 1 ELSE 0 END ASC,
                     m.prefixNumber ASC,
                     m.dateAdded DESC
            LIMIT 1
        ) AS coverPath
        FROM folders f
        WHERE f.isService = 0 AND f.isHidden = 0
        """
    )
    fun visibleFolderRowsFlow(): Flow<List<FolderRow>>

    /**
     * Все сортировки просмотра из ТЗ п.1 через один индекс (folderPath + поля сортировки):
     * myOrder — «Мой порядок» (нумерованные по префиксу, затем «хвост» по дате добавления),
     * dateAdded / exifDateTaken / name / sizeBytes / mediaType — DESC, как принято в галереях.
     */
    @Query(
        """
        SELECT * FROM media_files
        WHERE folderPath = :folderPath
        ORDER BY
            CASE WHEN prefixNumber IS NULL THEN 1 ELSE 0 END ASC,
            prefixNumber ASC,
            dateAdded DESC
        """
    )
    fun filesByMyOrderPaging(folderPath: String): PagingSource<Int, MediaFileEntity>

    @Query("SELECT * FROM media_files WHERE folderPath = :folderPath ORDER BY dateAdded DESC")
    fun filesByDateAddedPaging(folderPath: String): PagingSource<Int, MediaFileEntity>

    @Query("SELECT * FROM media_files WHERE folderPath = :folderPath ORDER BY exifDateTaken DESC")
    fun filesByExifDatePaging(folderPath: String): PagingSource<Int, MediaFileEntity>

    @Query("SELECT * FROM media_files WHERE folderPath = :folderPath ORDER BY fileName COLLATE NOCASE ASC")
    fun filesByNamePaging(folderPath: String): PagingSource<Int, MediaFileEntity>

    @Query("SELECT * FROM media_files WHERE folderPath = :folderPath ORDER BY sizeBytes DESC")
    fun filesBySizePaging(folderPath: String): PagingSource<Int, MediaFileEntity>

    @Query("SELECT * FROM media_files WHERE folderPath = :folderPath ORDER BY mediaType ASC, fileName COLLATE NOCASE ASC")
    fun filesByTypePaging(folderPath: String): PagingSource<Int, MediaFileEntity>
}

/** Лёгкая проекция для инкрементального сравнения (ТЗ п.9: повторное сканирование — дельтой). */
data class FileStamp(
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "fileName") val fileName: String,
    @ColumnInfo(name = "sizeBytes") val sizeBytes: Long,
    @ColumnInfo(name = "dateModified") val dateModified: Long,
)

/** Пара path/folderPath для агрегации папок без чтения всей строки. */
data class PathFolder(
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "folderPath") val folderPath: String,
)

/** Строка GROUP BY-агрегата папок. */
data class FolderStatRow(
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "fileCount") val fileCount: Int,
    @ColumnInfo(name = "totalSize") val totalSize: Long,
    @ColumnInfo(name = "hasNumbering") val hasNumbering: Boolean,
)

/**
 * Папка для экрана списка (ТЗ п.7.1): все поля FolderEntity + путь файла-обложки.
 * coverPath — первый файл «Моего порядка» (самый верхний в сетке папки);
 * NULL для пустой папки. Пустые папки в индекс не пишутся (строки folders
 * создаются только из агрегата media_files), но заготовка на будущее.
 */
data class FolderRow(
    @Embedded val folder: FolderEntity,
    @ColumnInfo(name = "coverPath") val coverPath: String?,
) {
    val path: String get() = folder.path
    val name: String get() = folder.name
    val fileCount: Int get() = folder.fileCount
    val totalSize: Long get() = folder.totalSize
    val isProtected: Boolean get() = folder.isProtected
    val isService: Boolean get() = folder.isService
    val isHidden: Boolean get() = folder.isHidden
}
