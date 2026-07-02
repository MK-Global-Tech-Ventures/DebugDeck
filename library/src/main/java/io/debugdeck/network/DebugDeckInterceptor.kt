package io.debugdeck.network

import android.content.Context
import io.debugdeck.DebugDeck
import io.debugdeck.DebugDeckConfig
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.network.model.TransactionStatus
import io.debugdeck.network.repository.NetworkTransactionRepository
import java.io.EOFException
import java.nio.charset.Charset
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.min
import kotlinx.coroutines.runBlocking
import okhttp3.Headers
import okhttp3.Interceptor
import okhttp3.MediaType
import okhttp3.Response
import okio.Buffer
import okio.IOException

/**
 * An [Interceptor] that records every request/response pair handled by an [okhttp3.OkHttpClient]
 * into DebugDeck's local store, for inspection in the Network Inspector UI.
 *
 * ```
 * val client = OkHttpClient.Builder()
 *     .addInterceptor(authInterceptor)
 *     .addInterceptor(DebugDeckInterceptor(context))
 *     .build()
 * ```
 *
 * Order matters: application interceptors only see the request as it exists when they run, so
 * add this *after* any interceptor that adds headers (e.g. auth) or they won't show up here.
 * For an order-independent setup, register it with [okhttp3.OkHttpClient.Builder.addNetworkInterceptor]
 * instead, which always runs last regardless of `addInterceptor` order.
 */
class DebugDeckInterceptor(context: Context) : Interceptor {

    private val appContext = context.applicationContext
    private val repository: NetworkTransactionRepository by lazy { DebugDeck.repositoryFor(appContext) }
    private val config: DebugDeckConfig get() = DebugDeck.currentConfig()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        if (!config.enableNetwork) {
            return chain.proceed(request)
        }

        val requestDate = System.currentTimeMillis()
        val requestBody = request.body
        val requestBodyString = requestBody?.let { readRequestBody(it) }

        val url = request.url
        var transactionId = -1L
        runCatching {
            val pending = NetworkTransaction(
                method = request.method,
                url = url.toString(),
                host = url.host,
                path = url.encodedPath,
                scheme = url.scheme,
                requestDate = requestDate,
                responseDate = null,
                durationMs = null,
                requestContentLength = requestBody?.contentLength()?.takeIf { it >= 0 },
                responseContentLength = null,
                requestHeaders = request.headers.toHeaderMap(),
                responseHeaders = emptyMap(),
                requestBody = requestBodyString,
                responseBody = null,
                responseCode = null,
                error = null,
                status = TransactionStatus.Requested,
            )
            transactionId = runBlocking { repository.insert(pending) }
        }

        val response: Response
        try {
            response = chain.proceed(request)
        } catch (error: IOException) {
            persistFailure(transactionId, request, requestDate, requestBodyString, error)
            throw error
        }

        val responseDate = System.currentTimeMillis()
        val responseBodyString = readResponseBody(response)

        val completed = NetworkTransaction(
            id = transactionId,
            method = request.method,
            url = url.toString(),
            host = url.host,
            path = url.encodedPath,
            scheme = url.scheme,
            requestDate = requestDate,
            responseDate = responseDate,
            durationMs = responseDate - requestDate,
            requestContentLength = requestBody?.contentLength()?.takeIf { it >= 0 },
            responseContentLength = response.body?.contentLength()?.takeIf { it >= 0 },
            requestHeaders = request.headers.toHeaderMap(),
            responseHeaders = response.headers.toHeaderMap(),
            requestBody = requestBodyString,
            responseBody = responseBodyString,
            responseCode = response.code,
            error = null,
            status = TransactionStatus.Complete,
        )

        runCatching {
            runBlocking {
                if (transactionId >= 0) repository.update(completed) else repository.insert(completed)
                repository.trimToMostRecent(config.maxTransactions)
            }
            DebugDeck.onTransactionCaptured(completed, transactionsCaptured.incrementAndGet())
        }

        return response
    }

    private fun persistFailure(
        transactionId: Long,
        request: okhttp3.Request,
        requestDate: Long,
        requestBodyString: String?,
        error: IOException,
    ) {
        if (transactionId < 0) return
        val responseDate = System.currentTimeMillis()
        val failed = TransactionStatus.Failed(error.message ?: error::class.java.simpleName)
        val url = request.url
        runCatching {
            runBlocking {
                repository.update(
                    NetworkTransaction(
                        id = transactionId,
                        method = request.method,
                        url = url.toString(),
                        host = url.host,
                        path = url.encodedPath,
                        scheme = url.scheme,
                        requestDate = requestDate,
                        responseDate = responseDate,
                        durationMs = responseDate - requestDate,
                        requestContentLength = request.body?.contentLength()?.takeIf { it >= 0 },
                        responseContentLength = null,
                        requestHeaders = request.headers.toHeaderMap(),
                        responseHeaders = emptyMap(),
                        requestBody = requestBodyString,
                        responseBody = null,
                        responseCode = null,
                        error = failed.error,
                        status = failed,
                    ),
                )
            }
        }
    }

    private fun readRequestBody(body: okhttp3.RequestBody): String? = runCatching {
        val buffer = Buffer()
        body.writeTo(buffer)
        val charset = body.contentType().charsetOrUtf8()
        if (!buffer.isProbablyPlaintext()) return "<binary ${buffer.size} bytes>"
        buffer.readString(min(buffer.size, config.maxContentLength), charset).truncatedNotice(buffer.size)
    }.getOrNull()

    private fun readResponseBody(response: Response): String? = runCatching {
        val body = response.body ?: return null
        val source = body.source()
        source.request(config.maxContentLength)
        val buffer = source.buffer.clone()
        val charset = body.contentType().charsetOrUtf8()
        if (!buffer.isProbablyPlaintext()) return "<binary ${buffer.size} bytes>"
        buffer.readString(min(buffer.size, config.maxContentLength), charset).truncatedNotice(buffer.size)
    }.getOrNull()

    private fun String.truncatedNotice(actualSize: Long): String =
        if (actualSize > config.maxContentLength) "$this\n\n…truncated (${actualSize} bytes total)" else this

    private fun MediaType?.charsetOrUtf8(): Charset = this?.charset(Charsets.UTF_8) ?: Charsets.UTF_8

    private fun Buffer.isProbablyPlaintext(): Boolean = try {
        val prefix = Buffer()
        val byteCount = min(size, PLAINTEXT_PROBE_BYTES)
        copyTo(prefix, 0, byteCount)
        var plaintext = true
        while (!prefix.exhausted()) {
            val codePoint = prefix.readUtf8CodePoint()
            if (Character.isISOControl(codePoint) && !Character.isWhitespace(codePoint)) {
                plaintext = false
                break
            }
        }
        plaintext
    } catch (_: EOFException) {
        false
    }

    /**
     * Stores headers as-is. [DebugDeckConfig.redactHeaders] is enforced at display time (the
     * Network Inspector UI masks these by default with a tap-to-reveal toggle) rather than at
     * capture time, so the real value is never destroyed before you get a chance to inspect it.
     */
    private fun Headers.toHeaderMap(): Map<String, String> =
        names().associateWith { name -> get(name).orEmpty() }

    private companion object {
        const val PLAINTEXT_PROBE_BYTES = 64L
        const val REDACTED_VALUE = "██ redacted ██"
        val transactionsCaptured = AtomicInteger(0)
    }
}
