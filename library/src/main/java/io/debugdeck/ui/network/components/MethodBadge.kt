package io.debugdeck.ui.network.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.debugdeck.ui.theme.MethodPatchBg
import io.debugdeck.ui.theme.MethodPatchText
import io.debugdeck.ui.theme.StatusErrorBg
import io.debugdeck.ui.theme.StatusErrorText
import io.debugdeck.ui.theme.StatusInfoBg
import io.debugdeck.ui.theme.StatusInfoText
import io.debugdeck.ui.theme.StatusPendingBg
import io.debugdeck.ui.theme.StatusPendingText
import io.debugdeck.ui.theme.StatusSuccessBg
import io.debugdeck.ui.theme.StatusSuccessText
import io.debugdeck.ui.theme.StatusWarningBg
import io.debugdeck.ui.theme.StatusWarningText

@Composable
internal fun MethodBadge(method: String, modifier: Modifier = Modifier) {
    val (background, content) = method.uppercase().toMethodColors()
    Text(
        text = method.uppercase(),
        color = content,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        modifier = modifier
            .background(background, RoundedCornerShape(5.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

private fun String.toMethodColors(): Pair<Color, Color> = when (this) {
    "GET" -> StatusInfoBg to StatusInfoText
    "POST" -> StatusSuccessBg to StatusSuccessText
    "PUT" -> StatusWarningBg to StatusWarningText
    "DELETE" -> StatusErrorBg to StatusErrorText
    "PATCH" -> MethodPatchBg to MethodPatchText
    else -> StatusPendingBg to StatusPendingText
}
