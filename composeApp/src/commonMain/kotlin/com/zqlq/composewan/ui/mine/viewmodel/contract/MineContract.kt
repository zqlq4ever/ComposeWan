package com.zqlq.composewan.ui.mine.viewmodel.contract

import org.jetbrains.compose.resources.StringResource

/** 「我的」页积分卡片数据（来自 user/lg/userinfo/json）。 */
data class CoinCardUi(
    val username: String = "",
    val coinCount: Int = 0,
    val level: Int = 0,
    val rank: String = "",
)

/** 「我的」页 UI 状态。 */
data class MineUiState(
    val isLoggedIn: Boolean = false,
    val isLoading: Boolean = false,
    val coinInfo: CoinCardUi? = null,
    val unreadCount: Int = 0,
    val coinError: String? = null,
)

/** 「我的」页用户意图。 */
sealed interface MineIntent {
    /** 页面回到前台 / 下拉时重新拉取积分与未读数。 */
    data object Refresh : MineIntent

    data object CoinCardClick : MineIntent

    data object MessageClick : MineIntent

    data object LoginClick : MineIntent
}

/** 「我的」页一次性事件。 */
sealed interface MineEvent {
    data object NavigateToCoin : MineEvent

    data object NavigateToMessage : MineEvent

    data object NavigateToLogin : MineEvent

    data class ShowMessage(
        val message: String,
    ) : MineEvent

    data class ShowMessageRes(
        val resId: StringResource,
    ) : MineEvent
}
