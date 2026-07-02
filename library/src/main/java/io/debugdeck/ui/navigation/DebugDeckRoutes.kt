package io.debugdeck.ui.navigation

internal object DebugDeckRoutes {
    const val DASHBOARD = "dashboard"
    const val NETWORK_LIST = "network/list"
    const val NETWORK_DETAIL_ARG = "transactionId"
    const val NETWORK_DETAIL = "network/detail/{$NETWORK_DETAIL_ARG}"

    fun networkDetail(transactionId: Long): String = "network/detail/$transactionId"
}
