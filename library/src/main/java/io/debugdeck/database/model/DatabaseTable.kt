package io.debugdeck.database.model

/** One table found in a SQLite database, via sqlite_master. */
internal data class DatabaseTable(
    val name: String,
    val rowCount: Int,
)
