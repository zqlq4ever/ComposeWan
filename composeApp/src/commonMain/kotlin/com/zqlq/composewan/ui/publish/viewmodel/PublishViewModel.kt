package com.zqlq.composewan.ui.publish.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zqlq.common.utils.session.UserSession
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.please_login
import com.zqlq.composewan.resources.share_delete_failed
import com.zqlq.composewan.resources.share_delete_success
import com.zqlq.composewan.resources.share_link_invalid
import com.zqlq.composewan.resources.share_link_required
import com.zqlq.composewan.resources.share_submit_failed
import com.zqlq.composewan.resources.share_submit_success
import com.zqlq.composewan.resources.share_title_required
import com.zqlq.composewan.ui.common.UnreadBadgeStore
import com.zqlq.composewan.ui.common.toLoadError
import com.zqlq.composewan.ui.publish.model.SharePageArgs
import com.zqlq.composewan.ui.publish.model.requiresLogin
import com.zqlq.composewan.ui.publish.usecase.PublishUseCase
import com.zqlq.composewan.ui.publish.viewmodel.contract.PublishEvent
import com.zqlq.composewan.ui.publish.viewmodel.contract.PublishIntent
import com.zqlq.composewan.ui.publish.viewmodel.contract.PublishUiState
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

/** 10.2 / 10.3 分享文章列表页码均从 1 开始。 */
private const val FIRST_PAGE = 1

/** 未登录时写入 error 的标记，界面转成「去登录」引导。 */
const val SHARE_LOGIN_REQUIRED_MARKER = "share_login_required"

/**
 * 我的分享 / 分享人主页共用的 ViewModel。
 *
 * - 我的分享需要登录，登录态由 [UserSession] 驱动：登录成功自动加载，退出登录立即复位；
 * - 分享人主页无需登录，直接分页加载；
 * - 投稿 / 删稿是写操作，成功后就地更新列表，遇到 -1001 统一清登录态与全局红点。
 */
class PublishViewModel(
    private val args: SharePageArgs,
    private val useCase: PublishUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PublishUiState(args = args, isLoggedIn = UserSession.isLoggedIn()))
    val uiState: StateFlow<PublishUiState> = _uiState.asStateFlow()

    private val _events = Channel<PublishEvent>(Channel.BUFFERED)
    val events: Flow<PublishEvent> = _events.receiveAsFlow()

    private var nextPage = FIRST_PAGE
    private var loadJob: Job? = null
    private var writeJob: Job? = null

    init {
        if (args.mode.requiresLogin) {
            viewModelScope.launch {
                UserSession.isLoggedInFlow.collect { loggedIn ->
                    _uiState.update { it.copy(isLoggedIn = loggedIn) }
                    if (loggedIn) load() else resetForLoggedOut()
                }
            }
        } else {
            load()
        }
    }

    fun handleIntent(intent: PublishIntent) {
        when (intent) {
            PublishIntent.Retry -> retry()
            PublishIntent.Refresh -> refresh()
            PublishIntent.LoadMore -> loadMore()
            PublishIntent.LoginClick ->
                viewModelScope.launch { _events.send(PublishEvent.NavigateToLogin) }
            is PublishIntent.ArticleClick -> openArticle(intent.url)
            PublishIntent.OpenAddDialog ->
                _uiState.update { it.copy(showAddDialog = true, draftTitle = "", draftLink = "") }
            PublishIntent.DismissAddDialog -> dismissAddDialog()
            is PublishIntent.DraftTitleChanged ->
                _uiState.update { it.copy(draftTitle = intent.value) }
            is PublishIntent.DraftLinkChanged ->
                _uiState.update { it.copy(draftLink = intent.value) }
            PublishIntent.SubmitArticle -> submit()
            is PublishIntent.RequestDelete ->
                _uiState.update { it.copy(pendingDelete = intent.article) }
            PublishIntent.DismissDelete ->
                _uiState.update { it.copy(pendingDelete = null, isDeleting = false) }
            PublishIntent.ConfirmDelete -> delete()
        }
    }

    // ---------- 列表 ----------

    private fun canLoad(): Boolean = !args.mode.requiresLogin || UserSession.isLoggedIn()

    private fun retry() {
        if (!canLoad()) {
            viewModelScope.launch { _events.send(PublishEvent.ShowMessageRes(Res.string.please_login)) }
        } else {
            load()
        }
    }

    private fun load() {
        if (!canLoad()) {
            resetForLoggedOut()
            return
        }
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null) }
                try {
                    val page = useCase.load(args, FIRST_PAGE)
                    nextPage = FIRST_PAGE + 1
                    _uiState.update {
                        it.copy(
                            articles = page.articles,
                            userInfo = page.userInfo ?: it.userInfo,
                            isLoading = false,
                            hasMore = !page.over,
                            error = null,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    applyLoadError(e)
                }
            }
    }

    private fun refresh() {
        if (!canLoad()) {
            load()
            return
        }
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isRefreshing = true, error = null) }
                try {
                    val page = useCase.load(args, FIRST_PAGE)
                    nextPage = FIRST_PAGE + 1
                    _uiState.update {
                        it.copy(
                            articles = page.articles,
                            userInfo = page.userInfo ?: it.userInfo,
                            isRefreshing = false,
                            hasMore = !page.over,
                            error = null,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isRefreshing = false) }
                    sendForError(e)
                }
            }
    }

    private fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore || state.error != null || !canLoad()) return
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isLoadingMore = true) }
                try {
                    val page = useCase.load(args, nextPage)
                    nextPage += 1
                    _uiState.update {
                        it.copy(
                            articles = it.articles + page.articles,
                            userInfo = page.userInfo ?: it.userInfo,
                            isLoadingMore = false,
                            hasMore = !page.over,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isLoadingMore = false) }
                    sendForError(e)
                }
            }
    }

    // ---------- 投稿 ----------

    private fun dismissAddDialog() {
        _uiState.update {
            it.copy(showAddDialog = false, isSubmitting = false, draftTitle = "", draftLink = "")
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val title = state.draftTitle.trim()
        val link = state.draftLink.trim()
        val invalidRes =
            when {
                title.isEmpty() -> Res.string.share_title_required
                link.isEmpty() -> Res.string.share_link_required
                !link.startsWith("http://", ignoreCase = true) &&
                    !link.startsWith("https://", ignoreCase = true) -> Res.string.share_link_invalid
                else -> null
            }
        if (invalidRes != null) {
            viewModelScope.launch { _events.send(PublishEvent.ShowMessageRes(invalidRes)) }
            return
        }
        if (!canLoad()) {
            viewModelScope.launch { _events.send(PublishEvent.ShowMessageRes(Res.string.please_login)) }
            return
        }

        writeJob?.cancel()
        writeJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isSubmitting = true) }
                try {
                    useCase.submit(title, link)
                    _uiState.update {
                        it.copy(showAddDialog = false, isSubmitting = false, draftTitle = "", draftLink = "")
                    }
                    _events.send(PublishEvent.ShowMessageRes(Res.string.share_submit_success))
                    // 新投稿可能是「审核中 / 仅自己可见」，回到第一页重新拉才能看到
                    load()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isSubmitting = false) }
                    sendForError(e, fallback = Res.string.share_submit_failed)
                }
            }
    }

    // ---------- 删稿 ----------

    private fun delete() {
        val target = _uiState.value.pendingDelete ?: return
        if (_uiState.value.isDeleting) return
        writeJob?.cancel()
        writeJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isDeleting = true) }
                try {
                    useCase.delete(target.id)
                    _uiState.update {
                        it.copy(
                            pendingDelete = null,
                            isDeleting = false,
                            articles = it.articles.filter { article -> article.id != target.id },
                        )
                    }
                    _events.send(PublishEvent.ShowMessageRes(Res.string.share_delete_success))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isDeleting = false, pendingDelete = null) }
                    sendForError(e, fallback = Res.string.share_delete_failed)
                }
            }
    }

    // ---------- 通用 ----------

    private fun openArticle(url: String) {
        if (url.isBlank()) return
        viewModelScope.launch { _events.send(PublishEvent.NavigateToWebView(url)) }
    }

    private suspend fun applyLoadError(e: Throwable) {
        if (e is ApiException && e.isNotLoggedIn) {
            onAuthExpired()
            _uiState.update {
                it.copy(isLoading = false, error = SHARE_LOGIN_REQUIRED_MARKER, hasMore = false)
            }
            _events.send(PublishEvent.ShowMessageRes(Res.string.please_login))
        } else {
            _uiState.update { it.copy(isLoading = false, error = e.toLoadError()) }
        }
    }

    /** 写操作 / 刷新失败：登录失效清态，其余用服务端文案或兜底资源提示。 */
    private suspend fun sendForError(
        e: Throwable,
        fallback: org.jetbrains.compose.resources.StringResource? = null,
    ) {
        when {
            e is ApiException && e.isNotLoggedIn -> {
                onAuthExpired()
                _events.send(PublishEvent.ShowMessageRes(Res.string.please_login))
            }
            e is ApiException && e.message.isNotBlank() ->
                _events.send(PublishEvent.ShowMessage(e.message))
            fallback != null -> _events.send(PublishEvent.ShowMessageRes(fallback))
            else -> _events.send(PublishEvent.ShowMessage(e.toLoadError()))
        }
    }

    private fun onAuthExpired() {
        UserSession.clear()
        UnreadBadgeStore.clear()
    }

    private fun resetForLoggedOut() {
        loadJob?.cancel()
        nextPage = FIRST_PAGE
        _uiState.value =
            PublishUiState(
                args = args,
                isLoggedIn = false,
                error = SHARE_LOGIN_REQUIRED_MARKER,
                hasMore = false,
            )
    }
}
