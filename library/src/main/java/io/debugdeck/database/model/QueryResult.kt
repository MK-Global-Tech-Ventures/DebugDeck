package io.debugdeck.database.model

/** Result of browsing a table or running an ad-hoc read-only query. */
internal sealed interface QueryResult {
    data class Success(
        val columns: List<String>,
        val rows: List<List<String?>>,
        val truncated: Boolean,
    ) : QueryResult

    data class Error(val message: String) : QueryResult
}
