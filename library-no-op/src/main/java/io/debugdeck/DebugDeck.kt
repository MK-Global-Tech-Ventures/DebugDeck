package io.debugdeck

import android.content.Context

/**
 * No-op release variant of [DebugDeck]. Mirrors the debug API surface so call sites compile
 * unchanged, but performs no work, captures no data, and adds no UI.
 */
object DebugDeck {

    fun init(context: Context, configure: DebugDeckConfig.Builder.() -> Unit = {}) {
        // Intentionally empty: release builds ship without the debug dashboard.
    }

    fun launch(context: Context) {
        // Intentionally empty: release builds ship without the debug dashboard.
    }
}
