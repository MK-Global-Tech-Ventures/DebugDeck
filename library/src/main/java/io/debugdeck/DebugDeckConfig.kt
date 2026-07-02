package io.debugdeck

/**
 * Immutable runtime configuration for [DebugDeck]. Build one via [DebugDeckConfig.Builder]
 * through the [DebugDeck.init] DSL rather than constructing it directly.
 */
data class DebugDeckConfig(
    val enableNetwork: Boolean = true,
    val shakeToOpen: Boolean = true,
    val maxTransactions: Int = 200,
    /**
     * Header names (case-insensitive) masked by default in the Network Inspector UI. The real
     * value is still captured and stored — these are masked at display time only, with a
     * tap-to-reveal toggle next to each masked header.
     */
    val redactHeaders: List<String> = listOf("Authorization"),
    val notificationEnabled: Boolean = true,
    val maxContentLength: Long = 250_000L,
) {

    class Builder internal constructor() {
        var enableNetwork: Boolean = true
        var shakeToOpen: Boolean = true
        var maxTransactions: Int = 200
        var redactHeaders: List<String> = listOf("Authorization")
        var notificationEnabled: Boolean = true
        var maxContentLength: Long = 250_000L

        internal fun build(): DebugDeckConfig = DebugDeckConfig(
            enableNetwork = enableNetwork,
            shakeToOpen = shakeToOpen,
            maxTransactions = maxTransactions,
            redactHeaders = redactHeaders,
            notificationEnabled = notificationEnabled,
            maxContentLength = maxContentLength,
        )
    }
}
