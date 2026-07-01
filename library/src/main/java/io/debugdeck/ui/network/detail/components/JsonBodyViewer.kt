package io.debugdeck.ui.network.detail.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.debugdeck.R
import io.debugdeck.ui.theme.JsonKeyColor
import io.debugdeck.ui.theme.JsonKeywordColor
import io.debugdeck.ui.theme.JsonNumberColor
import io.debugdeck.ui.theme.JsonStringColor

/** Generic muted, icon-led placeholder card for an empty section (no body, no headers, …). */
@Composable
internal fun EmptyStateCard(text: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = Icons.Outlined.Remove,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp),
                tint = MaterialTheme.colorScheme.tertiary,
            )
            Text(
                text = text,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.tertiary,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}

/** Empty-state card shown in place of [JsonBodyViewer] when a body is null or blank. */
@Composable
internal fun EmptyBodyCard(modifier: Modifier = Modifier) {
    EmptyStateCard(text = stringResource(R.string.debugdeck_empty_body), modifier = modifier)
}

/** Horizontally-scrollable, syntax-highlighted, selectable JSON (or plain text) body viewer. */
@Composable
internal fun JsonBodyViewer(body: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
    ) {
        SelectionContainer {
            Text(
                text = parseJsonSyntax(body.prettyPrintIfJson()),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                lineHeight = 1.8.em,
                modifier = Modifier.padding(12.dp),
            )
        }
    }
}

private fun String.prettyPrintIfJson(): String {
    val trimmed = trim()
    return try {
        when {
            trimmed.startsWith("{") -> org.json.JSONObject(trimmed).toString(2)
            trimmed.startsWith("[") -> org.json.JSONArray(trimmed).toString(2)
            else -> this
        }
    } catch (_: Exception) {
        this
    }
}

private val tokenRegex = Regex(
    """("(\\.|[^"\\])*")\s*:|("(\\.|[^"\\])*")|(-?\d+\.?\d*([eE][+-]?\d+)?)|\b(true|false|null)\b|([{}\[\],])""",
)

/**
 * Applies basic JSON syntax coloring: keys in blue, string values in green, numbers in amber,
 * booleans/null in purple, and structural characters (braces/brackets/commas) in the default
 * secondary color. Falls back to plain (uncolored) text for non-JSON bodies.
 */
internal fun parseJsonSyntax(body: String): androidx.compose.ui.text.AnnotatedString = buildAnnotatedString {
    var lastIndex = 0
    for (match in tokenRegex.findAll(body)) {
        if (match.range.first > lastIndex) {
            append(body.substring(lastIndex, match.range.first))
        }
        val keyGroup = match.groups[1]
        val stringGroup = match.groups[3]
        val numberGroup = match.groups[5]
        val keywordGroup = match.groups[7]
        val structuralGroup = match.groups[8]
        when {
            keyGroup != null -> {
                withStyle(SpanStyle(color = JsonKeyColor)) { append(keyGroup.value) }
                append(":")
            }
            stringGroup != null -> withStyle(SpanStyle(color = JsonStringColor)) { append(stringGroup.value) }
            numberGroup != null -> withStyle(SpanStyle(color = JsonNumberColor)) { append(numberGroup.value) }
            keywordGroup != null -> withStyle(SpanStyle(color = JsonKeywordColor)) { append(keywordGroup.value) }
            structuralGroup != null -> append(structuralGroup.value)
        }
        lastIndex = match.range.last + 1
    }
    if (lastIndex < body.length) {
        append(body.substring(lastIndex))
    }
}
