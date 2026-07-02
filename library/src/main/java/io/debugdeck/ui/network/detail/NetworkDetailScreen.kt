package io.debugdeck.ui.network.detail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.debugdeck.R
import io.debugdeck.network.model.NetworkTransaction
import io.debugdeck.ui.network.components.MethodBadge
import io.debugdeck.ui.network.detail.components.ActionButton
import io.debugdeck.ui.network.detail.components.StatusPill
import io.debugdeck.ui.network.detail.util.formatAsTime
import io.debugdeck.ui.network.detail.util.toReadableSizeParts
import io.debugdeck.ui.theme.ActionCurlBg
import io.debugdeck.ui.theme.ActionCurlText
import io.debugdeck.ui.theme.ActionShareBg
import io.debugdeck.ui.theme.ActionShareText
import io.debugdeck.ui.theme.DurationSlowText
import io.debugdeck.ui.theme.DurationWarnText
import io.debugdeck.ui.theme.NetworkAccentPurple
import io.debugdeck.ui.theme.SchemeHttpText
import io.debugdeck.ui.theme.SchemeHttpsText

/**
 * Detail screen entry point used by navigation: collects [NetworkDetailViewModel] state
 * lifecycle-aware (`collectAsStateWithLifecycle`, never the raw `collectAsState`) and delegates
 * rendering to the stateless [NetworkDetailScreenContent].
 */
@Composable
internal fun NetworkDetailScreen(
    onBack: () -> Unit,
    viewModel: NetworkDetailViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    NetworkDetailScreenContent(
        transaction = uiState.transaction,
        selectedTab = uiState.selectedTab,
        revealedHeaders = uiState.revealedHeaders,
        onBack = onBack,
        onSelectTab = viewModel::selectTab,
        onToggleReveal = viewModel::toggleHeaderReveal,
        onCopyBody = { viewModel.copyBody(context) },
        onCopyAsCurl = { viewModel.copyAsCurl(context) },
        onShareAsText = { viewModel.shareAsText(context) },
        onShareAsFile = { viewModel.shareAsFile(context) },
    )
}

/**
 * Stateless detail screen for a single captured [NetworkTransaction]: a hero summary, an
 * Overview / Request / Response tab pager, and a bottom action bar for cURL/share. Exposed
 * separately (rather than as an overload of [NetworkDetailScreen]) so it can be previewed and
 * tested without a real [NetworkDetailViewModel].
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
internal fun NetworkDetailScreenContent(
    transaction: NetworkTransaction?,
    selectedTab: DetailTab = DetailTab.OVERVIEW,
    revealedHeaders: Set<String> = emptySet(),
    onBack: () -> Unit = {},
    onSelectTab: (DetailTab) -> Unit = {},
    onToggleReveal: (String) -> Unit = {},
    onCopyBody: () -> Unit = {},
    onCopyAsCurl: () -> Unit = {},
    onShareAsText: () -> Unit = {},
    onShareAsFile: () -> Unit = {},
) {
    val pagerState = rememberPagerState(initialPage = selectedTab.ordinal) { DetailTab.entries.size }

    LaunchedEffect(pagerState.currentPage) {
        onSelectTab(DetailTab.entries[pagerState.currentPage])
    }
    LaunchedEffect(selectedTab) {
        if (pagerState.currentPage != selectedTab.ordinal) {
            pagerState.animateScrollToPage(selectedTab.ordinal)
        }
    }

    Scaffold(
        topBar = { NetworkDetailTopBar(transaction = transaction, onBack = onBack) },
        bottomBar = {
            if (transaction != null) {
                BottomActionBar(
                    onCopyAsCurl = onCopyAsCurl,
                    onShareAsText = onShareAsText,
                    onShareAsFile = onShareAsFile,
                )
            }
        },
    ) { padding ->
        if (transaction == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.debugdeck_loading),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }

        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            HeroSection(transaction)
            DetailTabRow(selectedTab = selectedTab, onTabSelected = onSelectTab)
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = true,
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                when (DetailTab.entries[page]) {
                    DetailTab.OVERVIEW -> OverviewTab(transaction)
                    DetailTab.REQUEST -> RequestTab(
                        transaction = transaction,
                        revealedHeaders = revealedHeaders,
                        onToggleReveal = onToggleReveal,
                    )
                    DetailTab.RESPONSE -> ResponseTab(
                        transaction = transaction,
                        onCopyBody = onCopyBody,
                        onCopyAsCurl = onCopyAsCurl,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NetworkDetailTopBar(transaction: NetworkTransaction?, onBack: () -> Unit) {
    CenterAlignedTopAppBar(
        navigationIcon = {
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.debugdeck_back),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        title = {
            Text(
                text = transaction?.path.orEmpty(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        actions = {
            if (transaction != null) {
                StatusPill(
                    code = transaction.responseCode,
                    status = transaction.status,
                    modifier = Modifier.padding(end = 12.dp),
                )
            }
        },
    )
}

@Composable
private fun HeroSection(transaction: NetworkTransaction) {
    Surface(color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MethodBadge(transaction.method)
                Spacer(Modifier.width(8.dp))
                SchemeBadge(transaction.scheme)
                val server = transaction.responseHeaders.entries
                    .firstOrNull { it.key.equals("server", ignoreCase = true) }
                    ?.value
                if (!server.isNullOrBlank()) {
                    Text(
                        text = " · $server",
                        color = MaterialTheme.colorScheme.tertiary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                }
            }

            // Full URL is shown in full (wrapping, never truncated) so long paths and query
            // strings stay copy-able via selection instead of being hidden behind an ellipsis.
            SelectionContainer {
                Text(
                    text = "${transaction.host}${transaction.path}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 1.5.em,
                    modifier = Modifier.padding(top = 8.dp, bottom = 10.dp),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DurationChip(transaction.durationMs)
                SizeChip(transaction.responseContentLength ?: transaction.requestContentLength)
                TimeChip(transaction.responseDate ?: transaction.requestDate)
            }
        }
    }
}

@Composable
private fun SchemeBadge(scheme: String) {
    val isHttps = scheme.equals("https", ignoreCase = true)
    Text(
        text = scheme.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = if (isHttps) SchemeHttpsText else SchemeHttpText,
    )
}

@Composable
private fun MetaChip(
    icon: ImageVector,
    value: String,
    unit: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = MaterialTheme.colorScheme.tertiary,
        )
        Spacer(Modifier.width(4.dp))
        Text(text = value, fontWeight = FontWeight.Medium, color = valueColor, fontSize = 12.sp)
        if (unit.isNotEmpty()) {
            Text(text = " $unit", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        }
    }
}

@Composable
private fun DurationChip(durationMs: Long?) {
    val color = when {
        durationMs == null -> MaterialTheme.colorScheme.onSurface
        durationMs > 3000 -> DurationSlowText
        durationMs > 1000 -> DurationWarnText
        else -> MaterialTheme.colorScheme.onSurface
    }
    MetaChip(
        icon = Icons.Outlined.Timer,
        value = durationMs?.toString() ?: "—",
        unit = stringResource(R.string.debugdeck_unit_ms),
        valueColor = color,
    )
}

@Composable
private fun SizeChip(bytes: Long?) {
    val (value, unit) = (bytes ?: 0L).toReadableSizeParts()
    MetaChip(icon = Icons.Outlined.Storage, value = value, unit = unit)
}

@Composable
private fun TimeChip(timestamp: Long?) {
    val formatted = remember(timestamp) { timestamp?.formatAsTime() ?: "—" }
    MetaChip(icon = Icons.Outlined.Schedule, value = formatted, unit = "")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailTabRow(selectedTab: DetailTab, onTabSelected: (DetailTab) -> Unit) {
    TabRow(
        selectedTabIndex = selectedTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surface,
        indicator = {},
    ) {
        DetailTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Tab(
                selected = selected,
                onClick = { onTabSelected(tab) },
                text = {
                    Text(
                        text = tab.label(),
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        color = if (selected) NetworkAccentPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                modifier = Modifier.drawBehind {
                    if (selected) {
                        val strokeHeight = 2.dp.toPx()
                        drawRect(
                            color = NetworkAccentPurple,
                            topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - strokeHeight),
                            size = androidx.compose.ui.geometry.Size(size.width, strokeHeight),
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun DetailTab.label(): String = when (this) {
    DetailTab.OVERVIEW -> stringResource(R.string.debugdeck_tab_overview)
    DetailTab.REQUEST -> stringResource(R.string.debugdeck_tab_request)
    DetailTab.RESPONSE -> stringResource(R.string.debugdeck_tab_response)
}

@Composable
private fun BottomActionBar(
    onCopyAsCurl: () -> Unit,
    onShareAsText: () -> Unit,
    onShareAsFile: () -> Unit,
) {
    var shareMenuExpanded by remember { mutableStateOf(false) }

    Surface(tonalElevation = 0.dp, shadowElevation = 0.dp, modifier = Modifier.fillMaxWidth()) {
        Column {
            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ActionButton(
                    text = stringResource(R.string.debugdeck_action_copy_as_curl),
                    icon = Icons.Outlined.Terminal,
                    background = ActionCurlBg,
                    textColor = ActionCurlText,
                    contentDescription = stringResource(R.string.debugdeck_cd_copy_curl),
                    onClick = onCopyAsCurl,
                    modifier = Modifier.weight(1f),
                )
                Box(modifier = Modifier.weight(1f)) {
                    ActionButton(
                        text = stringResource(R.string.debugdeck_action_share),
                        icon = Icons.Outlined.Share,
                        background = ActionShareBg,
                        textColor = ActionShareText,
                        contentDescription = stringResource(R.string.debugdeck_cd_share),
                        onClick = { shareMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DropdownMenu(
                        expanded = shareMenuExpanded,
                        onDismissRequest = { shareMenuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.debugdeck_share_as_text)) },
                            onClick = {
                                shareMenuExpanded = false
                                onShareAsText()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.debugdeck_share_as_file)) },
                            onClick = {
                                shareMenuExpanded = false
                                onShareAsFile()
                            },
                        )
                    }
                }
            }
        }
    }
}
