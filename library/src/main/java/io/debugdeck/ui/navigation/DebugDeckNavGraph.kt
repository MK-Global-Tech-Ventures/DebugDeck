package io.debugdeck.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.debugdeck.ui.dashboard.DashboardScreen
import io.debugdeck.ui.network.NetworkListScreen
import io.debugdeck.ui.network.detail.NetworkDetailScreen

@Composable
internal fun DebugDeckNavGraph(
    onClose: () -> Unit,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = DebugDeckRoutes.DASHBOARD) {
        composable(DebugDeckRoutes.DASHBOARD) {
            DashboardScreen(
                onOpenNetworkInspector = { navController.navigate(DebugDeckRoutes.NETWORK_LIST) },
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
    }
}
