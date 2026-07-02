package io.debugdeck.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.debugdeck.ui.dashboard.DashboardScreen
import io.debugdeck.ui.database.DatabaseListScreen
import io.debugdeck.ui.database.query.QueryResultScreen
import io.debugdeck.ui.database.tables.DatabaseTablesScreen
import io.debugdeck.ui.files.FilesListScreen
import io.debugdeck.ui.files.detail.FileDetailScreen
import io.debugdeck.ui.network.NetworkListScreen
import io.debugdeck.ui.network.detail.NetworkDetailScreen
import io.debugdeck.ui.preferences.PreferencesListScreen
import io.debugdeck.ui.preferences.detail.PreferencesDetailScreen

@Composable
internal fun DebugDeckNavGraph(
    onClose: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = DebugDeckRoutes.DASHBOARD) {
        composable(DebugDeckRoutes.DASHBOARD) {
            DashboardScreen(
                onOpenNetworkInspector = { navController.navigate(DebugDeckRoutes.NETWORK_LIST) },
                onOpenPreferencesInspector = { navController.navigate(DebugDeckRoutes.PREFERENCES_LIST) },
                onOpenDatabaseInspector = { navController.navigate(DebugDeckRoutes.DATABASE_LIST) },
                onOpenFilesInspector = { navController.navigate(DebugDeckRoutes.filesList("")) },
                onClose = onClose,
            )
        }
        composable(DebugDeckRoutes.NETWORK_LIST) {
            NetworkListScreen(
                onTransactionClick = { id -> navController.navigate(DebugDeckRoutes.networkDetail(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = DebugDeckRoutes.NETWORK_DETAIL,
            arguments = listOf(navArgument(DebugDeckRoutes.NETWORK_DETAIL_ARG) { type = NavType.LongType }),
        ) {
            NetworkDetailScreen(onBack = { navController.popBackStack() })
        }
        composable(DebugDeckRoutes.PREFERENCES_LIST) {
            PreferencesListScreen(
                onFileClick = { fileName -> navController.navigate(DebugDeckRoutes.preferencesDetail(fileName)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = DebugDeckRoutes.PREFERENCES_DETAIL,
            arguments = listOf(navArgument(DebugDeckRoutes.PREFERENCES_DETAIL_ARG) { type = NavType.StringType }),
        ) {
            PreferencesDetailScreen(onBack = { navController.popBackStack() })
        }
        composable(DebugDeckRoutes.DATABASE_LIST) {
            DatabaseListScreen(
                onDatabaseClick = { name -> navController.navigate(DebugDeckRoutes.databaseTables(name)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = DebugDeckRoutes.DATABASE_TABLES,
            arguments = listOf(navArgument(DebugDeckRoutes.DATABASE_TABLES_ARG) { type = NavType.StringType }),
        ) {
            DatabaseTablesScreen(
                onOpenQueryResult = { dbName, title, sql ->
                    navController.navigate(DebugDeckRoutes.databaseQueryResult(dbName, title, sql))
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = DebugDeckRoutes.DATABASE_QUERY_RESULT,
            arguments = listOf(
                navArgument(DebugDeckRoutes.DATABASE_QUERY_DB_ARG) { type = NavType.StringType },
                navArgument(DebugDeckRoutes.DATABASE_QUERY_TITLE_ARG) { type = NavType.StringType },
                navArgument(DebugDeckRoutes.DATABASE_QUERY_SQL_ARG) { type = NavType.StringType },
            ),
        ) {
            QueryResultScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = DebugDeckRoutes.FILES_LIST,
            arguments = listOf(navArgument(DebugDeckRoutes.FILES_LIST_ARG) { type = NavType.StringType; defaultValue = "" }),
        ) {
            FilesListScreen(
                onEntryClick = { entry ->
                    if (entry.isDirectory) {
                        navController.navigate(DebugDeckRoutes.filesList(entry.path))
                    } else {
                        navController.navigate(DebugDeckRoutes.fileDetail(entry.path))
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }
        composable(
            route = DebugDeckRoutes.FILE_DETAIL,
            arguments = listOf(navArgument(DebugDeckRoutes.FILE_DETAIL_ARG) { type = NavType.StringType; defaultValue = "" }),
        ) {
            FileDetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
