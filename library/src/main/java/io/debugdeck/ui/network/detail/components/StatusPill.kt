package io.debugdeck.ui.network.detail.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.debugdeck.R
import io.debugdeck.network.model.TransactionStatus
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

/**
 * Rounded status indicator for the detail screen's top bar, e.g. "200 OK" or "Pending".
 *
 * @param code the HTTP response code, or null while the request is in flight.
 * @param status the transaction's lifecycle state, used to detect network failures.
 */
@Composable
internal fun StatusPill(code: Int?, status: TransactionStatus, modifier: Modifier = Modifier) {
    val (label, background, content) = statusPillStyle(code, status)
    Text(
        text = label,
        color = content,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .background(background, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

@Composable
private fun statusPillStyle(code: Int?, status: TransactionStatus): Triple<String, Color, Color> = when {
    status is TransactionStatus.Failed ->
        Triple(stringResource(R.string.debugdeck_status_failed), StatusErrorBg, StatusErrorText)
    code == null ->
        Triple(stringResource(R.string.debugdeck_status_pending), StatusPendingBg, StatusPendingText)
    code in 200..299 ->
        Triple(stringResource(R.string.debugdeck_status_ok, code), StatusSuccessBg, StatusSuccessText)
    code in 300..399 ->
        Triple(stringResource(R.string.debugdeck_status_moved, code), StatusInfoBg, StatusInfoText)
    code in 400..499 ->
        Triple(stringResource(R.string.debugdeck_status_not_found, code), StatusWarningBg, StatusWarningText)
    code in 500..599 ->
        Triple(stringResource(R.string.debugdeck_status_error, code), StatusErrorBg, StatusErrorText)
    else ->
        Triple(code.toString(), StatusPendingBg, StatusPendingText)
}
