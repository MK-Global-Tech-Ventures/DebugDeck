package io.debugdeck.sample

import android.app.Application
import io.debugdeck.DebugDeck

class SampleApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        DebugDeck.init(this) {
            enableNetwork = true
            shakeToOpen = true
            maxTransactions = 200
            redactHeaders = listOf("Authorization", "Cookie")
            notificationEnabled = true
        }
    }
}
