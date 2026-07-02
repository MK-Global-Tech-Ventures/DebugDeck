package io.debugdeck.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Fixed (non-theme-adaptive) colors used by the Network Inspector detail screen. These are
 * deliberately not derived from [androidx.compose.material3.ColorScheme] — status/method/syntax
 * colors need to stay recognizable regardless of the host's light/dark theme.
 */

// Accent
val NetworkAccentPurple = Color(0xFF534AB7)
val NetworkAccentPurpleBg = Color(0xFFEEEDFE)
val NetworkAccentPurpleText = Color(0xFF3C3489)

// Status pill / method badge palette — shared bg+text pairs per HTTP status family
val StatusSuccessBg = Color(0xFFEAF3DE)
val StatusSuccessText = Color(0xFF27500A)

val StatusInfoBg = Color(0xFFE6F1FB)
val StatusInfoText = Color(0xFF0C447C)

val StatusWarningBg = Color(0xFFFAEEDA)
val StatusWarningText = Color(0xFF633806)

val StatusErrorBg = Color(0xFFFCEBEB)
val StatusErrorText = Color(0xFF791F1F)

val StatusPendingBg = Color(0xFFF1EFE8)
val StatusPendingText = Color(0xFF444441)

// Method badge palette (PATCH has its own purple pair distinct from the accent)
val MethodPatchBg = Color(0xFFEEEDFE)
val MethodPatchText = Color(0xFF3C3489)

// Scheme badge
val SchemeHttpsText = Color(0xFF185FA5)
val SchemeHttpText = Color(0xFF854F0B)

// Duration emphasis colors (Overview "Timing" section + Hero duration chip)
val DurationFastText = Color(0xFF185FA5)
val DurationWarnText = Color(0xFF854F0B)
val DurationSlowText = Color(0xFFA32D2D)

// Reveal-header value color, once revealed
val RevealedHeaderText = Color(0xFF3B6D11)

// JSON syntax highlighting
val JsonKeyColor = Color(0xFF185FA5)
val JsonStringColor = Color(0xFF3B6D11)
val JsonNumberColor = Color(0xFF854F0B)
val JsonKeywordColor = Color(0xFF534AB7)

// Bottom action bar buttons
val ActionCurlBg = Color(0xFFEEEDFE)
val ActionCurlText = Color(0xFF3C3489)
val ActionShareBg = Color(0xFFE6F1FB)
val ActionShareText = Color(0xFF0C447C)
