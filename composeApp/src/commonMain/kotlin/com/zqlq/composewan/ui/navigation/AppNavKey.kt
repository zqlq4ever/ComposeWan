package com.zqlq.composewan.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.zqlq.composewan.data.model.SystemChild
import com.zqlq.composewan.ui.account.model.AccountSource
import com.zqlq.composewan.ui.feed.model.FeedSource
import com.zqlq.composewan.ui.publish.model.SharePageArgs
import kotlinx.serialization.Serializable

/**
 * 底部四个 Tab
 */
sealed interface TopLevelTab : NavKey

@Serializable
data object HomeTab : TopLevelTab

@Serializable
data object HotTab : TopLevelTab

@Serializable
data object SystemTab : TopLevelTab

@Serializable
data object MineTab : TopLevelTab

@Serializable
data class SearchKey(
    val query: String = "",
) : NavKey

@Serializable
data object LoginKey : NavKey

@Serializable
data object RegisterKey : NavKey

@Serializable
data object CollectKey : NavKey

@Serializable
data object AboutKey : NavKey

@Serializable
data object SettingsKey : NavKey

@Serializable
data object LanguageSettingsKey : NavKey

@Serializable
data object ThemeSettingsKey : NavKey

@Serializable
data object AccountSettingsKey : NavKey

@Serializable
data class WebViewKey(
    val url: String,
) : NavKey

@Serializable
data class SystemDetailKey(
    val categoryName: String,
    val children: List<SystemChild>,
) : NavKey

@Serializable
data object FeedHubKey : NavKey

@Serializable
data class ArticleFeedKey(
    val source: FeedSource,
) : NavKey

/** P1 积分中心 / 消息中心，共用一个页面，由 source 决定入口。 */
@Serializable
data class AccountKey(
    val source: AccountSource,
) : NavKey

/** P1 内容产出：我的分享 / 分享人主页共用页面，由 args.mode 决定模式。 */
@Serializable
data class ShareKey(
    val args: SharePageArgs,
) : NavKey
