package io.debugdeck.ui.network.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.debugdeck.R
import io.debugdeck.ui.theme.RevealedHeaderText

private const val MASKED_VALUE = "••••••••••"

/**
 * Single header key/value "chip" used by both the Request and Response header sections.
 *
 * Each header gets its own tinted rounded block (rather than being separated by a hairline
 * divider), so a long list of headers scans as distinct, tappable rows instead of a dense table.
 * Key and value stack vertically within the block so arbitrarily long values — bearer tokens,
 * signed cookies, CSP policies — wrap in place at full width. When [isRedacted] is true, the
 * value is masked until [onToggleReveal] flips [isRevealed] for this key.
 */
@Composable
internal fun HeaderRow(
    key: String,
    value: String,
    isRedacted: Boolean,
    isRevealed: Boolean = false,
    onToggleReveal: (String) -> Unit = {},
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = key,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.size(4.dp))
            if (isRedacted && !isRevealed) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = MASKED_VALUE,
                        fontSize = 13.sp,
                        letterSpacing = 2.sp,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    Spacer(Modifier.size(8.dp))
                    RevealToggle(
                        revealed = false,
                        onClick = { onToggleReveal(key) },
                        contentDescription = stringResource(R.string.debugdeck_cd_reveal_header, key),
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.Top) {
                    SelectionContainer(modifier = Modifier.weight(1f)) {
                        Text(
                            text = value,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = if (isRedacted) RevealedHeaderText else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (isRedacted) {
                        Spacer(Modifier.size(8.dp))
                        RevealToggle(
                            revealed = true,
                            onClick = { onToggleReveal(key) },
                            contentDescription = stringResource(R.string.debugdeck_cd_hide_header, key),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RevealToggle(revealed: Boolean, onClick: () -> Unit, contentDescription: String) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (revealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
            contentDescription = contentDescription,
            modifier = Modifier.size(13.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
