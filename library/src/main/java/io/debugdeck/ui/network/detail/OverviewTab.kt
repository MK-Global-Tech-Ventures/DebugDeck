package io.debugdeck.ui.network.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.debugdeck.R
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.ui.network.detail.components.DetailSectionCard
import io.debugdeck.ui.network.detail.components.InfoRow
import io.debugdeck.ui.network.detail.components.SectionHeader
import io.debugdeck.ui.network.detail.util.formatAsTime
import io.debugdeck.ui.network.detail.util.toReadableSize
import io.debugdeck.ui.theme.DurationFastText
import io.debugdeck.ui.theme.DurationSlowText
import io.debugdeck.ui.theme.DurationWarnText

/** "Overview" tab: timing, connection, and size summaries for the transaction. */
@Composable
internal fun OverviewTab(transaction: NetworkTransaction, modifier: Modifier = Modifier) {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val unitMs = stringResource(R.string.debugdeck_unit_ms)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        DetailSectionCard {
            SectionHeader(title = stringResource(R.string.debugdeck_section_timing), icon = Icons.Outlined.Timeline)
            InfoRow(
                label = stringResource(R.string.debugdeck_label_request_sent),
                value = transaction.requestDate.formatAsTime(),
            )
            InfoRow(
                label = stringResource(R.string.debugdeck_label_response_received),
                value = transaction.responseDate?.formatAsTime() ?: "—",
            )
            val durationMs = transaction.durationMs
            InfoRow(
                label = stringResource(R.string.debugdeck_label_duration),
                value = durationMs?.let { "$it$unitMs" } ?: "—",
                valueColor = when {
                    durationMs == null -> MaterialTheme.colorScheme.onSurface
                    durationMs > 3000 -> DurationSlowText
                    durationMs > 1000 -> DurationWarnText
                    else -> DurationFastText
                },
                valueFontWeight = FontWeight.Medium,
            )

            HorizontalDivider(
                thickness = 0.5.dp,
                color = dividerColor,
                modifier = Modifier.padding(vertical = 12.dp),
            )

            SectionHeader(title = stringResource(R.string.debugdeck_section_connection), icon = Icons.Outlined.Link)
            InfoRow(
                label = stringResource(R.string.debugdeck_label_host),
                value = transaction.host,
                monospace = true,
                stacked = true,
            )
            InfoRow(label = stringResource(R.string.debugdeck_label_scheme), value = transaction.scheme.uppercase())
            InfoRow(label = stringResource(R.string.debugdeck_label_method), value = transaction.method)
            InfoRow(
                label = stringResource(R.string.debugdeck_label_path),
                value = transaction.path,
                monospace = true,
                stacked = true,
            )

            HorizontalDivider(
                thickness = 0.5.dp,
                color = dividerColor,
                modifier = Modifier.padding(vertical = 12.dp),
            )

            SectionHeader(title = stringResource(R.string.debugdeck_section_size), icon = Icons.Outlined.Storage)
            InfoRow(
                label = stringResource(R.string.debugdeck_label_request_body_size),
                value = (transaction.requestContentLength ?: 0L).toReadableSize(),
            )
            InfoRow(
                label = stringResource(R.string.debugdeck_label_response_body_size),
                value = (transaction.responseContentLength ?: 0L).toReadableSize(),
            )
        }
    }
}
