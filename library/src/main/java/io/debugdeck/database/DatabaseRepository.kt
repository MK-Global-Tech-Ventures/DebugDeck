package io.debugdeck.database

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import io.debugdeck.database.model.DatabaseFile
import io.debugdeck.database.model.DatabaseTable
import io.debugdeck.database.model.QueryResult
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reads any SQLite database the host app has ever written, straight off disk, read-only.
 * DebugDeck's own internal database is deliberately excluded so it never inspects itself.
 */
internal class DatabaseRepository(private val context: Context) {

    suspend fun listDatabases(): List<DatabaseFile> = withContext(Dispatchers.IO) {
        databasesDir()
            .listFiles { file -> file.isDatabaseFile() }
            .orEmpty()
            .map { file -> file.name }
            .sorted()
            .mapNotNull { name ->
                runCatching { openDatabase(name).use { db -> DatabaseFile(name, tableNames(db).size) } }
                    .getOrNull()
            }
    }

    suspend fun listTables(dbName: String): List<DatabaseTable> = withContext(Dispatchers.IO) {
        openDatabase(dbName).use { db ->
            tableNames(db).map { table ->
                val rowCount = db.rawQuery("SELECT COUNT(*) FROM \"$table\"", null).use { cursor ->
                    if (cursor.moveToFirst()) cursor.getInt(0) else 0
                }
                DatabaseTable(name = table, rowCount = rowCount)
            }
        }
    }

    /** SQL for browsing a table's contents, capped at [MAX_ROWS] rows. */
    fun browseTableQuery(tableName: String): String = "SELECT * FROM \"$tableName\" LIMIT $MAX_ROWS"

    /** Runs an arbitrary SQL statement, but only if it's a read-only SELECT - see [isReadOnlySelect]. */
    suspend fun runQuery(dbName: String, sql: String): QueryResult = withContext(Dispatchers.IO) {
        if (!sql.isReadOnlySelect()) {
            return@withContext QueryResult.Error("Only read-only SELECT queries are allowed.")
        }
        runCatching {
            openDatabase(dbName).use { db ->
                db.rawQuery(sql, null).use { cursor -> cursor.toQueryResult() }
            }
        }.getOrElse { error -> QueryResult.Error(error.message ?: "Query failed") }
    }

    private fun tableNames(db: SQLiteDatabase): List<String> =
        db.rawQuery(
            "SELECT name FROM sqlite_master WHERE type = 'table' " +
                "AND name NOT LIKE 'sqlite_%' AND name != 'android_metadata' ORDER BY name",
            null,
        ).use { cursor ->
            generateSequence { if (cursor.moveToNext()) cursor.getString(0) else null }.toList()
        }

    private fun Cursor.toQueryResult(): QueryResult.Success {
        val columns = columnNames.toList()
        val rows = mutableListOf<List<String?>>()
        var truncated = false
        while (moveToNext()) {
            if (rows.size >= MAX_ROWS) {
                truncated = true
                break
            }
            rows += (0 until columnCount).map { index -> cellToString(index) }
        }
        return QueryResult.Success(columns = columns, rows = rows, truncated = truncated)
    }

    private fun Cursor.cellToString(index: Int): String? = when (getType(index)) {
        Cursor.FIELD_TYPE_NULL -> null
        Cursor.FIELD_TYPE_BLOB -> "<blob ${getBlob(index).size} bytes>"
        else -> getString(index)
    }

    /** Rejects anything but a single SELECT statement - no writes, no PRAGMA, no attaching other files. */
    private fun String.isReadOnlySelect(): Boolean {
        val normalized = trim().trimEnd(';')
        return normalized.startsWith("select", ignoreCase = true) && !normalized.contains(';')
    }

    private fun openDatabase(dbName: String): SQLiteDatabase =
        SQLiteDatabase.openDatabase(File(databasesDir(), dbName).path, null, SQLiteDatabase.OPEN_READONLY)

    private fun File.isDatabaseFile(): Boolean =
        isFile && name != DEBUGDECK_DATABASE_NAME &&
            !name.endsWith("-journal") && !name.endsWith("-wal") && !name.endsWith("-shm")

    private fun databasesDir(): File = File(context.applicationInfo.dataDir, "databases")

    private companion object {
        const val MAX_ROWS = 200
        const val DEBUGDECK_DATABASE_NAME = "debugdeck.db"
    }
}
