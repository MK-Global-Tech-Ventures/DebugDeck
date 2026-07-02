package io.debugdeck.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.ui.DebugDeckActivity

internal class DebugDeckNotificationManager(private val context: Context) {

    private val systemNotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW).apply {
            description = "Live network traffic captured by DebugDeck"
            setShowBadge(false)
        }
        systemNotificationManager.createNotificationChannel(channel)
    }

    fun onTransactionCaptured(transaction: NetworkTransaction, totalCount: Int) {
        if (!hasNotificationPermission()) return

        val contentIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE,
            Intent(context, DebugDeckActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("DebugDeck • $totalCount requests")
            .setContentText("${transaction.method} ${transaction.path}")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(false)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.POST_NOTIFICATIONS,
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    private companion object {
        const val CHANNEL_ID = "debugdeck_network"
        const val CHANNEL_NAME = "DebugDeck Network Inspector"
        const val NOTIFICATION_ID = 9420
        const val REQUEST_CODE = 9421
    }
}
