package com.zqlq.composewan.ui.account.viewmodel.contract

import com.zqlq.composewan.ui.account.model.AccountItem
import com.zqlq.composewan.ui.account.model.AccountSource
import com.zqlq.composewan.ui.account.model.AccountTab
import org.jetbrains.compose.resources.StringResource

/** 积分 / 消息中心 UI 状态。 */
data class AccountUiState(
    val source: AccountSource,
    val tabs: List<AccountTab>,
    val selectedTab: AccountTab,
    val items: List<AccountItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val error: String? = null,
)

/** 积分 / 消息中心用户意图。 */
sealed interface AccountIntent {
    data object Retry : AccountIntent

    data object Refresh : AccountIntent

    data object LoadMore : AccountIntent

    data class SelectTab(
        val tab: AccountTab,
    ) : AccountIntent

    data class ItemClick(
        val url: String,
    ) : AccountIntent
}

/** 积分 / 消息中心一次性事件。 */
sealed interface AccountEvent {
    data class NavigateToWebView(
        val url: String,
    ) : AccountEvent

    data class ShowMessage(
        val message: String,
    ) : AccountEvent

    data class ShowMessageRes(
        val resId: StringResource,
    ) : AccountEvent
}
