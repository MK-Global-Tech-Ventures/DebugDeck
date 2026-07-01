package io.debugdeck.ui.network.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.debugdeck.ui.theme.NetworkAccentPurpleBg
import io.debugdeck.ui.theme.NetworkAccentPurpleText

/** Small pill showing a numeric count, used as [SectionHeader] trailing content. */
@Composable
internal fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Text(
        text = count.toString(),
        color = NetworkAccentPurpleText,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .background(NetworkAccentPurpleBg, RoundedCornerShape(10.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
    )
}
