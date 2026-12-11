package com.zqlq.composewan.ui.feed.viewmodel.contract

import com.zqlq.composewan.data.model.ArticleItem
import com.zqlq.composewan.ui.feed.model.FeedSource
import com.zqlq.composewan.ui.feed.model.FeedTab
import org.jetbrains.compose.resources.StringResource

/** 通用文章流 UI 状态。 */
data class FeedUiState(
    val source: FeedSource,
    val tabs: List<FeedTab> = emptyList(),
    val selectedTabId: Int? = null,
    val articles: List<ArticleItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
)

/** 通用文章流用户意图。 */
sealed interface FeedIntent {
    data object Retry : FeedIntent

    data object Refresh : FeedIntent

    data object LoadMore : FeedIntent

    data class SelectTab(
        val tabId: Int,
    ) : FeedIntent

    data class ArticleClick(
        val url: String,
    ) : FeedIntent

    data class CollectClick(
        val articleId: Int,
        val isCollect: Boolean,
    ) : FeedIntent

    /** 点击作者昵称（仅广场来源启用），跳到该分享人的主页。 */
    data class AuthorClick(
        val userId: Int,
        val userName: String,
    ) : FeedIntent
}

/** 通用文章流一次性事件。 */
sealed interface FeedEvent {
    data class NavigateToWebView(
        val url: String,
    ) : FeedEvent

    /** 跳到分享人主页（userId 来自广场文章的 shareUserId）。 */
    data class NavigateToUserShare(
        val userId: Int,
        val userName: String,
    ) : FeedEvent

    data class ShowMessage(
        val message: String,
    ) : FeedEvent

    data class ShowMessageRes(
        val resId: StringResource,
    ) : FeedEvent
}
