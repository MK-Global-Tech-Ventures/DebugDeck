package io.debugdeck

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.network.repository.NetworkTransactionRepository
import io.debugdeck.notification.DebugDeckNotificationManager
import io.debugdeck.ui.DebugDeckActivity
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

/**
 * Entry point for the DebugDeck debug dashboard. Call [init] once, typically from
 * [android.app.Application.onCreate], then [launch] to open the dashboard UI on demand
 * (or rely on shake-to-open if enabled).
 */
object DebugDeck {

    private val isInitialized = AtomicBoolean(false)

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var config: DebugDeckConfig = DebugDeckConfig()

    private var repository: NetworkTransactionRepository? = null
    private var notificationManager: DebugDeckNotificationManager? = null
    private var shakeDetector: ShakeDetector? = null

    /**
     * Initializes DebugDeck. Safe to call multiple times; only the first call takes effect.
     *
     * ```
     * DebugDeck.init(context) {
     *     enableNetwork = true
     *     shakeToOpen = true
     *     maxTransactions = 200
     *     redactHeaders = listOf("Authorization", "Cookie")
     *     notificationEnabled = true
     * }
     * ```
     */
    fun init(context: Context, configure: DebugDeckConfig.Builder.() -> Unit = {}) {
        if (isInitialized.getAndSet(true)) return

        val applicationContext = context.applicationContext
        appContext = applicationContext
        config = DebugDeckConfig.Builder().apply(configure).build()
        repository = NetworkTransactionRepository(applicationContext)

        if (config.notificationEnabled) {
            notificationManager = DebugDeckNotificationManager(applicationContext).also { it.createChannel() }
        }

        if (config.shakeToOpen) {
            shakeDetector = ShakeDetector(applicationContext) { launch(applicationContext) }.also { it.start() }
        }
    }

    /** Opens the DebugDeck dashboard. No-op if [init] was never called. */
    fun launch(context: Context) {
        if (!isInitialized.get()) return
        val intent = Intent(context, DebugDeckActivity::class.java)
        if (context !is Activity) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    internal fun currentConfig(): DebugDeckConfig = config

    internal fun repositoryFor(context: Context): NetworkTransactionRepository =
        repository ?: NetworkTransactionRepository(context.applicationContext).also { repository = it }

    internal fun onTransactionCaptured(transaction: NetworkTransaction, totalCount: Int) {
        notificationManager?.onTransactionCaptured(transaction, totalCount)
    }

    private class ShakeDetector(
        context: Context,
        private val onShake: () -> Unit,
    ) : SensorEventListener {
        private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        private var lastShakeTimestamp = 0L

        fun start() {
            accelerometer?.let {
                sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
        }

        override fun onSensorChanged(event: SensorEvent) {
            val gX = event.values[0] / SensorManager.GRAVITY_EARTH
            val gY = event.values[1] / SensorManager.GRAVITY_EARTH
            val gZ = event.values[2] / SensorManager.GRAVITY_EARTH
            val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

            if (gForce > SHAKE_THRESHOLD_GRAVITY) {
                val now = System.currentTimeMillis()
                if (now - lastShakeTimestamp > SHAKE_DEBOUNCE_MS) {
                    lastShakeTimestamp = now
                    onShake()
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

        private companion object {
            const val SHAKE_THRESHOLD_GRAVITY = 2.7f
            const val SHAKE_DEBOUNCE_MS = 1_000L
        }
    }
}
