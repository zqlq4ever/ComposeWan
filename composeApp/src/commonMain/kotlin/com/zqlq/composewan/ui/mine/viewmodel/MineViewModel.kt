package com.zqlq.composewan.ui.mine.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zqlq.common.utils.session.UserSession
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.please_login
import com.zqlq.composewan.ui.common.UnreadBadgeStore
import com.zqlq.composewan.ui.common.toLoadError
import com.zqlq.composewan.ui.mine.usecase.MineUseCase
import com.zqlq.composewan.ui.mine.viewmodel.contract.MineEvent
import com.zqlq.composewan.ui.mine.viewmodel.contract.MineIntent
import com.zqlq.composewan.ui.mine.viewmodel.contract.MineUiState
import com.zqlq.network.ApiException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 「我的」页 ViewModel。
 *
 * 登录态由 [UserSession] 驱动：登录成功后自动拉取积分和未读数，退出登录立即清空。
 * 未读数只用 count_unread 轮询，绝不访问 unread_list（会把消息全标记已读）。
 */
class MineViewModel(
    private val useCase: MineUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MineUiState(isLoggedIn = UserSession.isLoggedIn()))
    val uiState: StateFlow<MineUiState> = _uiState.asStateFlow()

    private val _events = Channel<MineEvent>(Channel.BUFFERED)
    val events: Flow<MineEvent> = _events.receiveAsFlow()

    private var loadJob: Job? = null

    init {
        // 登录 / 退出登录时自动刷新，避免从登录页返回后卡片仍是空的
        viewModelScope.launch {
            UserSession.isLoggedInFlow.collect { loggedIn ->
                if (loggedIn) {
                    refresh()
                } else {
                    reset()
                }
            }
        }
    }

    fun handleIntent(intent: MineIntent) {
        when (intent) {
            MineIntent.Refresh -> if (UserSession.isLoggedIn()) refresh()
            MineIntent.CoinCardClick ->
                viewModelScope.launch {
                    _events.send(
                        if (UserSession.isLoggedIn()) MineEvent.NavigateToCoin else MineEvent.NavigateToLogin,
                    )
                }
            MineIntent.MessageClick ->
                viewModelScope.launch {
                    _events.send(
                        if (UserSession.isLoggedIn()) MineEvent.NavigateToMessage else MineEvent.NavigateToLogin,
                    )
                }
            MineIntent.LoginClick ->
                viewModelScope.launch { _events.send(MineEvent.NavigateToLogin) }
        }
    }

    private fun refresh() {
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isLoggedIn = true, isLoading = true, coinError = null) }
                val snapshot = useCase.load()

                // 登录失效：清本地登录态与全局红点，提示重新登录
                val authFailure =
                    listOf(snapshot.center.exceptionOrNull(), snapshot.unreadCount.exceptionOrNull())
                        .firstOrNull { it is ApiException && it.isNotLoggedIn }
                if (authFailure != null) {
                    UserSession.clear()
                    UnreadBadgeStore.clear()
                    reset()
                    _events.send(MineEvent.ShowMessageRes(Res.string.please_login))
                    return@launch
                }

                val center = snapshot.center.getOrNull()
                val unread = snapshot.unreadCount.getOrDefault(0)
                UnreadBadgeStore.set(unread)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        coinInfo = center?.let { data -> useCase.toCard(data) },
                        unreadCount = unread,
                        coinError =
                            if (center == null) {
                                snapshot.center.exceptionOrNull()?.toLoadError()
                            } else {
                                null
                            },
                    )
                }
            }
    }

    private fun reset() {
        loadJob?.cancel()
        UnreadBadgeStore.clear()
        _uiState.value =
            MineUiState(
                isLoggedIn = false,
                coinInfo = null,
                unreadCount = 0,
            )
    }
}
