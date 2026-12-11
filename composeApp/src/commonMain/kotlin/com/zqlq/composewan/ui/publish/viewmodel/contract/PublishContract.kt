package com.zqlq.composewan.ui.publish.viewmodel.contract

import com.zqlq.composewan.data.model.ArticleItem
import com.zqlq.composewan.ui.publish.model.SharePageArgs
import com.zqlq.composewan.ui.publish.model.ShareUserInfo
import org.jetbrains.compose.resources.StringResource

/** 我的分享 / 分享人主页 UI 状态。 */
data class PublishUiState(
    val args: SharePageArgs,
    val isLoggedIn: Boolean = false,
    val userInfo: ShareUserInfo? = null,
    val articles: List<ArticleItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
    // 投稿对话框
    val showAddDialog: Boolean = false,
    val draftTitle: String = "",
    val draftLink: String = "",
    val isSubmitting: Boolean = false,
    // 删除确认（null 表示不展示）
    val pendingDelete: ArticleItem? = null,
    val isDeleting: Boolean = false,
)

/** 我的分享 / 分享人主页用户意图。 */
sealed interface PublishIntent {
    data object Retry : PublishIntent

    data object Refresh : PublishIntent

    data object LoadMore : PublishIntent

    data object LoginClick : PublishIntent

    data class ArticleClick(
        val url: String,
    ) : PublishIntent

    data object OpenAddDialog : PublishIntent

    data object DismissAddDialog : PublishIntent

    data class DraftTitleChanged(
        val value: String,
    ) : PublishIntent

    data class DraftLinkChanged(
        val value: String,
    ) : PublishIntent

    data object SubmitArticle : PublishIntent

    data class RequestDelete(
        val article: ArticleItem,
    ) : PublishIntent

    data object DismissDelete : PublishIntent

    data object ConfirmDelete : PublishIntent
}

/** 我的分享 / 分享人主页一次性事件。 */
sealed interface PublishEvent {
    data class NavigateToWebView(
        val url: String,
    ) : PublishEvent

    data object NavigateToLogin : PublishEvent

    data class ShowMessage(
        val message: String,
    ) : PublishEvent

    data class ShowMessageRes(
        val resId: StringResource,
    ) : PublishEvent
}
