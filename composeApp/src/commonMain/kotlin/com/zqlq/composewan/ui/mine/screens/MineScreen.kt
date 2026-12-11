package com.zqlq.composewan.ui.mine.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import com.zqlq.common.utils.session.UserSession
import com.zqlq.compose.components.ConfirmPop
import com.zqlq.compose.utils.toast.ToastManager
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.action_close
import com.zqlq.composewan.resources.cd_arrow
import com.zqlq.composewan.resources.cd_avatar
import com.zqlq.composewan.resources.cd_avatar_preview
import com.zqlq.composewan.resources.cd_background
import com.zqlq.composewan.resources.mine_coin_card_title
import com.zqlq.composewan.resources.mine_coin_error
import com.zqlq.composewan.resources.mine_coin_go_login
import com.zqlq.composewan.resources.mine_coin_level
import com.zqlq.composewan.resources.mine_coin_loading
import com.zqlq.composewan.resources.mine_coin_login_hint
import com.zqlq.composewan.resources.mine_coin_points
import com.zqlq.composewan.resources.mine_coin_rank
import com.zqlq.composewan.resources.mine_menu_about
import com.zqlq.composewan.resources.mine_menu_coin
import com.zqlq.composewan.resources.mine_menu_collect
import com.zqlq.composewan.resources.mine_menu_message
import com.zqlq.composewan.resources.mine_menu_settings
import com.zqlq.composewan.resources.mine_menu_share
import com.zqlq.composewan.resources.mine_menu_update
import com.zqlq.composewan.resources.not_logged_in
import com.zqlq.composewan.resources.update_dialog_cancel
import com.zqlq.composewan.resources.update_dialog_confirm
import com.zqlq.composewan.resources.update_dialog_message
import com.zqlq.composewan.resources.update_dialog_title
import com.zqlq.composewan.resources.update_started
import com.zqlq.composewan.ui.components.UnreadBadge
import com.zqlq.composewan.ui.mine.viewmodel.MineViewModel
import com.zqlq.composewan.ui.mine.viewmodel.contract.MineEvent
import com.zqlq.composewan.ui.mine.viewmodel.contract.MineIntent
import com.zqlq.composewan.ui.mine.viewmodel.contract.MineUiState
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val bgUrl1 = "https://picsum.photos/400/300"
private val bgUrl2 = "https://bing.biturl.top/?resolution=1920&format=image&index=random"
private val avatarUrl2 = "https://api.eyabc.cn/api/picture/mc"

/**
 * 我的屏幕：用户信息、积分卡片、功能菜单（消息中心带未读红点）。
 */
@Composable
fun MineScreen(
    modifier: Modifier = Modifier,
    onAboutClick: () -> Unit = {},
    onCollectClick: () -> Unit = {},
    onLoginClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onCoinClick: () -> Unit = {},
    onMessageClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    viewModel: MineViewModel = koinViewModel(),
) {
    var showUpdateDialog by remember { mutableStateOf(false) }
    var showAvatarPreview by remember { mutableStateOf(false) }
    val updateStarted = stringResource(Res.string.update_started)
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val username by UserSession.usernameFlow.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                MineEvent.NavigateToCoin -> onCoinClick()
                MineEvent.NavigateToMessage -> onMessageClick()
                MineEvent.NavigateToLogin -> onLoginClick()
                is MineEvent.ShowMessage -> if (event.message.isNotBlank()) ToastManager.show(event.message)
                is MineEvent.ShowMessageRes -> ToastManager.show(event.resId)
            }
        }
    }

    // 从消息中心 / 积分中心返回时刷新，保证红点数量最新
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) viewModel.handleIntent(MineIntent.Refresh)
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HeaderSection(
                isLoggedIn = state.isLoggedIn,
                displayName =
                    if (state.isLoggedIn) {
                        state.coinInfo?.username?.takeIf { it.isNotBlank() } ?: username
                    } else {
                        stringResource(Res.string.not_logged_in)
                    },
                onAvatarClick = { showAvatarPreview = true },
                onUsernameClick = { if (!state.isLoggedIn) onLoginClick() },
            )

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .verticalScroll(rememberScrollState()),
            ) {
                CoinCard(
                    state = state,
                    onLoginClick = { viewModel.handleIntent(MineIntent.LoginClick) },
                    onCardClick = { viewModel.handleIntent(MineIntent.CoinCardClick) },
                    onRetry = { viewModel.handleIntent(MineIntent.Refresh) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )

                MenuList(
                    unreadCount = state.unreadCount,
                    onAboutClick = onAboutClick,
                    onCheckUpdateClick = { showUpdateDialog = true },
                    onCollectClick = onCollectClick,
                    onCoinClick = { viewModel.handleIntent(MineIntent.CoinCardClick) },
                    onMessageClick = { viewModel.handleIntent(MineIntent.MessageClick) },
                    onSettingsClick = onSettingsClick,
                    onShareClick = onShareClick,
                )
            }
        }

        if (showUpdateDialog) {
            ConfirmPop(
                title = stringResource(Res.string.update_dialog_title),
                message = stringResource(Res.string.update_dialog_message),
                confirmText = stringResource(Res.string.update_dialog_confirm),
                cancelText = stringResource(Res.string.update_dialog_cancel),
                onConfirm = {
                    showUpdateDialog = false
                    ToastManager.show(updateStarted)
                },
                onCancel = { showUpdateDialog = false },
                onDismiss = { showUpdateDialog = false },
            )
        }

        if (showAvatarPreview) {
            AvatarPreview(
                imageUrl = bgUrl1,
                onDismiss = { showAvatarPreview = false },
            )
        }
    }
}

/**
 * 积分卡片：登录展示积分 / 等级 / 排名，未登录引导登录，失败可点击重试。
 */
@Composable
private fun CoinCard(
    state: MineUiState,
    onLoginClick: () -> Unit,
    onCardClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(
                    onClick =
                        when {
                            !state.isLoggedIn -> onLoginClick
                            state.coinError != null -> onRetry
                            else -> onCardClick
                        },
                ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(colorScheme.primary, colorScheme.tertiary),
                        ),
                    )
                    .padding(16.dp),
        ) {
            when {
                !state.isLoggedIn -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Stars,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(Res.string.mine_coin_login_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onLoginClick) {
                            Text(
                                text = stringResource(Res.string.mine_coin_go_login),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                state.isLoading && state.coinInfo == null -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(Res.string.mine_coin_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                        )
                    }
                }

                state.coinError != null && state.coinInfo == null -> {
                    Text(
                        text = stringResource(Res.string.mine_coin_error),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                else -> {
                    val info = state.coinInfo
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(Res.string.mine_coin_card_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.85f),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            CoinStat(
                                label = stringResource(Res.string.mine_coin_points),
                                value = info?.coinCount?.toString() ?: "-",
                                modifier = Modifier.weight(1f),
                            )
                            CoinStat(
                                label = stringResource(Res.string.mine_coin_level),
                                value = info?.level?.toString() ?: "-",
                                modifier = Modifier.weight(1f),
                            )
                            CoinStat(
                                label = stringResource(Res.string.mine_coin_rank),
                                value = info?.rank?.takeIf { it.isNotBlank() } ?: "-",
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CoinStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.8f),
        )
    }
}

/**
 * 头部区域：背景图、头像、用户名。
 */
@Composable
private fun HeaderSection(
    isLoggedIn: Boolean,
    displayName: String,
    modifier: Modifier = Modifier,
    onAvatarClick: () -> Unit = {},
    onUsernameClick: () -> Unit = {},
) {
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(1.5f),
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(bgUrl2)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .diskCachePolicy(CachePolicy.DISABLED)
                    .build(),
            contentDescription = stringResource(Res.string.cd_background),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    Color.Black.copy(alpha = 0.3f),
                                    Color.Black.copy(alpha = 0.5f),
                                ),
                        ),
                    ),
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(avatarUrl2)
                        .memoryCachePolicy(CachePolicy.ENABLED)
                        .diskCachePolicy(CachePolicy.DISABLED)
                        .build(),
                contentDescription = stringResource(Res.string.cd_avatar),
                modifier =
                    Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAvatarClick),
                contentScale = ContentScale.Crop,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = displayName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier =
                    Modifier.clickable(
                        enabled = !isLoggedIn,
                        onClick = onUsernameClick,
                    ),
            )
        }
    }
}

/**
 * 菜单列表：分组圆角卡片 + 色块图标，消息中心带未读数量角标。
 */
@Composable
private fun MenuList(
    unreadCount: Int,
    onAboutClick: () -> Unit,
    onCheckUpdateClick: () -> Unit,
    onCollectClick: () -> Unit,
    onCoinClick: () -> Unit,
    onMessageClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val contentItems =
        listOf(
            MenuItem(
                title = stringResource(Res.string.mine_menu_collect),
                type = MenuItemType.COLLECT,
                icon = Icons.Filled.FavoriteBorder,
                iconTint = colorScheme.primary,
            ),
            MenuItem(
                title = stringResource(Res.string.mine_menu_message),
                type = MenuItemType.MESSAGE,
                icon = Icons.Filled.MailOutline,
                iconTint = colorScheme.error,
                badgeCount = unreadCount,
            ),
            MenuItem(
                title = stringResource(Res.string.mine_menu_coin),
                type = MenuItemType.COIN,
                icon = Icons.Filled.Stars,
                iconTint = colorScheme.tertiary,
            ),
            MenuItem(
                title = stringResource(Res.string.mine_menu_share),
                type = MenuItemType.SHARE,
                icon = Icons.Filled.Add,
                iconTint = colorScheme.secondary,
            ),
        )
    val generalItems =
        listOf(
            MenuItem(
                title = stringResource(Res.string.mine_menu_settings),
                type = MenuItemType.SETTINGS,
                icon = Icons.Filled.Settings,
                iconTint = colorScheme.secondary,
            ),
            MenuItem(
                title = stringResource(Res.string.mine_menu_update),
                type = MenuItemType.SHOW_DIALOG,
                icon = Icons.Filled.SystemUpdate,
                iconTint = colorScheme.tertiary,
            ),
            MenuItem(
                title = stringResource(Res.string.mine_menu_about),
                type = MenuItemType.NAVIGATE,
                icon = Icons.Filled.Info,
                iconTint = colorScheme.primary,
            ),
        )

    fun onItemClick(type: MenuItemType) {
        when (type) {
            MenuItemType.TOAST -> Unit
            MenuItemType.NAVIGATE -> onAboutClick()
            MenuItemType.SHOW_DIALOG -> onCheckUpdateClick()
            MenuItemType.COLLECT -> onCollectClick()
            MenuItemType.MESSAGE -> onMessageClick()
            MenuItemType.COIN -> onCoinClick()
            MenuItemType.SETTINGS -> onSettingsClick()
            MenuItemType.SHARE -> onShareClick()
        }
    }

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
    ) {
        MineMenuSection(items = contentItems, onItemClick = ::onItemClick)
        Spacer(modifier = Modifier.height(12.dp))
        MineMenuSection(items = generalItems, onItemClick = ::onItemClick)
    }
}

/** 菜单项类型 */
enum class MenuItemType {
    TOAST,
    NAVIGATE,
    SHOW_DIALOG,
    COLLECT,
    MESSAGE,
    COIN,
    SETTINGS,
    SHARE,
}

/** 菜单项数据 */
private data class MenuItem(
    val title: String,
    val type: MenuItemType,
    val icon: ImageVector,
    val iconTint: Color,
    val badgeCount: Int = 0,
)

@Composable
private fun MineMenuSection(
    items: List<MenuItem>,
    onItemClick: (MenuItemType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            items.forEachIndexed { index, item ->
                MenuItemRow(
                    item = item,
                    onClick = { onItemClick(item.type) },
                )
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 68.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                    )
                }
            }
        }
    }
}

/** 菜单项行：色块图标 + 标题 + 未读角标 + 箭头。 */
@Composable
private fun MenuItemRow(
    item: MenuItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp)
                .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(item.iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = item.iconTint,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (item.badgeCount > 0) {
            UnreadBadge(count = item.badgeCount)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(Res.string.cd_arrow),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * 头像预览组件：支持缩放、平移、双击缩放。
 */
@Composable
private fun AvatarPreview(
    imageUrl: String,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offsetX by remember { mutableFloatStateOf(0f) }
        var offsetY by remember { mutableFloatStateOf(0f) }

        val transformState =
            rememberTransformableState { _, zoomChange, offsetChange, _ ->
                scale = (scale * zoomChange).coerceIn(1f, 4f)
                offsetX += offsetChange.x
                offsetY += offsetChange.y
            }

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1f) {
                                        scale = 1f
                                        offsetX = 0f
                                        offsetY = 0f
                                    } else {
                                        scale = 4f
                                    }
                                },
                            )
                        }.transformable(state = transformState),
            ) {
                AsyncImage(
                    model =
                        ImageRequest
                            .Builder(LocalPlatformContext.current)
                            .data(imageUrl)
                            .memoryCachePolicy(CachePolicy.ENABLED)
                            .diskCachePolicy(CachePolicy.DISABLED)
                            .build(),
                    contentDescription = stringResource(Res.string.cd_avatar_preview),
                    modifier =
                        Modifier
                            .align(Alignment.Center)
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY,
                            ),
                    contentScale = ContentScale.FillWidth,
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(Res.string.action_close),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
