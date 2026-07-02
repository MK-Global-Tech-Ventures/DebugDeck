package io.debugdeck.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.debugdeck.ui.navigation.DebugDeckNavGraph
import io.debugdeck.ui.theme.DebugDeckTheme

/**
 * Hosts the DebugDeck dashboard UI. Launched via [io.debugdeck.DebugDeck.launch] or shake-to-open;
 * never started directly by consuming apps.
 */
internal class DebugDeckActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DebugDeckTheme {
                DebugDeckNavGraph(onClose = { finish() })
            }
        }
    }
}
