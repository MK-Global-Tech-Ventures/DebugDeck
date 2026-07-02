package io.debugdeck.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import io.debugdeck.DebugDeck
import io.debugdeck.network.DebugDeckInterceptor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class MainActivity : ComponentActivity() {

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(DebugDeckInterceptor(this))
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val scope = rememberCoroutineScope()
                    var lastResult by remember { mutableStateOf("No requests sent yet") }

                    SampleScreen(
                        lastResult = lastResult,
                        onSendGet = {
                            sendRequest(scope, Request.Builder().url("https://httpbin.org/get").build()) {
                                lastResult = it
                            }
                        },
                        onSendPost = {
                            val body = """{"hello":"DebugDeck"}""".toRequestBody("application/json".toMediaType())
                            sendRequest(scope, Request.Builder().url("https://httpbin.org/post").post(body).build()) {
                                lastResult = it
                            }
                        },
                        onSendFailing = {
                            sendRequest(scope, Request.Builder().url("https://httpbin.org/status/500").build()) {
                                lastResult = it
                            }
                        },
                        onSendAuthenticated = {
                            val request = Request.Builder()
                                .url("https://httpbin.org/headers")
                                .header("Authorization", "Bearer sample-debugdeck-token-12345")
                                .build()
                            sendRequest(scope, request) { lastResult = it }
                        },
                        onWriteSamplePreferences = {
                            writeSamplePreferences()
                            lastResult = "Wrote sample preferences"
                        },
                        onWriteEncryptedPreferences = {
                            writeEncryptedPreferences()
                            lastResult = "Wrote encrypted preferences"
                        },
                        onWriteSampleDatabase = {
                            writeSampleDatabase()
                            lastResult = "Wrote sample database"
                        },
                        onOpenDashboard = { DebugDeck.launch(this) },
                    )
                }
            }
        }
    }

    private fun writeSamplePreferences() {
        getSharedPreferences("app_preferences", MODE_PRIVATE).edit()
            .putString("user_id", "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
            .putBoolean("dark_mode_enabled", true)
            .putInt("onboarding_step", 3)
            .putLong("last_sync_timestamp", System.currentTimeMillis())
            .putFloat("cached_font_scale", 1.15f)
            .putStringSet("enabled_experiment_flags", setOf("new_checkout", "dark_launch_v2"))
            .apply()

        getSharedPreferences("user_session", MODE_PRIVATE).edit()
            .putString("auth_token", "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3ODkwIn0.dozjgNryP4J3jVmNHl0w5N_XgL0n3I9PlFUP0THsR8U")
            .putBoolean("is_logged_in", true)
            .apply()
    }

    @Suppress("DEPRECATION")
    private fun writeEncryptedPreferences() {
        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        val encryptedPrefs = EncryptedSharedPreferences.create(
            this,
            "secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )

        encryptedPrefs.edit()
            .putString("api_secret", "sk_live_51J2x9example")
            .putBoolean("biometrics_enrolled", true)
            .apply()
    }

    private fun writeSampleDatabase() {
        val db = openOrCreateDatabase("sample_app.db", MODE_PRIVATE, null)
        db.execSQL("CREATE TABLE IF NOT EXISTS notes (id INTEGER PRIMARY KEY, title TEXT, body TEXT, pinned INTEGER)")
        db.execSQL("DELETE FROM notes")
        db.execSQL("INSERT INTO notes (title, body, pinned) VALUES ('Welcome', 'This is a sample note stored in SQLite.', 1)")
        db.execSQL("INSERT INTO notes (title, body, pinned) VALUES ('Shopping list', 'Milk, eggs, bread, coffee', 0)")
        db.execSQL("INSERT INTO notes (title, body, pinned) VALUES ('Ideas', 'Try the DebugDeck Database Inspector', 0)")

        db.execSQL("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY, email TEXT, is_verified INTEGER)")
        db.execSQL("DELETE FROM users")
        db.execSQL("INSERT INTO users (email, is_verified) VALUES ('ada@example.com', 1)")
        db.execSQL("INSERT INTO users (email, is_verified) VALUES ('grace@example.com', 0)")
        db.close()
    }

    private fun sendRequest(scope: CoroutineScope, request: Request, onResult: (String) -> Unit) {
        scope.launch {
            val outcome = runCatching {
                withContext(Dispatchers.IO) { httpClient.newCall(request).execute().use { it.code } }
            }
            onResult(outcome.fold({ code -> "HTTP $code — ${request.url}" }, { error -> "Failed: ${error.message}" }))
        }
    }
}

@Composable
private fun SampleScreen(
    lastResult: String,
    onSendGet: () -> Unit,
    onSendPost: () -> Unit,
    onSendFailing: () -> Unit,
    onSendAuthenticated: () -> Unit,
    onWriteSamplePreferences: () -> Unit,
    onWriteEncryptedPreferences: () -> Unit,
    onWriteSampleDatabase: () -> Unit,
    onOpenDashboard: () -> Unit,
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("DebugDeck Sample", style = MaterialTheme.typography.headlineSmall)
            Text(lastResult, style = MaterialTheme.typography.bodyMedium)

            Button(onClick = onSendGet) { Text("Send GET request") }
            Button(onClick = onSendPost) { Text("Send POST request") }
            Button(onClick = onSendFailing) { Text("Send failing (500) request") }
            Button(onClick = onSendAuthenticated) { Text("Send authenticated request") }
            Button(onClick = onWriteSamplePreferences) { Text("Write sample preferences") }
            Button(onClick = onWriteEncryptedPreferences) { Text("Write encrypted preferences") }
            Button(onClick = onWriteSampleDatabase) { Text("Write sample database") }
            Button(onClick = onOpenDashboard) { Text("Open DebugDeck dashboard") }

            Text(
                "Tip: shake the device/emulator to open the dashboard too.",
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
