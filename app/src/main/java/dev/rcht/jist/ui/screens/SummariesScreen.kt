package dev.rcht.jist.ui.screens

import dev.rcht.jist.R
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import dev.rcht.jist.ui.components.GlassScaffold
import dev.rcht.jist.ui.components.SummaryCard
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.rcht.jist.ui.summaries.SummariesUiState
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.text.font.FontWeight

private const val SUMMARIES_PAGE_SIZE = 20

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummariesScreen(
    uiState: SummariesUiState = SummariesUiState(),
    onSearchChange: (String) -> Unit = {},
    onAppFilterChange: (String?) -> Unit = {},
    onSummaryClick: (Long) -> Unit = {},
    onDeleteSummaries: (List<Long>) -> Unit = {},
    onRefresh: () -> Unit = {},
    isRefreshing: Boolean = false,
    onLoadMore: () -> Unit = {},
    isLoadingMore: Boolean = false,
    hasMore: Boolean = false,
    modifier: Modifier = Modifier
) {
    var isSelecting by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var unreadExpanded by rememberSaveable { mutableStateOf(true) }
    var readExpanded by rememberSaveable { mutableStateOf(false) }
    val lazyListState = rememberLazyListState()
    // Must match PAGE_SIZE in SummariesViewModel. Only treat "near the end" as
    // a load-more trigger once the list holds a full page; otherwise a collapsed
    // list (header + spacer) trivially satisfies the proximity check and the
    // LaunchedEffect below pages backwards through old summaries in the
    // background, making stale unread summaries surface under "未读".
    val shouldLoadMore by remember {
        derivedStateOf {
            val info = lazyListState.layoutInfo
            info.totalItemsCount >= SUMMARIES_PAGE_SIZE &&
                (info.visibleItemsInfo.lastOrNull()?.index ?: 0) >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && hasMore && !isLoadingMore) onLoadMore()
    }

    GlassScaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    if (isSelecting) {
                        Text("${stringResource(R.string.selection_count, selectedIds.size)}", fontWeight = FontWeight.SemiBold)
                    } else {
                        Text(stringResource(R.string.summaries_title), fontWeight = FontWeight.SemiBold)
                    }
                },
                navigationIcon = {
                    if (isSelecting) {
                        IconButton(onClick = { isSelecting = false; selectedIds = emptySet() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel")
                        }
                    }
                },
                actions = {
                    if (selectedIds.isNotEmpty()) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (isSelecting && selectedIds.size < uiState.filteredSummaries.size) {
                        TextButton(onClick = {
                            selectedIds = uiState.filteredSummaries.map { it.id }.toSet()
                        }) {
                            Text(stringResource(R.string.app_settings_select_all))
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    if (!isSelecting) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(stringResource(R.string.summaries_search), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)) },
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (uiState.filteredSummaries.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.summaries_empty),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.summaries_empty_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                } else {
                    val unreadSummaries = uiState.filteredSummaries.filter { !it.isRead }
                    val readSummaries = uiState.filteredSummaries.filter { it.isRead }
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (unreadSummaries.isNotEmpty()) {
                            item(key = "header_unread") {
                                SummarySectionHeader(
                                    title = "未读",
                                    isUnreadGroup = true,
                                    isExpanded = unreadExpanded,
                                    onToggle = { unreadExpanded = !unreadExpanded }
                                )
                            }
                            if (unreadExpanded) {
                                items(unreadSummaries, key = { it.id }) { summary ->
                                    SummaryItem(
                                        summary = summary,
                                        selected = summary.id in selectedIds,
                                        isSelecting = isSelecting,
                                        onClick = { onSummaryClick(summary.id) },
                                        onLongClick = {
                                            if (!isSelecting) {
                                                isSelecting = true
                                                selectedIds = setOf(summary.id)
                                            }
                                        },
                                        onSelectChange = { checked ->
                                            selectedIds = if (checked) selectedIds + summary.id else selectedIds - summary.id
                                        }
                                    )
                                }
                            }
                        }
                        if (readSummaries.isNotEmpty()) {
                            item(key = "header_read") {
                                SummarySectionHeader(
                                    title = "已读",
                                    isUnreadGroup = false,
                                    isExpanded = readExpanded,
                                    onToggle = { readExpanded = !readExpanded }
                                )
                            }
                            if (readExpanded) {
                                items(readSummaries, key = { it.id }) { summary ->
                                    SummaryItem(
                                        summary = summary,
                                        selected = summary.id in selectedIds,
                                        isSelecting = isSelecting,
                                        onClick = { onSummaryClick(summary.id) },
                                        onLongClick = {
                                            if (!isSelecting) {
                                                isSelecting = true
                                                selectedIds = setOf(summary.id)
                                            }
                                        },
                                        onSelectChange = { checked ->
                                            selectedIds = if (checked) selectedIds + summary.id else selectedIds - summary.id
                                        }
                                    )
                                }
                            }
                        }
                        if (isLoadingMore) {
                            item(key = "loading_more") {
                                Box(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.summaries_delete_title)) },
            text = { Text(stringResource(R.string.summaries_delete_message, selectedIds.size)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteSummaries(selectedIds.toList())
                    showDeleteConfirm = false
                    isSelecting = false
                    selectedIds = emptySet()
                }) {
                    Text(stringResource(R.string.summaries_delete_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.summaries_delete_cancel))
                }
            }
        )
    }
}

@Composable
private fun SummaryItem(
    summary: dev.rcht.jist.data.db.entity.SummaryEntity,
    selected: Boolean,
    isSelecting: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSelectChange: (Boolean) -> Unit
) {
    SummaryCard(
        summary = summary,
        onClick = onClick,
        onLongClick = onLongClick,
        selected = selected,
        isSelecting = isSelecting,
        onSelectChange = onSelectChange,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun SummarySectionHeader(title: String, isUnreadGroup: Boolean, isExpanded: Boolean, onToggle: () -> Unit) {
    val rotation = if (isExpanded) 0f else -90f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onToggle)
            .padding(top = 12.dp, bottom = 4.dp, start = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isUnreadGroup) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (isUnreadGroup) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = if (isExpanded) "收起" else "展开",
            modifier = Modifier.size(16.dp).rotate(rotation),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview
@Composable
private fun SummariesScreenPreview() {
    dev.rcht.jist.ui.theme.JistTheme {
        SummariesScreen(
            uiState = SummariesUiState(
                isLoading = false,
                filteredSummaries = listOf(
                    dev.rcht.jist.data.db.entity.SummaryEntity(
                        id = 1,
                        packageName = "com.whatsapp",
                        conversationKey = "team_chat",
                        appName = "WhatsApp",
                        contactOrGroup = "Design Team",
                        summaryText = "Sarah shared new mockups for the dashboard redesign. The team discussed color palette changes and approved the glassmorphism approach.",
                        messageCount = 12,
                        modelUsed = "unknown",
                        createdAt = System.currentTimeMillis()
                    ),
                    dev.rcht.jist.data.db.entity.SummaryEntity(
                        id = 2,
                        packageName = "com.slack",
                        conversationKey = "general",
                        appName = "Slack",
                        contactOrGroup = "#general",
                        summaryText = "Sprint planning meeting moved to Friday. New deployment pipeline is ready for testing.",
                        messageCount = 8,
                        modelUsed = "unknown",
                        createdAt = System.currentTimeMillis() - 3600000
                    )
                )
            )
        )
    }
}
