package io.debugdeck

/**
 * No-op mirror of the real [DebugDeckConfig]. Kept API-compatible so consumers can write the
 * same `DebugDeck.init(context) { ... }` call site in both debug and release builds.
 */
data class DebugDeckConfig(
    val enableNetwork: Boolean = true,
    val shakeToOpen: Boolean = true,
    val maxTransactions: Int = 200,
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
    }
}
