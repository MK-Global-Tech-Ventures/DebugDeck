package io.debugdeck.database.model

/** One SQLite database file discovered under the app's databases directory. */
internal data class DatabaseFile(
    val name: String,
    val tableCount: Int,
)
