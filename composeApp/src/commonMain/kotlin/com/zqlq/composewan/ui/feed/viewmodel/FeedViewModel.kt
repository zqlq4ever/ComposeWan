package com.zqlq.composewan.ui.feed.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.please_login
import com.zqlq.composewan.ui.common.toLoadError
import com.zqlq.composewan.ui.feed.model.FeedSource
import com.zqlq.composewan.ui.feed.usecase.FeedUseCase
import com.zqlq.composewan.ui.feed.viewmodel.contract.FeedEvent
import com.zqlq.composewan.ui.feed.viewmodel.contract.FeedIntent
import com.zqlq.composewan.ui.feed.viewmodel.contract.FeedUiState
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

/**
 * 通用文章流 ViewModel。
 *
 * @param source 决定调哪个接口、页码从几开始、是否分页、是否展示分类 Tab。
 */
class FeedViewModel(
    private val source: FeedSource,
    private val useCase: FeedUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FeedUiState(source = source))
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    private val _events = Channel<FeedEvent>(Channel.BUFFERED)
    val events: Flow<FeedEvent> = _events.receiveAsFlow()

    private var nextPage = source.firstPage
    private var loadJob: Job? = null

    init {
        load(resetTabs = true)
    }

    fun handleIntent(intent: FeedIntent) {
        when (intent) {
            FeedIntent.Retry -> load(resetTabs = _uiState.value.tabs.isEmpty())
            FeedIntent.Refresh -> refresh()
            FeedIntent.LoadMore -> loadMore()
            is FeedIntent.SelectTab -> selectTab(intent.tabId)
            is FeedIntent.ArticleClick -> onArticleClick(intent.url)
            is FeedIntent.CollectClick -> onCollectClick(intent.articleId, intent.isCollect)
            is FeedIntent.AuthorClick -> onAuthorClick(intent.userId, intent.userName)
        }
    }

    /**
     * 首屏 / 重试 / 切换 Tab。
     * @param resetTabs 是否重新拉取分类列表（切 Tab 时复用已有分类，避免重复请求）。
     */
    private fun load(resetTabs: Boolean) {
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isLoading = true, error = null) }
                try {
                    val tabs =
                        if (resetTabs && source.hasChapters) {
                            useCase.loadChapters(source)
                        } else {
                            _uiState.value.tabs
                        }
                    val selectedTabId =
                        if (resetTabs) tabs.firstOrNull()?.id else _uiState.value.selectedTabId
                    val page = useCase.loadArticles(source, selectedTabId, source.firstPage)
                    nextPage = source.firstPage + 1
                    _uiState.update {
                        it.copy(
                            tabs = tabs,
                            selectedTabId = selectedTabId,
                            articles = page.articles,
                            isLoading = false,
                            hasMore = source.isPaged && !page.over,
                            error = null,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isLoading = false, error = e.toLoadError()) }
                }
            }
    }

    private fun refresh() {
        loadJob?.cancel()
        loadJob =
            viewModelScope.launch {
                _uiState.update { it.copy(isRefreshing = true, error = null) }
                try {
                    val page =
                        useCase.loadArticles(source, _uiState.value.selectedTabId, source.firstPage)
                    nextPage = source.firstPage + 1
                    _uiState.update {
                        it.copy(
                            articles = page.articles,
                            isRefreshing = false,
                            hasMore = source.isPaged && !page.over,
                            error = null,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    _uiState.update { it.copy(isRefreshing = false, error = e.toLoadError()) }
                }
            }
    }

    private fun loadMore() {
        if (!source.isPaged) return
        val current = _uiState.value
        if (current.isLoading || current.isLoadingMore || !current.hasMore) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            try {
                val page = useCase.loadArticles(source, current.selectedTabId, nextPage)
                nextPage += 1
                _uiState.update {
                    it.copy(
                        articles = it.articles + page.articles,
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

    private fun selectTab(tabId: Int) {
        if (_uiState.value.selectedTabId == tabId) return
        _uiState.update {
            it.copy(selectedTabId = tabId, articles = emptyList(), hasMore = true)
        }
        load(resetTabs = false)
    }

    private fun onArticleClick(url: String) {
        viewModelScope.launch { _events.send(FeedEvent.NavigateToWebView(url)) }
    }

    /** 分享人 id 为 0 时（部分来源不返回 userId）不跳转，避免打开空主页。 */
    private fun onAuthorClick(
        userId: Int,
        userName: String,
    ) {
        if (userId <= 0) return
        viewModelScope.launch { _events.send(FeedEvent.NavigateToUserShare(userId, userName)) }
    }

    private fun onCollectClick(
        articleId: Int,
        isCollect: Boolean,
    ) {
        viewModelScope.launch {
            runCatching {
                if (isCollect) useCase.uncollect(articleId) else useCase.collect(articleId)
            }.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        articles =
                            state.articles.map { article ->
                                if (article.id == articleId) article.copy(isCollect = !isCollect) else article
                            },
                    )
                }
            }.onFailure { e ->
                _events.send(e.toMessageEvent())
            }
        }
    }

    private fun Throwable.toMessageEvent(): FeedEvent =
        if (this is ApiException && isNotLoggedIn) {
            FeedEvent.ShowMessageRes(Res.string.please_login)
        } else {
            FeedEvent.ShowMessage(message ?: "")
        }
}
