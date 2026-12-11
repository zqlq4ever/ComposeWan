package com.zqlq.composewan.ui.account.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults.Indicator
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zqlq.compose.components.PlatformBackHandler
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.account_empty
import com.zqlq.composewan.resources.account_login_hint
import com.zqlq.composewan.resources.account_message_from
import com.zqlq.composewan.resources.account_message_readed
import com.zqlq.composewan.resources.account_message_unread
import com.zqlq.composewan.resources.account_rank_coin
import com.zqlq.composewan.resources.account_rank_level
import com.zqlq.composewan.resources.account_rank_no
import com.zqlq.composewan.resources.account_record_coin
import com.zqlq.composewan.resources.account_record_sign
import com.zqlq.composewan.resources.account_title_message
import com.zqlq.composewan.resources.account_unread_notice
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.click_to_retry
import com.zqlq.composewan.resources.network_unavailable
import com.zqlq.composewan.ui.account.model.AccountItem
import com.zqlq.composewan.ui.account.model.AccountSource
import com.zqlq.composewan.ui.account.model.consumesUnread
import com.zqlq.composewan.ui.account.model.titleRes
import com.zqlq.composewan.ui.account.viewmodel.AccountViewModel
import com.zqlq.composewan.ui.account.viewmodel.LOGIN_REQUIRED_MARKER
import com.zqlq.composewan.ui.account.viewmodel.contract.AccountEvent
import com.zqlq.composewan.ui.account.viewmodel.contract.AccountIntent
import com.zqlq.composewan.ui.account.viewmodel.contract.AccountUiState
import com.zqlq.composewan.ui.common.NETWORK_UNAVAILABLE_MARKER
import com.zqlq.composewan.ui.common.UnreadBadgeStore
import com.zqlq.composewan.ui.components.UnreadBadge
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * 积分中心 / 消息中心共用页面。
 *
 * 四个 Tab 的列表结构完全不同（排行榜 / 积分明细 / 未读消息 / 已读消息），
 * 但分页、刷新、错误重试逻辑一致，统一由 [AccountViewModel] 处理。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    source: AccountSource,
    onBack: () -> Unit,
    onNavigateToWebView: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = koinViewModel(parameters = { parametersOf(source) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val unreadCount by UnreadBadgeStore.count.collectAsStateWithLifecycle()

    PlatformBackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is AccountEvent.NavigateToWebView -> onNavigateToWebView(event.url)
                is AccountEvent.ShowMessage -> if (event.message.isNotBlank()) ToastManager.show(event.message)
                is AccountEvent.ShowMessageRes -> ToastManager.show(event.resId)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(source.titleRes)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(),
            )
        },
    ) { padding ->
        AccountContent(
            state = state,
            unreadCount = unreadCount,
            onIntent = viewModel::handleIntent,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountContent(
    state: AccountUiState,
    unreadCount: Int,
    onIntent: (AccountIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        val selectedIndex =
            state.tabs.indexOf(state.selectedTab).coerceAtLeast(0)
        PrimaryTabRow(selectedTabIndex = selectedIndex) {
            state.tabs.forEach { tab ->
                Tab(
                    selected = tab == state.selectedTab,
                    onClick = { onIntent(AccountIntent.SelectTab(tab)) },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(tab.titleRes),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            // 默认落在「已读」，用角标引导用户主动去点「未读」
                            if (tab.consumesUnread && unreadCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                UnreadBadge(count = unreadCount)
                            }
                        }
                    },
                )
            }
        }

        if (state.selectedTab.consumesUnread) {
            UnreadNotice()
        }

        when {
            state.isLoading && state.items.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error != null && state.items.isEmpty() -> {
                val message =
                    when (state.error) {
                        LOGIN_REQUIRED_MARKER -> stringResource(Res.string.account_login_hint)
                        NETWORK_UNAVAILABLE_MARKER -> stringResource(Res.string.network_unavailable)
                        else -> state.error
                    }
                AccountErrorPane(
                    message = message,
                    onRetry = { onIntent(AccountIntent.Retry) },
                    modifier = Modifier.fillMaxSize().weight(1f),
                )
            }

            else -> {
                val pullToRefreshState = rememberPullToRefreshState()
                PullToRefreshBox(
                    state = pullToRefreshState,
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onIntent(AccountIntent.Refresh) },
                    modifier = Modifier.fillMaxSize().weight(1f),
                    indicator = {
                        Indicator(
                            modifier = Modifier.align(Alignment.TopCenter),
                            isRefreshing = state.isRefreshing,
                            color = MaterialTheme.colorScheme.primary,
                            state = pullToRefreshState,
                        )
                    },
                ) {
                    AccountList(
                        state = state,
                        onItemClick = { url -> onIntent(AccountIntent.ItemClick(url)) },
                        onLoadMore = { onIntent(AccountIntent.LoadMore) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun UnreadNotice() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .background(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                ).padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(
            text = stringResource(Res.string.account_unread_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}

@Composable
private fun AccountErrorPane(
    message: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .clickable(onClick = onRetry)
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message ?: stringResource(Res.string.account_empty),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.click_to_retry),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun AccountList(
    state: AccountUiState,
    onItemClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState, state.items.size, state.hasMore, state.isLoadingMore) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index
            val totalItems = layoutInfo.totalItemsCount
            lastVisibleItem != null && totalItems > 0 && lastVisibleItem >= totalItems - 3
        }.collect { shouldLoadMore ->
            if (shouldLoadMore && state.hasMore && !state.isLoadingMore) onLoadMore()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(12.dp),
    ) {
        items(state.items, key = { it.key }) { item ->
            AccountRow(
                item = item,
                onClick = { (item as? AccountItem.Message)?.link?.let(onItemClick) },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (state.isLoadingMore) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
        }

        if (state.items.isEmpty() && !state.isLoadingMore) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.account_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountRow(
    item: AccountItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        when (item) {
            is AccountItem.Rank -> RankRow(item)
            is AccountItem.Record -> RecordRow(item)
            is AccountItem.Message -> MessageRow(item)
        }
    }
}

@Composable
private fun RankRow(item: AccountItem.Rank) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.account_rank_no, item.rank.ifBlank { "-" }),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(84.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name.ifBlank { "-" },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(Res.string.account_rank_level, item.level),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = stringResource(Res.string.account_rank_coin, item.coinCount),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.tertiary,
        )
    }
}

@Composable
private fun RecordRow(item: AccountItem.Record) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.reason.ifBlank { item.desc },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.desc.isNotBlank() && item.desc != item.reason) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text =
                stringResource(
                    if (item.coinCount >= 0) Res.string.account_record_coin else Res.string.account_record_sign,
                    kotlin.math.abs(item.coinCount),
                ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color =
                if (item.coinCount >= 0) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
        )
    }
}

@Composable
private fun MessageRow(item: AccountItem.Message) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.title.ifBlank { stringResource(Res.string.account_title_message) },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text =
                    stringResource(
                        if (item.isRead) Res.string.account_message_readed else Res.string.account_message_unread,
                    ),
                style = MaterialTheme.typography.labelSmall,
                color =
                    if (item.isRead) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.error
                    },
            )
        }
        if (item.content.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.account_message_from, item.fromUser.ifBlank { "-" }),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            if (item.tag.isNotBlank()) {
                Text(
                    text = item.tag,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = item.niceDate,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
