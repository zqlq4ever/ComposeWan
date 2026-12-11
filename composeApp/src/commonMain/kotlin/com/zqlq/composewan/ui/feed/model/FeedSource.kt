package com.zqlq.composewan.ui.feed.model

import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.feed_title_course
import com.zqlq.composewan.resources.feed_title_latest_project
import com.zqlq.composewan.resources.feed_title_popular_wenda
import com.zqlq.composewan.resources.feed_title_project
import com.zqlq.composewan.resources.feed_title_square
import com.zqlq.composewan.resources.feed_title_top
import com.zqlq.composewan.resources.feed_title_wenda
import com.zqlq.composewan.resources.feed_title_wx
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

/**
 * 通用文章流的来源。
 *
 * 玩 Android 各列表接口的页码起始、是否分页、是否需要先拉分类列表都不一样，
 * 全部收敛到这里，避免每个新页面复制一套分页逻辑。
 */
@Serializable
enum class FeedSource(
    /** 该接口第一页的页码：项目 / 问答 / 公众号从 1 开始，其余从 0 开始。 */
    val firstPage: Int = 0,
    /** 是否需要先拉取分类列表并展示二级 Tab。 */
    val hasChapters: Boolean = false,
    /** 置顶文章和热门板块是一次性返回，不做分页。 */
    val isPaged: Boolean = true,
) {
    TOP(isPaged = false),
    LATEST_PROJECT,
    PROJECT(firstPage = 1, hasChapters = true),
    WENDA(firstPage = 1),
    WX(firstPage = 1, hasChapters = true),
    COURSE(hasChapters = true),
    SQUARE,
    POPULAR_WENDA(isPaged = false),
}

/** 二级分类 Tab（项目分类 / 公众号 / 教程）。 */
data class FeedTab(
    val id: Int,
    val name: String,
)

/** 页面标题资源。 */
val FeedSource.titleRes: StringResource
    get() =
        when (this) {
            FeedSource.TOP -> Res.string.feed_title_top
            FeedSource.LATEST_PROJECT -> Res.string.feed_title_latest_project
            FeedSource.PROJECT -> Res.string.feed_title_project
            FeedSource.WENDA -> Res.string.feed_title_wenda
            FeedSource.WX -> Res.string.feed_title_wx
            FeedSource.COURSE -> Res.string.feed_title_course
            FeedSource.SQUARE -> Res.string.feed_title_square
            FeedSource.POPULAR_WENDA -> Res.string.feed_title_popular_wenda
        }
