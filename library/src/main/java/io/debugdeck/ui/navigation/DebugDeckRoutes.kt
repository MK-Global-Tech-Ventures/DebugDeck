package io.debugdeck.ui.navigation

import android.net.Uri

internal object DebugDeckRoutes {
    const val DASHBOARD = "dashboard"
    const val NETWORK_LIST = "network/list"
    const val NETWORK_DETAIL_ARG = "transactionId"
    const val NETWORK_DETAIL = "network/detail/{$NETWORK_DETAIL_ARG}"

    const val PREFERENCES_LIST = "preferences/list"
    const val PREFERENCES_DETAIL_ARG = "preferencesFileName"
    const val PREFERENCES_DETAIL = "preferences/detail/{$PREFERENCES_DETAIL_ARG}"

    const val DATABASE_LIST = "database/list"
    const val DATABASE_TABLES_ARG = "databaseName"
    const val DATABASE_TABLES = "database/{$DATABASE_TABLES_ARG}/tables"
    const val DATABASE_QUERY_DB_ARG = "queryDatabaseName"
    const val DATABASE_QUERY_TITLE_ARG = "queryTitle"
    const val DATABASE_QUERY_SQL_ARG = "querySql"
    const val DATABASE_QUERY_RESULT =
        "database/{$DATABASE_QUERY_DB_ARG}/query/{$DATABASE_QUERY_TITLE_ARG}/{$DATABASE_QUERY_SQL_ARG}"

    const val FILES_LIST_ARG = "filesPath"
    const val FILES_LIST = "files/list?path={$FILES_LIST_ARG}"
    const val FILE_DETAIL_ARG = "fileDetailPath"
    const val FILE_DETAIL = "files/detail?path={$FILE_DETAIL_ARG}"

    fun networkDetail(transactionId: Long): String = "network/detail/$transactionId"

    fun preferencesDetail(fileName: String): String =
        "preferences/detail/${Uri.encode(fileName)}"

    fun databaseTables(databaseName: String): String =
        "database/${Uri.encode(databaseName)}/tables"

    fun databaseQueryResult(databaseName: String, title: String, sql: String): String =
        "database/${Uri.encode(databaseName)}/query/${Uri.encode(title)}/${Uri.encode(sql)}"

    fun filesList(path: String): String = "files/list?path=${Uri.encode(path)}"

    fun fileDetail(path: String): String = "files/detail?path=${Uri.encode(path)}"
}
