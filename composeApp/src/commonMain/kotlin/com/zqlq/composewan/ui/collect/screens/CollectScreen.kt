package com.zqlq.composewan.ui.collect.screens

import com.zqlq.compose.components.PlatformBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.composeunstyled.Thumb
import com.composeunstyled.UnstyledVerticalScrollbar
import com.composeunstyled.rememberScrollbarState
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.composewan.ui.collect.viewmodel.CollectViewModel
import com.zqlq.composewan.ui.collect.viewmodel.contract.CollectEvent
import com.zqlq.composewan.ui.collect.viewmodel.contract.CollectIntent
import com.zqlq.composewan.ui.components.ArticleItemView
import org.koin.compose.viewmodel.koinViewModel
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.collect_title
import com.zqlq.composewan.resources.Res

/**
 * 收藏页面
 * 支持收藏文章列表展示、下拉刷新、加载更多、取消收藏
 *
 * @param onBack 返回回调
 * @param onNavigateToWebView 跳转到WebView回调
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectScreen(
    onBack: () -> Unit,
    onNavigateToWebView: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: CollectViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // 系统返回键处理
    PlatformBackHandler {
        onBack()
    }

    // 处理副作用
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CollectEvent.NavigateToWebView -> {
                    onNavigateToWebView(event.url)
                }

                is CollectEvent.ShowMessageRes -> {
                    ToastManager.show(event.resId)
                }

                is CollectEvent.ShowMessage -> {
                    if (event.message.isNotBlank()) {
                        ToastManager.show(event.message)
                    }
                }
            }
        }
    }

    // 下拉刷新状态
    val pullToRefreshState = rememberPullToRefreshState()
    val lazyListState = rememberLazyListState()
    val scrollbarState = rememberScrollbarState(lazyListState)

    // 监听滚动到底部，加载更多
    LaunchedEffect(lazyListState.isScrollInProgress) {
        if (lazyListState.layoutInfo.visibleItemsInfo
                .lastOrNull()
                ?.index == state.articles.size - 1
        ) {
            viewModel.handleIntent(CollectIntent.LoadMoreCollectList)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.collect_title)) },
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
    ) { paddingValues ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) {
            PullToRefreshBox(
                state = pullToRefreshState,
                onRefresh = { viewModel.handleIntent(CollectIntent.RefreshCollectList) },
                isRefreshing = state.isRefreshing,
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = lazyListState,
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(end = 8.dp),
                    ) {
                        // 收藏文章列表
                        items(state.articles, key = { it.id }) {
                            ArticleItemView(
                                article = it,
                                onClick = { viewModel.handleIntent(CollectIntent.OnArticleClick(it)) },
                                onCollectClick = { viewModel.handleIntent(CollectIntent.OnUncollectClick(it)) },
                                modifier =
                                    Modifier
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .testTag("article_item"),
                            )
                        }

                        // 加载更多指示器
                        if (state.isLoadingMore) {
                            item {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(32.dp),
                                    )
                                }
                            }
                        }
                    }

                    UnstyledVerticalScrollbar(
                        scrollbarState = scrollbarState,
                        modifier =
                            Modifier
                                .align(Alignment.CenterEnd)
                                .fillMaxHeight()
                                .width(4.dp),
                    ) {
                        Thumb(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                    RoundedCornerShape(2.dp),
                                ),
                        )
                    }
                }
            }

            // 初始加载指示器
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .align(Alignment.Center),
                )
            }
        }
    }
}
