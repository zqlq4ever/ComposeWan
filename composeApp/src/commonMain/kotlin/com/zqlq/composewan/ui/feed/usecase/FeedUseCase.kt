package com.zqlq.composewan.ui.feed.usecase

import com.zqlq.common.data.bean.ChapterItem
import com.zqlq.composewan.data.mapper.toPage
import com.zqlq.composewan.data.mapper.toUi
import com.zqlq.composewan.data.model.ArticleItem
import com.zqlq.composewan.data.model.ArticlePage
import com.zqlq.composewan.ui.feed.model.FeedSource
import com.zqlq.composewan.ui.feed.model.FeedTab
import com.zqlq.network.WanRepository

/** 通用文章流用例：把不同来源的接口统一成 [ArticlePage]。 */
class FeedUseCase(
    private val repository: WanRepository,
) {
    /** 需要二级 Tab 的来源先拉分类。 */
    suspend fun loadChapters(source: FeedSource): List<FeedTab> =
        when (source) {
            FeedSource.PROJECT -> repository.getProjectTree()
            FeedSource.WX -> repository.getWxChapters()
            FeedSource.COURSE -> repository.getCourseChapters()
            else -> emptyList<ChapterItem>()
        }.mapNotNull { chapter ->
            chapter.name?.takeIf { it.isNotBlank() }?.let { FeedTab(chapter.id, it) }
        }

    suspend fun loadArticles(
        source: FeedSource,
        chapterId: Int?,
        page: Int,
    ): ArticlePage =
        when (source) {
            FeedSource.TOP -> repository.getTopArticles().map { it.toUi() }.asSinglePage()
            FeedSource.LATEST_PROJECT -> repository.getLatestProjects(page).toPage()
            FeedSource.PROJECT -> repository.getProjectArticles(chapterId ?: 0, page).toPage()
            FeedSource.WENDA -> repository.getWenda(page).toPage()
            FeedSource.WX -> repository.getWxArticles(chapterId ?: 0, page).toPage()
            FeedSource.COURSE -> repository.getCourseArticles(chapterId ?: 0, page).toPage()
            FeedSource.SQUARE -> repository.getSquareArticles(page).toPage()
            FeedSource.POPULAR_WENDA -> repository.getPopularWenda().map { it.toUi() }.asSinglePage()
        }

    suspend fun collect(id: Int) {
        repository.collect(id)
    }

    suspend fun uncollect(id: Int) {
        repository.uncollectOrigin(id)
    }

    private fun List<ArticleItem>.asSinglePage(): ArticlePage = ArticlePage(articles = this, over = true)
}
