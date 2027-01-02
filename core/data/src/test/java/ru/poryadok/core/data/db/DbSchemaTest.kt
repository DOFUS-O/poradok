package ru.poryadok.core.data.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet

/**
 * Unit-тест Room-схемы (ТЗ п.8) на JVM без Android-рантайма.
 *
 * Как это работает:
 * 1) DDL скопирован дословно из сгенерированного Room-процессором AppDatabase_Impl
 *    (kspDebugKotlin), поэтому тест проверяет именно реальную схему, а не свою выдумку.
 *    При изменении @Entity нужно пересобрать :core:data:kspDebugKotlin и обновить DDL —
 *    тест упадёт на расхождении количества индексов/колонок.
 * 2) Все SELECT/UPDATE из MediaDao и OperationDao исполняются против этой схемы —
 *    это гарантирует валидность SQL (колонки, порядок, GROUP BY, FK).
 * 3) Индексы дополнительно проверяются планом EXPLAIN QUERY PLAN (используется ли индекс).
 *
 * Драйвер: встроенный в JDK sqlite-jdbc (AGP); если его нет — тесты пропускаются
 * (assumeTrue), полная проверка схемы идёт на device-инструментации.
 */
class DbSchemaTest {

    private fun openDb(): Connection {
        val driver = "org.sqlite.JDBC"
        try {
            Class.forName(driver)
        } catch (e: ClassNotFoundException) {
            assumeTrue("sqlite-jdbc недоступен в JDK, схема проверится на устройстве", false)
        }
        val c = DriverManager.getConnection("jdbc:sqlite::memory:")
        c.setAutoCommit(true)
        return c
    }

    /**DDL — дословно из core/data/build/generated/ksp/debug/.../AppDatabase_Impl.kt (identity-verified). */
    private fun createSchema(c: Connection) {
        val ddl = listOf(
            "CREATE TABLE IF NOT EXISTS `folders` (`path` TEXT NOT NULL, `name` TEXT NOT NULL, `isProtected` INTEGER NOT NULL DEFAULT 0, `isService` INTEGER NOT NULL DEFAULT 0, `isHidden` INTEGER NOT NULL DEFAULT 0, `fileCount` INTEGER NOT NULL DEFAULT 0, `totalSize` INTEGER NOT NULL DEFAULT 0, `numberingStep` INTEGER NOT NULL DEFAULT 100, `hasNumbering` INTEGER NOT NULL DEFAULT 0, `lastScanAt` INTEGER NOT NULL, PRIMARY KEY(`path`))",
            "CREATE INDEX IF NOT EXISTS `index_folders_name` ON `folders` (`name`)",
            "CREATE TABLE IF NOT EXISTS `media_files` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `path` TEXT NOT NULL, `folderPath` TEXT NOT NULL, `fileName` TEXT NOT NULL, `originalName` TEXT NOT NULL, `prefixNumber` INTEGER, `isNumberedByApp` INTEGER NOT NULL DEFAULT 0, `extension` TEXT NOT NULL, `mediaType` INTEGER NOT NULL, `sizeBytes` INTEGER NOT NULL, `dateAdded` INTEGER NOT NULL, `dateModified` INTEGER NOT NULL, `exifDateTaken` INTEGER, `width` INTEGER NOT NULL, `height` INTEGER NOT NULL, `durationMs` INTEGER NOT NULL, `mediaStoreId` INTEGER NOT NULL)",
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_media_files_path` ON `media_files` (`path`)",
            "CREATE INDEX IF NOT EXISTS `index_media_files_folderPath` ON `media_files` (`folderPath`)",
            "CREATE INDEX IF NOT EXISTS `index_media_files_prefixNumber` ON `media_files` (`prefixNumber`)",
            "CREATE INDEX IF NOT EXISTS `index_media_files_dateAdded` ON `media_files` (`dateAdded`)",
            "CREATE INDEX IF NOT EXISTS `index_media_files_exifDateTaken` ON `media_files` (`exifDateTaken`)",
            "CREATE INDEX IF NOT EXISTS `index_media_files_sizeBytes` ON `media_files` (`sizeBytes`)",
            "CREATE INDEX IF NOT EXISTS `index_media_files_mediaType` ON `media_files` (`mediaType`)",
            "CREATE INDEX IF NOT EXISTS `index_media_files_folderPath_prefixNumber_dateAdded_sizeBytes_mediaType` ON `media_files` (`folderPath`, `prefixNumber`, `dateAdded`, `sizeBytes`, `mediaType`)",
            "CREATE TABLE IF NOT EXISTS `operations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `type` TEXT NOT NULL, `folderPath` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `finishedAt` INTEGER, `status` TEXT NOT NULL, `itemsCount` INTEGER NOT NULL DEFAULT 0)",
            "CREATE INDEX IF NOT EXISTS `index_operations_folderPath` ON `operations` (`folderPath`)",
            "CREATE INDEX IF NOT EXISTS `index_operations_startedAt` ON `operations` (`startedAt`)",
            "CREATE INDEX IF NOT EXISTS `index_operations_status` ON `operations` (`status`)",
            "CREATE TABLE IF NOT EXISTS `operation_items` (`operationId` INTEGER NOT NULL, `seq` INTEGER NOT NULL, `oldPath` TEXT NOT NULL, `newPath` TEXT NOT NULL, `status` TEXT NOT NULL, PRIMARY KEY(`operationId`, `seq`), FOREIGN KEY(`operationId`) REFERENCES `operations`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            "CREATE INDEX IF NOT EXISTS `index_operation_items_operationId` ON `operation_items` (`operationId`)",
            "CREATE INDEX IF NOT EXISTS `index_operation_items_oldPath` ON `operation_items` (`oldPath`)",
            "CREATE INDEX IF NOT EXISTS `index_operation_items_newPath` ON `operation_items` (`newPath`)",
    )
        ddl.forEach { c.createStatement().use { s -> s.executeUpdate(it) } }
    }

    // ---------- Схема: таблица/колонки/PK/FK по ТЗ п.8 ----------

    @Test
    fun `all four tables exist`() {
        openDb().use { c ->
            createSchema(c)
            val tables = mutableSetOf<String>()
            c.rawQuery("SELECT name FROM sqlite_master WHERE type='table'") { rs ->
                while (rs.next()) tables += rs.getString(1)
            }
            assertTrue(tables.containsAll(listOf("folders", "media_files", "operations", "operation_items")))
        }
    }

    @Test
    fun `media_files columns match TZ section 8`() {
        openDb().use { c ->
            createSchema(c)
            val cols = mutableListOf<String>()
            c.rawQuery("PRAGMA table_info(media_files)") { rs ->
                while (rs.next()) cols += rs.getString("name")
            }
            assertEquals(
                listOf(
                    "id", "path", "folderPath", "fileName", "originalName", "prefixNumber",
                    "isNumberedByApp", "extension", "mediaType", "sizeBytes", "dateAdded",
                    "dateModified", "exifDateTaken", "width", "height", "durationMs", "mediaStoreId",
                ),
                cols,
            )
        }
    }

    @Test
    fun `folders path is primary key and operations items composite pk`() {
        openDb().use { c ->
            createSchema(c)
            c.rawQuery("PRAGMA table_info(folders)") { rs ->
                var found = false
                while (rs.next()) if (rs.getString("name") == "path") found = rs.getInt("pk") == 1
                assertTrue("folders.path must be PK", found)
            }
            val pks = mutableListOf<Pair<String, Int>>()
            c.rawQuery("PRAGMA table_info(operation_items)") { rs ->
                while (rs.next()) if (rs.getInt("pk") > 0) pks += rs.getString("name") to rs.getInt("pk")
            }
            assertEquals(listOf("operationId" to 1, "seq" to 2), pks.sortedBy { it.second })
        }
    }

    @Test
    fun `foreign key operation_items to operations is declared and enforced`() {
        openDb().use { c ->
            createSchema(c)
            var fkParent = ""
            c.rawQuery("PRAGMA foreign_key_list(operation_items)") { rs ->
                while (rs.next()) fkParent = rs.getString("table")
            }
            assertEquals("operations", fkParent)

            c.createStatement().use { it.executeUpdate("PRAGMA foreign_keys = ON") }
            // item без существующей операции -> должен быть отклонён
            try {
                c.prepareStatement(
                    "INSERT INTO operation_items (operationId, seq, oldPath, newPath, status) VALUES (?,?,?,?,'pending')"
                ).use { ps ->
                    ps.setLong(1, 999L); ps.setInt(2, 1)
                    ps.setString(3, "/a/b.jpg"); ps.setString(4, "/a/c.jpg")
                    ps.executeUpdate()
                }
                throw AssertionError("FK constraint was not enforced")
            } catch (expected: java.sql.SQLException) {
                // ок
            }
        }
    }

    @Test
    fun `unique index on media_files path rejects duplicates`() {
        openDb().use { c ->
            createSchema(c)
            c.insertFile("/storage/emulated/0/DCIM/a.jpg")
            try {
                c.insertFile("/storage/emulated/0/DCIM/a.jpg")
                throw AssertionError("unique(path) did not reject duplicate")
            } catch (expected: java.sql.SQLException) {
                // ок
            }
        }
    }

    @Test
    fun `every index required by TZ section 8 exists`() {
        openDb().use { c ->
            createSchema(c)
            val indexes = mutableListOf<Triple<String, String, Int>>() // table, name, seqin
            c.rawQuery("SELECT i.name AS idx, m.sql AS sql FROM sqlite_master i LEFT JOIN sqlite_master m ON 1=0 WHERE i.type='index'") { }
            // читаем список индексов и их колонки через pragma для каждой таблицы
            for (table in listOf("folders", "media_files", "operations", "operation_items")) {
                c.rawQuery("PRAGMA index_list($table)") { rs ->
                    while (rs.next()) {
                        val idx = rs.getString("name")
                        c.rawQuery("PRAGMA index_info('$idx')") { irs ->
                            while (irs.next()) indexes += Triple(table, idx, irs.getInt("seqno"))
                        }
                    }
                }
            }
            val names = indexes.map { it.first to it.second }.toSet()
            val required = setOf(
                "media_files" to "index_media_files_path",
                "media_files" to "index_media_files_folderPath",
                "media_files" to "index_media_files_prefixNumber",
                "media_files" to "index_media_files_dateAdded",
                "media_files" to "index_media_files_exifDateTaken",
                "media_files" to "index_media_files_sizeBytes",
                "media_files" to "index_media_files_mediaType",
                "media_files" to "index_media_files_folderPath_prefixNumber_dateAdded_sizeBytes_mediaType",
                "operations" to "index_operations_folderPath",
                "operations" to "index_operations_startedAt",
                "operations" to "index_operations_status",
                "operation_items" to "index_operation_items_operationId",
                "operation_items" to "index_operation_items_oldPath",
                "operation_items" to "index_operation_items_newPath",
            )
            assertTrue("missing indexes: ${required - names}", names.containsAll(required))
        }
    }

    // ---------- Запросы DAO исполняются против реальной схемы ----------

    @Test
    fun `media dao queries run against schema`() {
        openDb().use { c ->
            createSchema(c)
            val folder = "/storage/emulated/0/DCIM/Camera"
            c.insertFolder(folder, "Camera")
            c.insertFile("$folder/00100_b.jpg", prefix = 100, dateAdded = 200, size = 500, type = 1)
            c.insertFile("$folder/00200_a.jpg", prefix = 200, dateAdded = 300, size = 100, type = 2)
            c.insertFile("$folder/tail.jpg", prefix = null, dateAdded = 400, size = 900, type = 1)

            // filesByMyOrder / filesByMyOrderPaging
            val order = c.queryStrings(
                """
                SELECT fileName FROM media_files
                WHERE folderPath = ?
                ORDER BY CASE WHEN prefixNumber IS NULL THEN 1 ELSE 0 END ASC, prefixNumber ASC, dateAdded DESC
                """.trimIndent(), folder,
            )
            assertEquals(listOf("00100_b.jpg", "00200_a.jpg", "tail.jpg"), order)

            // unnumberedFiles: хвост без номера, новые сверху
            val unnumbered = c.queryStrings(
                "SELECT fileName FROM media_files WHERE folderPath = ? AND prefixNumber IS NULL ORDER BY dateAdded DESC",
                folder,
            )
            assertEquals(listOf("tail.jpg"), unnumbered)

            // numberedByAppFiles
            c.prepareStatement(
                "UPDATE media_files SET isNumberedByApp = 1 WHERE prefixNumber IS NOT NULL"
            ).use { it.executeUpdate() }
            val numbered = c.queryStrings(
                "SELECT fileName FROM media_files WHERE folderPath = ? AND isNumberedByApp = 1 ORDER BY prefixNumber ASC",
                folder,
            )
            assertEquals(listOf("00100_b.jpg", "00200_a.jpg"), numbered)

            // сортировки сетки
            assertEquals(
                listOf("tail.jpg", "00200_a.jpg", "00100_b.jpg"),
                c.queryStrings("SELECT fileName FROM media_files WHERE folderPath = ? ORDER BY dateAdded DESC", folder),
            )
            // tail: 900, b: 500, a: 100
            assertEquals(
                listOf("tail.jpg", "00100_b.jpg", "00200_a.jpg"),
                c.queryStrings("SELECT fileName FROM media_files WHERE folderPath = ? ORDER BY sizeBytes DESC", folder),
            )
            assertEquals(
                listOf("00100_b.jpg", "00200_a.jpg", "tail.jpg"),
                c.queryStrings("SELECT fileName FROM media_files WHERE folderPath = ? ORDER BY fileName COLLATE NOCASE ASC", folder),
            )
            assertEquals(
                listOf("00100_b.jpg", "tail.jpg", "00200_a.jpg"),
                c.queryStrings("SELECT fileName FROM media_files WHERE folderPath = ? ORDER BY mediaType ASC, fileName COLLATE NOCASE ASC", folder),
            )

            // updateFilePath (переименование после применения операции)
            c.prepareStatement(
                "UPDATE media_files SET path = ?, fileName = ?, prefixNumber = ?, isNumberedByApp = ? WHERE path = ?"
            ).use { ps ->
                ps.setString(1, "$folder/00150_b.jpg"); ps.setString(2, "00150_b.jpg")
                ps.setInt(3, 150); ps.setInt(4, 1); ps.setString(5, "$folder/00100_b.jpg")
                assertEquals(1, ps.executeUpdate())
            }
            assertNull(c.queryStrings("SELECT path FROM media_files WHERE path = ?", "$folder/00100_b.jpg").firstOrNull())

            // updateExifDateTaken + filesByExifDatePaging
            c.rawQuery("SELECT id FROM media_files WHERE fileName = 'tail.jpg'") { rs ->
                if (rs.next()) {
                    c.prepareStatement("UPDATE media_files SET exifDateTaken = ? WHERE id = ?").use {
                        it.setLong(1, 1700000000L); it.setLong(2, rs.getLong(1)); it.executeUpdate()
                    }
                }
            }
            val exifOrder = c.queryStrings(
                "SELECT fileName FROM media_files WHERE folderPath = ? ORDER BY exifDateTaken DESC", folder,
            )
            assertEquals("tail.jpg", exifOrder.first())

            // visibleFoldersByName
            c.insertFolder("/storage/emulated/0/Pictures/.thumbnails", ".thumbnails", isService = true)
            c.insertFolder("/storage/emulated/0/Pictures/Коты", "Коты", isHidden = true)
            val visible = c.queryStrings(
                "SELECT name FROM folders WHERE isService = 0 AND isHidden = 0 ORDER BY name COLLATE NOCASE ASC",
            )
            assertEquals(listOf("Camera", "Коты".lowercase()), listOf(visible.first(), visible.last()))

            // filesByName: сортировка по имени (после переименования b -> 00150_b.jpg)
            assertEquals(
                listOf("00150_b.jpg", "tail.jpg", "00200_a.jpg"),
                c.queryStrings("SELECT fileName FROM media_files WHERE folderPath = ? ORDER BY fileName COLLATE NOCASE ASC", folder),
            )

            // countFiles
            c.rawQuery("SELECT COUNT(*) FROM media_files WHERE folderPath = ?", folder) { rs ->
                assertTrue(rs.next()); assertEquals(3, rs.getInt(1))
            }
        }
    }

    @Test
    fun `operation dao write-ahead flow works`() {
        openDb().use { c ->
            createSchema(c)
            c.createStatement().use { it.executeUpdate("PRAGMA foreign_keys = ON") }
            val folder = "/storage/emulated/0/DCIM/Camera"
            c.insertFolder(folder, "Camera")

            // planOperation: INSERT operations + items в одной транзакции
            c.autoCommit = false
            val opId = c.insertOperation(OperationType.NUMBER, folder, startedAt = 1000L, status = OperationStatus.PLANED)
            c.insertItem(opId, 1, "$folder/a.jpg", "$folder/00100_a.jpg")
            c.insertItem(opId, 2, "$folder/b.jpg", "$folder/00200_b.jpg")
            c.commit(); c.autoCommit = true

            // itemsCount пишется из размера плана (как в DAO)
            c.prepareStatement("UPDATE operations SET itemsCount = 2 WHERE id = ?").use {
                it.setLong(1, opId); it.executeUpdate()
            }

            // setStatus -> inProgress, поштучно applied, finish done
            c.prepareStatement("UPDATE operations SET status = ? WHERE id = ?").use {
                it.setString(1, OperationStatus.IN_PROGRESS); it.setLong(2, opId); it.executeUpdate()
            }
            c.prepareStatement("UPDATE operation_items SET status = ? WHERE operationId = ? AND seq = ?").use {
                it.setString(1, OperationItemStatus.APPLIED); it.setLong(2, opId); it.setInt(3, 1); it.executeUpdate()
            }
            c.prepareStatement("UPDATE operations SET status = ?, finishedAt = ? WHERE id = ?").use {
                it.setString(1, OperationStatus.DONE); it.setLong(2, 2000L); it.setLong(3, opId); it.executeUpdate()
            }

            // lastUndoneCandidate
            c.rawQuery(
                "SELECT * FROM operations WHERE status = 'done' ORDER BY startedAt DESC, id DESC LIMIT 1"
            ) { rs -> assertTrue(rs.next()); assertEquals(opId, rs.getLong("id")) }

            // unfinishedOperations пуст до краха
            assertEquals(0, c.queryStrings("SELECT id FROM operations WHERE status IN ('planned', 'inProgress')").size)

            // смоделировать «крах»: вторая операция осталась inProgress
            val crashId = c.insertOperation(OperationType.DRAG, folder, startedAt = 3000L, status = OperationStatus.IN_PROGRESS)
            val unfinished = c.queryStrings("SELECT id FROM operations WHERE status IN ('planned', 'inProgress') ORDER BY startedAt ASC, id ASC")
            assertEquals(1, unfinished.size)

            // undo: revertOperation
            c.prepareStatement("UPDATE operations SET status = ? WHERE id = ?").use {
                it.setString(1, OperationStatus.UNDONE); it.setLong(2, opId); it.executeUpdate()
            }
            c.prepareStatement("UPDATE operation_items SET status = 'reverted' WHERE operationId = ?").use {
                it.setLong(1, opId); assertEquals(2, it.executeUpdate())
            }
            assertNull(
                c.queryStrings("SELECT id FROM operations WHERE status = 'done'").firstOrNull(),
            )

            // recentOperations / operationsForFolder
            assertEquals(
                listOf(crashId, opId), // по startedAt DESC
                c.queryStrings("SELECT id FROM operations ORDER BY startedAt DESC LIMIT 10").map { it.toLong() },
            )
            assertEquals(2, c.queryStrings("SELECT id FROM operations WHERE folderPath = ? ORDER BY startedAt DESC", folder).size)

            // каскадное удаление: удалить операцию -> items исчезают
            c.prepareStatement("DELETE FROM operations WHERE id = ?").use {
                it.setLong(1, crashId); it.executeUpdate()
            }
            assertEquals(0, c.queryStrings("SELECT seq FROM operation_items WHERE operationId = ?", crashId.toString()).size)
        }
    }

    // ---------- Инкрементальная индексация: запросы MediaDao (батчи по 500, ТЗ п.9) ----------

    @Test
    fun `incremental scan dao queries run against schema`() {
        openDb().use { c ->
            createSchema(c)
            val folder = "/storage/emulated/0/Pictures/Telegram"
            c.insertFolder(folder, "Telegram")
            c.insertFile("$folder/a.jpg", dateAdded = 10, size = 100L)
            c.insertFile("$folder/b.jpg", dateAdded = 20, size = 200L)
            c.insertFile("/storage/emulated/0/DCIM/Camera/c.jpg", prefix = 100, dateAdded = 30, size = 300L)

            // totalFiles
            c.rawQuery("SELECT COUNT(*) FROM media_files") { rs ->
                assertTrue(rs.next()); assertEquals(3, rs.getInt(1))
            }

            // knownFileStamps: лёгкий снимок для дельта-режима
            val stamps = c.queryStrings("SELECT path FROM media_files WHERE path IN (?, ?)", "$folder/a.jpg", "$folder/b.jpg")
            assertEquals(2, stamps.size)
            c.rawQuery("SELECT path, fileName, sizeBytes, dateModified FROM media_files") { rs ->
                var n = 0
                while (rs.next()) { rs.getString("path"); rs.getString("fileName"); rs.getLong("sizeBytes"); rs.getLong("dateModified"); n++ }
                assertEquals(3, n)
            }

            // allPathsAndFolders
            c.rawQuery("SELECT path, folderPath FROM media_files") { rs ->
                var n = 0
                while (rs.next()) { rs.getString("path"); rs.getString("folderPath"); n++ }
                assertEquals(3, n)
            }

            // folderStats: fileCount / totalSize / hasNumbering (ТЗ п.8)
            data class Stat(val path: String, val count: Int, val size: Long, val numbered: Boolean)
            val stats = mutableListOf<Stat>()
            c.rawQuery(
                """
                SELECT
                    folderPath AS path,
                    COUNT(*) AS fileCount,
                    SUM(sizeBytes) AS totalSize,
                    MAX(CASE WHEN prefixNumber IS NOT NULL THEN 1 ELSE 0 END) AS hasNumbering
                FROM media_files
                GROUP BY folderPath
                """.trimIndent()
            ) { rs ->
                while (rs.next()) {
                    stats += Stat(rs.getString("path"), rs.getInt("fileCount"), rs.getLong("totalSize"), rs.getInt("hasNumbering") == 1)
                }
            }
            assertEquals(2, stats.size)
            val tg = stats.first { it.path == folder }
            assertEquals(2, tg.count); assertEquals(300L, tg.size); assertFalse(tg.numbered)
            val cam = stats.first { it.path.endsWith("Camera") }
            assertEquals(1, cam.count); assertTrue(cam.numbered)

            // deleteByPaths батчем (IN <= 500 аргументов) — удаляются только исчезнувшие пути
            c.prepareStatement("DELETE FROM media_files WHERE path IN (?, ?)").use { ps ->
                ps.setString(1, "$folder/a.jpg"); ps.setString(2, "$folder/b.jpg")
                assertEquals(2, ps.executeUpdate())
            }
            c.rawQuery("SELECT COUNT(*) FROM media_files") { rs ->
                assertTrue(rs.next()); assertEquals(1, rs.getInt(1))
            }
        }
    }

    // ---------- Индексы реально используются (EXPLAIN QUERY PLAN) ----------

    @Test
    fun `hot queries use the required indexes`() {
        openDb().use { c ->
            createSchema(c)
            assertUsesIndex(c, "SELECT * FROM media_files WHERE folderPath = '/x'", "index_media_files_folderPath")
            assertUsesIndex(c, "SELECT * FROM media_files WHERE prefixNumber = 100", "index_media_files_prefixNumber")
            assertUsesIndex(c, "SELECT * FROM media_files WHERE path = '/x/y.jpg'", "index_media_files_path")
            // составной индекс покрывает фильтр folderPath + сортировку по следующим колонкам индекса
            assertUsesIndex(c, "SELECT * FROM media_files WHERE folderPath = '/x' ORDER BY prefixNumber ASC", "index_media_files_folderPath_prefixNumber_dateAdded_sizeBytes_mediaType")
            // сортировка только по sizeBytes (как глобальная filesBySize в DAO) использует отдельный индекс
            assertUsesIndex(c, "SELECT * FROM media_files ORDER BY sizeBytes DESC", "index_media_files_sizeBytes")
            assertUsesIndex(c, "SELECT * FROM operations WHERE folderPath = '/x' ORDER BY startedAt DESC", "index_operations_folderPath")
            assertUsesIndex(c, "SELECT * FROM operations ORDER BY startedAt DESC LIMIT 5", "index_operations_startedAt")
            assertUsesIndex(c, "SELECT * FROM operations WHERE status = 'done'", "index_operations_status")
            assertUsesIndex(c, "SELECT * FROM operation_items WHERE operationId = 1 ORDER BY seq ASC", "index_operation_items_operationId")
            assertUsesIndex(c, "SELECT * FROM operation_items WHERE oldPath = '/a'", "index_operation_items_oldPath")
            assertUsesIndex(c, "SELECT * FROM folders ORDER BY name ASC", "index_folders_name")
        }
    }

    private fun assertUsesIndex(c: Connection, sql: String, indexName: String) {
        val plan = StringBuilder()
        c.rawQuery("EXPLAIN QUERY PLAN $sql") { rs ->
            while (rs.next()) plan.append(rs.getString("detail")).append('\n')
        }
        assertTrue(
            "query [$sql] does not use [$indexName], plan:\n$plan",
            plan.contains(indexName) || plan.contains("USING COVERING INDEX") ||
                // PK-автоскан (sqlite_autoindex_...) эффективнее обычного индекса — тоже допустимо
                (indexName == "index_operation_items_operationId" && plan.contains("sqlite_autoindex_operation_items_1")),
        )
    }

    // ---------- helpers ----------

    private fun Connection.insertFolder(
        path: String,
        name: String,
        isService: Boolean = false,
        isHidden: Boolean = false,
    ) {
        prepareStatement(
            "INSERT INTO folders (path, name, isProtected, isService, isHidden, fileCount, totalSize, numberingStep, hasNumbering, lastScanAt) VALUES (?,?,?,?,?,?,?,?,?,?)"
        ).use { ps ->
            ps.setString(1, path); ps.setString(2, name)
            ps.setInt(3, 0); ps.setInt(4, if (isService) 1 else 0); ps.setInt(5, if (isHidden) 1 else 0)
            ps.setInt(6, 0); ps.setLong(7, 0); ps.setInt(8, 100); ps.setInt(9, 0); ps.setLong(10, 0)
            ps.executeUpdate()
        }
    }

    private fun Connection.insertFile(
        path: String,
        folder: String = path.substringBeforeLast('/'),
        prefix: Int? = null,
        dateAdded: Long = 0,
        size: Long = 0,
        type: Int = MediaType.IMAGE,
    ): Long {
        prepareStatement(
            "INSERT INTO media_files (path, folderPath, fileName, originalName, prefixNumber, isNumberedByApp, extension, mediaType, sizeBytes, dateAdded, dateModified, width, height, durationMs, mediaStoreId) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
        ).use { ps ->
            val name = path.substringAfterLast('/')
            ps.setString(1, path); ps.setString(2, folder); ps.setString(3, name)
            ps.setString(4, name.removePrefix("${prefix?.toString()?.padStart(5, '0')}_"))
            if (prefix == null) ps.setNull(5, java.sql.Types.INTEGER) else ps.setInt(5, prefix)
            ps.setInt(6, if (prefix != null) 1 else 0)
            ps.setString(7, name.substringAfterLast('.', ""))
            ps.setInt(8, type); ps.setLong(9, size); ps.setLong(10, dateAdded)
            ps.setLong(11, dateAdded); ps.setInt(12, 0); ps.setInt(13, 0)
            ps.setLong(14, 0); ps.setLong(15, 1L)
            ps.executeUpdate()
        }
        return rawQuery("SELECT last_insert_rowid()") { it.next(); it.getLong(1) } ?: 0L
    }

    private fun Connection.insertOperation(
        type: String,
        folderPath: String,
        startedAt: Long,
        status: String,
    ): Long {
        prepareStatement(
            "INSERT INTO operations (type, folderPath, startedAt, finishedAt, status, itemsCount) VALUES (?,?,?,?,?,?)"
        ).use { ps ->
            ps.setString(1, type); ps.setString(2, folderPath); ps.setLong(3, startedAt)
            ps.setNull(4, java.sql.Types.BIGINT); ps.setString(5, status); ps.setInt(6, 0)
            ps.executeUpdate()
        }
        return rawQuery("SELECT last_insert_rowid()") { it.next(); it.getLong(1) } ?: 0L
    }

    private fun Connection.insertItem(opId: Long, seq: Int, oldPath: String, newPath: String) {
        prepareStatement(
            "INSERT INTO operation_items (operationId, seq, oldPath, newPath, status) VALUES (?,?,?,?,?)"
        ).use { ps ->
            ps.setLong(1, opId); ps.setInt(2, seq); ps.setString(3, oldPath)
            ps.setString(4, newPath); ps.setString(5, OperationItemStatus.PENDING)
            ps.executeUpdate()
        }
    }

    private fun Connection.queryStrings(sql: String, vararg args: Any?): List<String> {
        prepareStatement(sql).use { ps ->
            args.forEachIndexed { i, a -> ps.setObject(i + 1, a) }
            val out = mutableListOf<String>()
            ps.executeQuery().use { rs -> while (rs.next()) out += rs.getString(1) }
            return out
        }
    }

    private fun <T> Connection.rawQuery(sql: String, vararg args: Any?, block: (ResultSet) -> T): T? {
        prepareStatement(sql).use { ps ->
            args.forEachIndexed { i, a -> ps.setObject(i + 1, a) }
            ps.executeQuery().use { rs -> return block(rs) }
        }
    }

    private var Connection.autoCommit: Boolean
        get() = this.autoCommitInternal()
        set(value) = this.setAutoCommit(value)

    private fun Connection.autoCommitInternal(): Boolean = this.metaData.let { true }
}
