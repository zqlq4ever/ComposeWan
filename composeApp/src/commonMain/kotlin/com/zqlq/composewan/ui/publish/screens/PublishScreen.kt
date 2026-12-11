package com.zqlq.composewan.ui.publish.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zqlq.compose.components.ConfirmPop
import com.zqlq.compose.components.PlatformBackHandler
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.composewan.data.model.ArticleItem
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.action_back
import com.zqlq.composewan.resources.feed_empty
import com.zqlq.composewan.resources.share_add
import com.zqlq.composewan.resources.share_add_dialog_title
import com.zqlq.composewan.resources.share_article_by
import com.zqlq.composewan.resources.share_cancel
import com.zqlq.composewan.resources.share_confirm
import com.zqlq.composewan.resources.share_delete
import com.zqlq.composewan.resources.share_delete_confirm_message
import com.zqlq.composewan.resources.share_delete_confirm_title
import com.zqlq.composewan.resources.share_empty
import com.zqlq.composewan.resources.share_go_login
import com.zqlq.composewan.resources.share_input_link
import com.zqlq.composewan.resources.share_input_title
import com.zqlq.composewan.resources.share_login_hint
import com.zqlq.composewan.resources.share_status_pending
import com.zqlq.composewan.resources.share_status_public
import com.zqlq.composewan.resources.share_status_self_visible
import com.zqlq.composewan.resources.share_submit_hint
import com.zqlq.composewan.resources.share_title_my
import com.zqlq.composewan.resources.share_title_user
import com.zqlq.composewan.resources.share_user_level
import com.zqlq.composewan.resources.share_user_points
import com.zqlq.composewan.resources.share_user_rank
import com.zqlq.composewan.ui.components.ErrorRetryPane
import com.zqlq.composewan.ui.publish.model.SharePageArgs
import com.zqlq.composewan.ui.publish.model.SharePageMode
import com.zqlq.composewan.ui.publish.model.ShareStatus
import com.zqlq.composewan.ui.publish.model.ShareUserInfo
import com.zqlq.composewan.ui.publish.model.canEdit
import com.zqlq.composewan.ui.publish.model.shareStatus
import com.zqlq.composewan.ui.publish.viewmodel.PublishViewModel
import com.zqlq.composewan.ui.publish.viewmodel.SHARE_LOGIN_REQUIRED_MARKER
import com.zqlq.composewan.ui.publish.viewmodel.contract.PublishEvent
import com.zqlq.composewan.ui.publish.viewmodel.contract.PublishIntent
import com.zqlq.composewan.ui.publish.viewmodel.contract.PublishUiState
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * 内容产出页面：我的分享 / 分享人主页共用一个 Screen。
 *
 * - [SharePageMode.MY_SHARES]：需登录，右下角 FAB 投稿、每行可删除、展示审核状态标签；
 * - [SharePageMode.USER_SHARES]：无需登录，只读，顶部展示分享人积分信息。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublishScreen(
    args: SharePageArgs,
    onBack: () -> Unit,
    onNavigateToWebView: (String) -> Unit,
    onNavigateToLogin: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: PublishViewModel = koinViewModel(parameters = { parametersOf(args) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PlatformBackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                is PublishEvent.NavigateToWebView -> onNavigateToWebView(event.url)
                PublishEvent.NavigateToLogin -> onNavigateToLogin()
                is PublishEvent.ShowMessage -> if (event.message.isNotBlank()) ToastManager.show(event.message)
                is PublishEvent.ShowMessageRes -> ToastManager.show(event.resId)
            }
        }
    }

    val title =
        when (args.mode) {
            SharePageMode.MY_SHARES -> stringResource(Res.string.share_title_my)
            SharePageMode.USER_SHARES -> stringResource(Res.string.share_title_user, args.userName)
        }
    val addLabel = stringResource(Res.string.share_add)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(title) },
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
        floatingActionButton = {
            if (args.mode.canEdit && state.isLoggedIn) {
                FloatingActionButton(onClick = { viewModel.handleIntent(PublishIntent.OpenAddDialog) }) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = addLabel)
                }
            }
        },
    ) { padding ->
        PublishContent(
            state = state,
            args = args,
            onIntent = viewModel::handleIntent,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(padding),
        )
    }

    if (state.showAddDialog) {
        AddArticleDialog(
            state = state,
            onIntent = viewModel::handleIntent,
        )
    }

    state.pendingDelete?.let { article ->
        ConfirmPop(
            title = stringResource(Res.string.share_delete_confirm_title),
            message = stringResource(Res.string.share_delete_confirm_message, article.title),
            confirmText = stringResource(Res.string.share_delete),
            cancelText = stringResource(Res.string.share_cancel),
            onConfirm = { viewModel.handleIntent(PublishIntent.ConfirmDelete) },
            onCancel = { viewModel.handleIntent(PublishIntent.DismissDelete) },
            onDismiss = { viewModel.handleIntent(PublishIntent.DismissDelete) },
            confirmContainerColor = MaterialTheme.colorScheme.error,
            confirmContentColor = MaterialTheme.colorScheme.onError,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PublishContent(
    state: PublishUiState,
    args: SharePageArgs,
    onIntent: (PublishIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        state.isLoading && state.articles.isEmpty() -> {
            Box(modifier = modifier, contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.error == SHARE_LOGIN_REQUIRED_MARKER && state.articles.isEmpty() -> {
            LoginRequiredPane(
                onLogin = { onIntent(PublishIntent.LoginClick) },
                modifier = modifier,
            )
        }

        state.error != null && state.articles.isEmpty() -> {
            ErrorRetryPane(
                message = state.error,
                onRetry = { onIntent(PublishIntent.Retry) },
                modifier = modifier,
            )
        }

        else -> {
            val pullToRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                state = pullToRefreshState,
                isRefreshing = state.isRefreshing,
                onRefresh = { onIntent(PublishIntent.Refresh) },
                modifier = modifier,
                indicator = {
                    Indicator(
                        modifier = Modifier.align(Alignment.TopCenter),
                        isRefreshing = state.isRefreshing,
                        color = MaterialTheme.colorScheme.primary,
                        state = pullToRefreshState,
                    )
                },
            ) {
                ShareArticleList(
                    state = state,
                    args = args,
                    onIntent = onIntent,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
private fun LoginRequiredPane(
    onLogin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(Res.string.share_login_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onLogin) {
            Text(
                text = stringResource(Res.string.share_go_login),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ShareArticleList(
    state: PublishUiState,
    args: SharePageArgs,
    onIntent: (PublishIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(listState, state.articles.size, state.hasMore, state.isLoadingMore) {
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index
            val totalItems = layoutInfo.totalItemsCount
            lastVisibleItem != null && totalItems > 0 && lastVisibleItem >= totalItems - 3
        }.collect { shouldLoadMore ->
            if (shouldLoadMore && state.hasMore && !state.isLoadingMore) onIntent(PublishIntent.LoadMore)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(12.dp),
    ) {
        // 分享人主页头部：积分 / 等级 / 排名
        if (args.mode == SharePageMode.USER_SHARES) {
            state.userInfo?.let { info ->
                item {
                    ShareUserHeader(info = info, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        items(state.articles, key = { it.id }) { article ->
            ShareArticleRow(
                article = article,
                editable = args.mode.canEdit,
                onClick = { onIntent(PublishIntent.ArticleClick(article.url)) },
                onDeleteClick = { onIntent(PublishIntent.RequestDelete(article)) },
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

        if (state.articles.isEmpty() && !state.isLoadingMore && state.error == null) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text =
                            stringResource(
                                if (args.mode.canEdit) Res.string.share_empty else Res.string.feed_empty,
                            ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** 分享人主页头部：昵称 + 积分 / 等级 / 排名。 */
@Composable
private fun ShareUserHeader(
    info: ShareUserInfo,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text(
                text = info.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                ShareStat(
                    label = stringResource(Res.string.share_user_points, info.coinCount),
                    modifier = Modifier.weight(1f),
                )
                ShareStat(
                    label = stringResource(Res.string.share_user_level, info.level),
                    modifier = Modifier.weight(1f),
                )
                ShareStat(
                    label = stringResource(Res.string.share_user_rank, info.rank.ifBlank { "-" }),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ShareStat(
    label: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** 分享文章行：作者 / 时间 / 标题 / 审核状态 / 删除。 */
@Composable
private fun ShareArticleRow(
    article: ArticleItem,
    editable: Boolean,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        onClick = onClick,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = article.author.take(1).ifBlank { "?" },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(Res.string.share_article_by, article.author.ifBlank { "-" }),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = article.time,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (article.chapterName.isNotBlank()) {
                    Text(
                        text = article.chapterName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                if (editable) {
                    StatusChip(status = article.shareStatus())
                }
                Spacer(modifier = Modifier.weight(1f))
                if (editable) {
                    IconButton(onClick = onDeleteClick, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = stringResource(Res.string.share_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: ShareStatus) {
    val (label, container, content) =
        when (status) {
            ShareStatus.PUBLIC ->
                Triple(
                    stringResource(Res.string.share_status_public),
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer,
                )
            ShareStatus.PENDING ->
                Triple(
                    stringResource(Res.string.share_status_pending),
                    MaterialTheme.colorScheme.tertiaryContainer,
                    MaterialTheme.colorScheme.onTertiaryContainer,
                )
            ShareStatus.SELF_VISIBLE ->
                Triple(
                    stringResource(Res.string.share_status_self_visible),
                    MaterialTheme.colorScheme.errorContainer,
                    MaterialTheme.colorScheme.onErrorContainer,
                )
        }
    Box(
        modifier =
            Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(container)
                .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = content,
        )
    }
}

/** 投稿对话框：标题 + 链接校验，提交中禁用按钮。 */
@Composable
private fun AddArticleDialog(
    state: PublishUiState,
    onIntent: (PublishIntent) -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            if (!state.isSubmitting) onIntent(PublishIntent.DismissAddDialog)
        },
        title = { Text(stringResource(Res.string.share_add_dialog_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = state.draftTitle,
                    onValueChange = { onIntent(PublishIntent.DraftTitleChanged(it)) },
                    label = { Text(stringResource(Res.string.share_input_title)) },
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = state.draftLink,
                    onValueChange = { onIntent(PublishIntent.DraftLinkChanged(it)) },
                    label = { Text(stringResource(Res.string.share_input_link)) },
                    singleLine = true,
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(Res.string.share_submit_hint),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (state.isSubmitting) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(Res.string.share_confirm),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onIntent(PublishIntent.SubmitArticle) },
                enabled = !state.isSubmitting,
            ) {
                Text(stringResource(Res.string.share_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { onIntent(PublishIntent.DismissAddDialog) },
                enabled = !state.isSubmitting,
            ) {
                Text(stringResource(Res.string.share_cancel))
            }
        },
    )
}
