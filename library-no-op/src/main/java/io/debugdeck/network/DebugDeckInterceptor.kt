package io.debugdeck.network

import android.content.Context
import okhttp3.Interceptor
import okhttp3.Response

/**
 * No-op release variant of [DebugDeckInterceptor]. Passes every request straight through
 * without recording anything, so it is safe (and cheap) to leave wired up in release builds.
 */
class DebugDeckInterceptor(context: Context) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response = chain.proceed(chain.request())
}
