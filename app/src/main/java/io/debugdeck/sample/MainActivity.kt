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
                        onOpenDashboard = { DebugDeck.launch(this) },
                    )
                }
            }
        }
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
            Button(onClick = onOpenDashboard) { Text("Open DebugDeck dashboard") }

            Text(
                "Tip: shake the device/emulator to open the dashboard too.",
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
