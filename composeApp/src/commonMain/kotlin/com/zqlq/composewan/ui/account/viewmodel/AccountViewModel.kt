package com.zqlq.composewan.ui.account.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zqlq.common.utils.session.UserSession
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.account_marked_read
import com.zqlq.composewan.resources.please_login
import com.zqlq.composewan.ui.account.model.AccountSource
import com.zqlq.composewan.ui.account.model.AccountTab
import com.zqlq.composewan.ui.account.model.consumesUnread
import com.zqlq.composewan.ui.account.model.requiresLogin
import com.zqlq.composewan.ui.account.model.tabs
import com.zqlq.composewan.ui.account.usecase.AccountUseCase
import com.zqlq.composewan.ui.account.viewmodel.contract.AccountEvent
import com.zqlq.composewan.ui.account.viewmodel.contract.AccountIntent
import com.zqlq.composewan.ui.account.viewmodel.contract.AccountUiState
import com.zqlq.composewan.ui.common.UnreadBadgeStore
import com.zqlq.composewan.ui.common.toLoadError
import com.zqlq.network.ApiException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 所有玩 Android 后期分页接口的起始页码。 */
private const val FIRST_PAGE = 1

/** 未登录时需要登录的 Tab 不发起请求，界面显示引导文案。 */
const val LOGIN_REQUIRED_MARKER = "login_required"

/**
 * 积分中心 / 消息中心共用的分页 ViewModel。
 *
 * 关键约束：未读消息列表（[AccountTab.MESSAGE_UNREAD]）一旦访问，服务端会把该用户
 * 全部消息标记为已读，因此：
 * - 只有用户主动切到「未读」Tab 或主动刷新时才请求；
 * - 请求成功后立即清零全局红点并提示用户；
 * - 红点数量始终由 count_unread 提供，不用此接口轮询。
 */
class AccountViewModel(
    private val source: AccountSource,
    private val useCase: AccountUseCase,
) : ViewModel() {
    private val initialTab = source.tabs.first()

    private val _uiState =
        MutableStateFlow(
            AccountUiState(
                source = source,
                tabs = source.tabs,
                selectedTab = initialTab,
            ),
        )
    val uiState: StateFlow<AccountUiState> = _uiState.asStateFlow()

    private val _events = Channel<AccountEvent>(Channel.BUFFERED)
    val events: Flow<AccountEvent> = _events.receiveAsFlow()

    private var nextPage = FIRST_PAGE
    private var loadJob: Job? = null
    private var unreadConsumed = false

    init {
        load()
    }

    fun handleIntent(intent: AccountIntent) {
        when (intent) {
            AccountIntent.Retry -> {
                val tab = _uiState.value.selectedTab
                if (!tab.canLoad()) {
                    viewModelScope.launch { _events.send(AccountEvent.ShowMessageRes(Res.string.please_login)) }
                } else {
                    load()
                }
            }
            AccountIntent.Refresh -> refresh()
            AccountIntent.LoadMore -> loadMore()
            is AccountIntent.SelectTab -> selectTab(intent.tab)
            is AccountIntent.ItemClick -> onItemClick(intent.url)
        }
    }

    private fun load() {
        val tab = _uiState.value.selectedTab
        if (!tab.canLoad()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    items = emptyList(),
                    hasMore = false,
                    error = LOGIN_REQUIRED_MARKER,
                )
            }
            return
        }
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null) }
                try {
                    val page = useCase.load(tab, FIRST_PAGE)
                    nextPage = FIRST_PAGE + 1
                    _uiState.update {
                        it.copy(
                            items = page.items,
                            isLoading = false,
                            hasMore = !page.over,
                            error = null,
                        )
                    }
                    onUnreadLoaded(tab)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    applyError(e)
                }
            }
    }

    private fun refresh() {
        val tab = _uiState.value.selectedTab
        if (!tab.canLoad()) {
            load()
            return
        }
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isRefreshing = true, error = null) }
                try {
                    val page = useCase.load(tab, FIRST_PAGE)
                    nextPage = FIRST_PAGE + 1
                    _uiState.update {
                        it.copy(
                            items = page.items,
                            isRefreshing = false,
                            hasMore = !page.over,
                            error = null,
                        )
                    }
                    onUnreadLoaded(tab)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isRefreshing = false) }
                    _events.send(e.toMessageEvent())
                }
            }
    }

    private fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore || state.error != null) return
        val tab = state.selectedTab
        if (!tab.canLoad()) return
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isLoadingMore = true) }
                try {
                    val page = useCase.load(tab, nextPage)
                    nextPage += 1
                    _uiState.update {
                        it.copy(
                            items = it.items + page.items,
                            isLoadingMore = false,
                            hasMore = !page.over,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isLoadingMore = false) }
                    _events.send(e.toMessageEvent())
                }
            }
    }

    private fun selectTab(tab: AccountTab) {
        if (_uiState.value.selectedTab == tab) return
        loadJob?.cancel()
        nextPage = FIRST_PAGE
        _uiState.update {
            it.copy(
                selectedTab = tab,
                items = emptyList(),
                hasMore = true,
                isLoading = false,
                isLoadingMore = false,
                error = null,
            )
        }
        load()
    }

    private fun onItemClick(url: String) {
        if (url.isBlank()) return
        viewModelScope.launch { _events.send(AccountEvent.NavigateToWebView(url)) }
    }

    /** 未读列表请求成功 = 消息已被全部标记已读，清零红点并只在首次提示。 */
    private suspend fun onUnreadLoaded(tab: AccountTab) {
        if (!tab.consumesUnread) return
        UnreadBadgeStore.clear()
        if (!unreadConsumed) {
            unreadConsumed = true
            _events.send(AccountEvent.ShowMessageRes(Res.string.account_marked_read))
        }
    }

    private suspend fun applyError(e: Throwable) {
        if (e is ApiException && e.isNotLoggedIn) {
            UserSession.clear()
            UnreadBadgeStore.clear()
            _uiState.update {
                it.copy(isLoading = false, error = LOGIN_REQUIRED_MARKER, hasMore = false)
            }
            _events.send(AccountEvent.ShowMessageRes(Res.string.please_login))
        } else {
            _uiState.update { it.copy(isLoading = false, error = e.toLoadError()) }
        }
    }

    private fun AccountTab.canLoad(): Boolean = !requiresLogin || UserSession.isLoggedIn()

    private fun Throwable.toMessageEvent(): AccountEvent =
        if (this is ApiException && isNotLoggedIn) {
            AccountEvent.ShowMessageRes(Res.string.please_login)
        } else {
            AccountEvent.ShowMessage(message ?: "")
        }
}
