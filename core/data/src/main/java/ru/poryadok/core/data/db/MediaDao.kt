package ru.poryadok.core.data.db

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface MediaDao {

    @Upsert
    suspend fun upsertFolders(folders: List<FolderEntity>)

    @Upsert
    suspend fun upsertFiles(files: List<MediaFileEntity>)

    @Query("DELETE FROM media_files WHERE path NOT IN (:keptPaths)")
    suspend fun deleteMissingExcept(keptPaths: List<String>)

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
}
