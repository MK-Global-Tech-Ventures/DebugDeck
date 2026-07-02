package io.debugdeck.ui.network.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Description
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.debugdeck.DebugDeck
import io.debugdeck.R
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.ui.network.detail.components.CountBadge
import io.debugdeck.ui.network.detail.components.DetailSectionCard
import io.debugdeck.ui.network.detail.components.EmptyBodyCard
import io.debugdeck.ui.network.detail.components.EmptyStateCard
import io.debugdeck.ui.network.detail.components.HeaderRow
import io.debugdeck.ui.network.detail.components.JsonBodyViewer
import io.debugdeck.ui.network.detail.components.SectionHeader

/** "Request" tab: request headers (with redaction) and the request body. */
@Composable
internal fun RequestTab(
    transaction: NetworkTransaction,
    revealedHeaders: Set<String>,
    onToggleReveal: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val redactedKeys = remember { DebugDeck.currentConfig().redactHeaders.map { it.lowercase() }.toSet() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        DetailSectionCard {
            SectionHeader(
                title = stringResource(R.string.debugdeck_section_request_headers),
                icon = Icons.Outlined.ArrowUpward,
                trailingContent = { CountBadge(transaction.requestHeaders.size) },
            )
            if (transaction.requestHeaders.isEmpty()) {
                EmptyStateCard(text = stringResource(R.string.debugdeck_empty_headers))
            } else {
                transaction.requestHeaders.entries.forEachIndexed { index, (key, value) ->
                    if (index > 0) Spacer(Modifier.height(8.dp))
                    HeaderRow(
                        key = key,
                        value = value,
                        isRedacted = key.lowercase() in redactedKeys,
                        isRevealed = key in revealedHeaders,
                        onToggleReveal = onToggleReveal,
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        SectionHeader(title = stringResource(R.string.debugdeck_section_request_body), icon = Icons.Outlined.Description)
        val body = transaction.requestBody
        if (body.isNullOrBlank()) {
            EmptyBodyCard()
        } else {
            JsonBodyViewer(body)
        }
    }
}
