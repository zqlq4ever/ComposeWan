package com.zqlq.composewan.ui.feed.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zqlq.compose.components.PlatformBackHandler
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.composewan.data.model.ArticleItem
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.feed_empty
import com.zqlq.composewan.ui.components.ArticleItemView
import com.zqlq.composewan.ui.components.ErrorRetryPane
import com.zqlq.composewan.ui.feed.model.FeedSource
import com.zqlq.composewan.ui.feed.model.titleRes
import com.zqlq.composewan.ui.feed.viewmodel.FeedViewModel
import com.zqlq.composewan.ui.feed.viewmodel.contract.FeedEvent
import com.zqlq.composewan.ui.feed.viewmodel.contract.FeedIntent
import com.zqlq.composewan.ui.feed.viewmodel.contract.FeedUiState
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * 通用文章流页面。
 *
 * 同一个页面承载置顶文章 / 最新项目 / 项目 / 问答 / 公众号 / 教程 / 广场 / 热门板块，
 * 差异（页码起始、是否分页、是否需要分类 Tab）由 [FeedSource] 描述。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleFeedScreen(
    source: FeedSource,
    onBack: () -> Unit,
    onNavigateToWebView: (String) -> Unit,
    onNavigateToUserShare: (Int, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    viewModel: FeedViewModel = koinViewModel(parameters = { parametersOf(source) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PlatformBackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is FeedEvent.NavigateToWebView -> onNavigateToWebView(event.url)
                is FeedEvent.NavigateToUserShare -> onNavigateToUserShare(event.userId, event.userName)
                is FeedEvent.ShowMessage -> if (event.message.isNotBlank()) ToastManager.show(event.message)
                is FeedEvent.ShowMessageRes -> ToastManager.show(event.resId)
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
        FeedContent(
            state = state,
            onIntent = viewModel::handleIntent,
            // 只有广场文章的 userId 稳定指向分享人，其余来源作者昵称不可点
            enableAuthorClick = source == FeedSource.SQUARE,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedContent(
    state: FeedUiState,
    onIntent: (FeedIntent) -> Unit,
    enableAuthorClick: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (state.tabs.isNotEmpty()) {
            val selectedIndex =
                state.tabs.indexOfFirst { it.id == state.selectedTabId }.coerceAtLeast(0)
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedIndex,
                modifier = Modifier.fillMaxWidth(),
                edgePadding = 8.dp,
                divider = {},
            ) {
                state.tabs.forEach { tab ->
                    Tab(
                        selected = tab.id == state.selectedTabId,
                        onClick = { onIntent(FeedIntent.SelectTab(tab.id)) },
                        text = {
                            Text(
                                text = tab.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        when {
            state.isLoading && state.articles.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error != null && state.articles.isEmpty() -> {
                ErrorRetryPane(
                    message = state.error,
                    onRetry = { onIntent(FeedIntent.Retry) },
                    modifier = Modifier.fillMaxSize().weight(1f),
                )
            }

            else -> {
                val pullToRefreshState = rememberPullToRefreshState()
                PullToRefreshBox(
                    state = pullToRefreshState,
                    isRefreshing = state.isRefreshing,
                    onRefresh = { onIntent(FeedIntent.Refresh) },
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
                    FeedArticleList(
                        articles = state.articles,
                        isLoadingMore = state.isLoadingMore,
                        hasMore = state.hasMore,
                        enableAuthorClick = enableAuthorClick,
                        onArticleClick = { url -> onIntent(FeedIntent.ArticleClick(url)) },
                        onCollectClick = { id, isCollect ->
                            onIntent(FeedIntent.CollectClick(id, isCollect))
                        },
                        onAuthorClick = { userId, userName ->
                            onIntent(FeedIntent.AuthorClick(userId, userName))
                        },
                        onLoadMore = { onIntent(FeedIntent.LoadMore) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedArticleList(
    articles: List<ArticleItem>,
    isLoadingMore: Boolean,
    hasMore: Boolean,
    enableAuthorClick: Boolean,
    onArticleClick: (String) -> Unit,
    onCollectClick: (Int, Boolean) -> Unit,
    onAuthorClick: (Int, String) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState, articles.size, hasMore, isLoadingMore) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index
            val totalItems = layoutInfo.totalItemsCount
            lastVisibleItem != null && totalItems > 0 && lastVisibleItem >= totalItems - 3
        }.collect { shouldLoadMore ->
            if (shouldLoadMore && hasMore && !isLoadingMore) onLoadMore()
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
    ) {
        items(articles, key = { it.id }) { article ->
            ArticleItemView(
                article = article,
                onClick = { onArticleClick(article.url) },
                onCollectClick = { onCollectClick(article.id, article.isCollect) },
                onAuthorClick =
                    if (enableAuthorClick && article.shareUserId > 0) {
                        { onAuthorClick(article.shareUserId, article.shareUser.ifBlank { article.author }) }
                    } else {
                        null
                    },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }

        if (isLoadingMore) {
            item {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
        }

        if (articles.isEmpty() && !isLoadingMore) {
            item {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.feed_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
