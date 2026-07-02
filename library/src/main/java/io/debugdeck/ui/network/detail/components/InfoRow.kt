package io.debugdeck.ui.network.detail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A label/value pair used throughout the Overview tab.
 *
 * Most fields (duration, sizes, timestamps) are short and fixed-format, so they default to a
 * compact inline layout. Fields that can be arbitrarily long in real traffic — host, path — should
 * pass [stacked] = true so the value gets the full row width to wrap into instead of being
 * squeezed into a half-width column next to its label.
 */
@Composable
internal fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    valueFontWeight: FontWeight = FontWeight.Normal,
    monospace: Boolean = false,
    stacked: Boolean = false,
) {
    val fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default

    if (stacked) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.size(3.dp))
            SelectionContainer {
                Text(
                    text = value,
                    fontSize = 14.sp,
                    fontFamily = fontFamily,
                    color = valueColor,
                    fontWeight = valueFontWeight,
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.45f),
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontFamily = fontFamily,
                color = valueColor,
                fontWeight = valueFontWeight,
                textAlign = TextAlign.End,
                modifier = Modifier.weight(0.55f),
            )
        }
    }
}
