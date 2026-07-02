package io.debugdeck.ui.network.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.debugdeck.R
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.ui.network.detail.components.CopyButton
import io.debugdeck.ui.network.detail.components.CountBadge
import io.debugdeck.ui.network.detail.components.CurlButton
import io.debugdeck.ui.network.detail.components.DetailSectionCard
import io.debugdeck.ui.network.detail.components.EmptyBodyCard
import io.debugdeck.ui.network.detail.components.EmptyStateCard
import io.debugdeck.ui.network.detail.components.HeaderRow
import io.debugdeck.ui.network.detail.components.JsonBodyViewer
import io.debugdeck.ui.network.detail.components.SectionHeader

/** "Response" tab: response headers (never redacted) and the response body, with cURL/copy actions. */
@Composable
internal fun ResponseTab(
    transaction: NetworkTransaction,
    onCopyBody: () -> Unit,
    onCopyAsCurl: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        DetailSectionCard {
            SectionHeader(
                title = stringResource(R.string.debugdeck_section_response_headers),
                icon = Icons.Outlined.ArrowDownward,
                trailingContent = { CountBadge(transaction.responseHeaders.size) },
            )
            if (transaction.responseHeaders.isEmpty()) {
                EmptyStateCard(text = stringResource(R.string.debugdeck_empty_headers))
            } else {
                transaction.responseHeaders.entries.forEachIndexed { index, (key, value) ->
                    if (index > 0) Spacer(Modifier.height(8.dp))
                    HeaderRow(key = key, value = value, isRedacted = false)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.debugdeck_section_response_body),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurlButton(onClick = onCopyAsCurl)
                CopyButton(onClick = onCopyBody)
            }
        }
        Spacer(Modifier.height(10.dp))

        val body = transaction.responseBody
        if (body.isNullOrBlank()) {
            EmptyBodyCard()
        } else {
            JsonBodyViewer(body)
        }
    }
}
