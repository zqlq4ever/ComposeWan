package com.zqlq.composewan.ui.system.screens

import com.zqlq.compose.components.PlatformBackHandler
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.composewan.data.model.ArticleItem
import com.zqlq.composewan.data.model.SystemChild
import com.zqlq.composewan.ui.components.ArticleItemView
import com.zqlq.composewan.ui.components.ErrorRetryPane
import com.zqlq.composewan.ui.system.viewmodel.SystemDetailViewModel
import com.zqlq.composewan.ui.system.viewmodel.contract.SystemDetailEvent
import com.zqlq.composewan.ui.system.viewmodel.contract.SystemDetailIntent
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.Res

/**
 * 体系详情页面
 *
 * @param modifier 修饰符
 * @param onBack 返回回调
 * @param onNavigateToWebView 跳转 WebView 回调
 * @param categoryName 分类名称
 * @param children 子分类列表
 * @param viewModel ViewModel
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemDetailScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    onNavigateToWebView: (String) -> Unit = {},
    categoryName: String,
    children: List<SystemChild>,
    viewModel: SystemDetailViewModel =
        koinViewModel(
            parameters = { parametersOf(categoryName, children) },
        ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val current = viewModel.uiState.value
        if (current.error != null && current.articles.isEmpty() && !current.isLoading) {
            viewModel.handleIntent(SystemDetailIntent.Retry)
        }
    }

    // 系统返回键处理
    PlatformBackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is SystemDetailEvent.NavigateToWebView -> onNavigateToWebView(event.url)
                is SystemDetailEvent.ShowMessage -> if (event.message.isNotBlank()) ToastManager.show(event.message)
                is SystemDetailEvent.ShowMessageRes -> ToastManager.show(event.resId)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(categoryName) },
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
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) {
            // Tab 栏
            PrimaryScrollableTabRow(
                selectedTabIndex = state.children.indexOfFirst { it.id == state.selectedChildId },
                modifier = Modifier.fillMaxWidth(),
                edgePadding = 4.dp,
                divider = { /* 隐藏分割线 */ },
            ) {
                state.children.forEach { child ->
                    Tab(
                        selected = child.id == state.selectedChildId,
                        onClick = {
                            viewModel.handleIntent(SystemDetailIntent.SelectChild(child.id))
                        },
                        text = {
                            Text(
                                text = child.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 内容区域
            when {
                state.isLoading && state.articles.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.error != null && state.articles.isEmpty() -> {
                    ErrorRetryPane(
                        message = state.error,
                        onRetry = { viewModel.handleIntent(SystemDetailIntent.Retry) },
                    )
                }

                else -> {
                    ArticleList(
                        articles = state.articles,
                        isLoading = state.isLoading,
                        onArticleClick = { url -> viewModel.handleIntent(SystemDetailIntent.ArticleClick(url)) },
                        onCollectClick = { id, isCollect ->
                            viewModel.handleIntent(SystemDetailIntent.CollectClick(id, isCollect))
                        },
                        onLoadMore = { viewModel.handleIntent(SystemDetailIntent.LoadMore) },
                    )
                }
            }
        }
    }
}

/**
 * 文章列表组件
 */
@Composable
private fun ArticleList(
    articles: List<ArticleItem>,
    isLoading: Boolean,
    onArticleClick: (String) -> Unit,
    onCollectClick: (Int, Boolean) -> Unit,
    onLoadMore: () -> Unit,
) {
    val listState = rememberLazyListState()

    // 监听滚动，触发加载更多
    LaunchedEffect(listState, articles.size, isLoading) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index
            val totalItems = layoutInfo.totalItemsCount
            lastVisibleItem != null && totalItems > 0 && lastVisibleItem >= totalItems - 3
        }.collect { shouldLoadMore ->
            if (shouldLoadMore && !isLoading) {
                onLoadMore()
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        items(articles, key = { it.id }) {
            ArticleItemView(
                article = it,
                onClick = { onArticleClick(it.url) },
                onCollectClick = { onCollectClick(it.id, it.isCollect) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        if (isLoading) {
            item {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}
