package io.debugdeck.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DebugDeckDarkColorScheme = darkColorScheme(
    primary = DebugDeckAccent,
    onPrimary = DebugDeckDarkBackground,
    secondary = DebugDeckAccentDark,
    background = DebugDeckDarkBackground,
    surface = DebugDeckDarkSurface,
    surfaceVariant = DebugDeckDarkSurfaceVariant,
    error = DebugDeckError,
)

private val DebugDeckLightColorScheme = lightColorScheme(
    primary = DebugDeckAccentDark,
    onPrimary = DebugDeckLightBackground,
    secondary = DebugDeckAccent,
    background = DebugDeckLightBackground,
    surface = DebugDeckLightSurface,
    surfaceVariant = DebugDeckLightSurfaceVariant,
    error = DebugDeckError,
)

/**
 * DebugDeck always renders in its own light theme by default, independent of the host app's
 * (or system's) dark mode, so the dashboard looks consistent everywhere it's launched from.
 */
@Composable
fun DebugDeckTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DebugDeckDarkColorScheme else DebugDeckLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = DebugDeckTypography,
        content = content,
    )
}
