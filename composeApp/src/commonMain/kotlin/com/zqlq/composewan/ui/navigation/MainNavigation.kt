package com.zqlq.composewan.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.zqlq.composewan.ui.about.screens.AboutScreen
import com.zqlq.composewan.ui.account.model.AccountSource
import com.zqlq.composewan.ui.account.screens.AccountScreen
import com.zqlq.composewan.ui.common.UnreadBadgeStore
import com.zqlq.composewan.ui.components.UnreadBadge
import com.zqlq.composewan.ui.feed.screens.ArticleFeedScreen
import com.zqlq.composewan.ui.feed.screens.FeedHubScreen
import com.zqlq.composewan.ui.collect.screens.CollectScreen
import com.zqlq.composewan.ui.home.screens.HomeScreen
import com.zqlq.composewan.ui.hot.screens.HotScreen
import com.zqlq.composewan.ui.login.screens.LoginScreen
import com.zqlq.composewan.ui.login.screens.RegisterScreen
import com.zqlq.composewan.ui.mine.screens.MineScreen
import com.zqlq.composewan.ui.publish.model.SharePageArgs
import com.zqlq.composewan.ui.publish.model.SharePageMode
import com.zqlq.composewan.ui.publish.screens.PublishScreen
import com.zqlq.composewan.ui.search.screens.SearchScreen
import com.zqlq.composewan.ui.settings.screens.AccountSettingsScreen
import com.zqlq.composewan.ui.settings.screens.LanguageSettingsScreen
import com.zqlq.composewan.ui.settings.screens.SettingsScreen
import com.zqlq.composewan.ui.settings.screens.ThemeSettingsScreen
import com.zqlq.composewan.ui.system.screens.SystemDetailScreen
import com.zqlq.composewan.ui.system.screens.SystemScreen
import com.zqlq.composewan.ui.webview.screens.WebViewScreen
import com.zqlq.composewan.resources.nav_home
import com.zqlq.composewan.resources.nav_hot
import com.zqlq.composewan.resources.nav_mine
import com.zqlq.composewan.resources.nav_system
import com.zqlq.composewan.resources.Res

/**
 * 底栏导航项
 */
private data class TabItem(
    val key: TopLevelTab,
    val labelResId: StringResource,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * 主导航：Navigation3 多 back stack + 底栏
 */
@Composable
fun MainNavigation() {
    val topLevelBackStack = remember { TopLevelBackStack<NavKey>(HomeTab) }
    val currentKey = topLevelBackStack.backStack.lastOrNull()
    val showBottomBar = currentKey is TopLevelTab
    val unreadCount by UnreadBadgeStore.count.collectAsStateWithLifecycle()

    val tabItems =
        listOf(
            TabItem(HomeTab, Res.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
            TabItem(HotTab, Res.string.nav_hot, Icons.Filled.Whatshot, Icons.Outlined.Whatshot),
            TabItem(SystemTab, Res.string.nav_system, Icons.Filled.Category, Icons.Outlined.Category),
            TabItem(MineTab, Res.string.nav_mine, Icons.Filled.Person, Icons.Outlined.Person),
        )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        // 状态栏交给各页自己处理，避免二级页 TopAppBar 再垫一层
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabItems.forEach { item ->
                        val selected = item.key == topLevelBackStack.topLevelKey
                        NavigationBarItem(
                            icon = {
                                Box {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelResId),
                                    )
                                    // 未读消息红点挂在「我的」Tab 上，全局共享数值
                                    if (item.key == MineTab && unreadCount > 0) {
                                        UnreadBadge(
                                            count = unreadCount,
                                            modifier =
                                                Modifier
                                                    .align(androidx.compose.ui.Alignment.TopEnd)
                                                    .offset(x = 10.dp, y = (-6).dp),
                                        )
                                    }
                                }
                            },
                            label = { Text(stringResource(item.labelResId)) },
                            selected = selected,
                            onClick = { topLevelBackStack.addTopLevel(item.key) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavDisplay(
            backStack = topLevelBackStack.backStack,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(bottom = padding.calculateBottomPadding()),
            onBack = { topLevelBackStack.removeLast() },
            entryDecorators =
                listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    rememberResumedInteractionNavEntryDecorator(),
                ),
            entryProvider =
                entryProvider {
                    entry<HomeTab> {
                        HomeScreen(
                            modifier = Modifier.statusBarsPadding(),
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                            onNavigateToSearch = { topLevelBackStack.add(SearchKey()) },
                        )
                    }
                    entry<HotTab> {
                        HotScreen(
                            modifier = Modifier.statusBarsPadding(),
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                            onNavigateToSearch = { query -> topLevelBackStack.add(SearchKey(query)) },
                            onNavigateToFeedHub = { topLevelBackStack.add(FeedHubKey) },
                        )
                    }
                    entry<SystemTab> {
                        SystemScreen(
                            modifier = Modifier.statusBarsPadding(),
                            onNavigateToSystemDetail = { categoryName, children ->
                                topLevelBackStack.add(SystemDetailKey(categoryName, children))
                            },
                        )
                    }
                    entry<MineTab> {
                        MineScreen(
                            modifier = Modifier.statusBarsPadding(),
                            onAboutClick = { topLevelBackStack.add(AboutKey) },
                            onCollectClick = { topLevelBackStack.add(CollectKey) },
                            onLoginClick = { topLevelBackStack.add(LoginKey) },
                            onSettingsClick = { topLevelBackStack.add(SettingsKey) },
                            onCoinClick = { topLevelBackStack.add(AccountKey(AccountSource.COIN)) },
                            onMessageClick = { topLevelBackStack.add(AccountKey(AccountSource.MESSAGE)) },
                            onShareClick = {
                                topLevelBackStack.add(
                                    ShareKey(SharePageArgs(mode = SharePageMode.MY_SHARES)),
                                )
                            },
                        )
                    }
                    entry<SearchKey> { key ->
                        SearchScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                            initialQuery = key.query,
                        )
                    }
                    entry<LoginKey> {
                        LoginScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToRegister = { topLevelBackStack.add(RegisterKey) },
                            onLoginSuccess = { topLevelBackStack.removeLast() },
                        )
                    }
                    entry<RegisterKey> {
                        RegisterScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onRegisterSuccess = { topLevelBackStack.removeLast() },
                        )
                    }
                    entry<CollectKey> {
                        CollectScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                        )
                    }
                    entry<AboutKey> {
                        AboutScreen(onBack = { topLevelBackStack.removeLast() })
                    }
                    entry<SettingsKey> {
                        SettingsScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onLanguageClick = { topLevelBackStack.add(LanguageSettingsKey) },
                            onThemeClick = { topLevelBackStack.add(ThemeSettingsKey) },
                            onAccountClick = { topLevelBackStack.add(AccountSettingsKey) },
                        )
                    }
                    entry<LanguageSettingsKey> {
                        LanguageSettingsScreen(
                            onBack = { topLevelBackStack.removeLast() },
                        )
                    }
                    entry<ThemeSettingsKey> {
                        ThemeSettingsScreen(
                            onBack = { topLevelBackStack.removeLast() },
                        )
                    }
                    entry<AccountSettingsKey> {
                        AccountSettingsScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToLogin = { topLevelBackStack.add(LoginKey) },
                        )
                    }
                    entry<WebViewKey> { key ->
                        WebViewScreen(
                            url = key.url,
                            onBack = { topLevelBackStack.removeLast() },
                        )
                    }
                    entry<SystemDetailKey> { key ->
                        SystemDetailScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                            categoryName = key.categoryName,
                            children = key.children,
                        )
                    }
                    entry<FeedHubKey> {
                        FeedHubScreen(
                            onBack = { topLevelBackStack.removeLast() },
                            onOpenFeed = { source -> topLevelBackStack.add(ArticleFeedKey(source)) },
                        )
                    }
                    entry<ArticleFeedKey> { key ->
                        ArticleFeedScreen(
                            source = key.source,
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                            onNavigateToUserShare = { userId, userName ->
                                topLevelBackStack.add(
                                    ShareKey(
                                        SharePageArgs(
                                            mode = SharePageMode.USER_SHARES,
                                            userId = userId,
                                            userName = userName,
                                        ),
                                    ),
                                )
                            },
                        )
                    }
                    entry<AccountKey> { key ->
                        AccountScreen(
                            source = key.source,
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                        )
                    }
                    entry<ShareKey> { key ->
                        PublishScreen(
                            args = key.args,
                            onBack = { topLevelBackStack.removeLast() },
                            onNavigateToWebView = { url -> topLevelBackStack.add(WebViewKey(url)) },
                            onNavigateToLogin = { topLevelBackStack.add(LoginKey) },
                        )
                    }
                },
        )
    }
}
