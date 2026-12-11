package com.zqlq.composewan.ui.publish.model

import com.zqlq.composewan.data.model.ArticleItem

/** 分享人主页头部展示的积分信息（来自 coinInfo）。 */
data class ShareUserInfo(
    val name: String,
    val coinCount: Int,
    val level: Int,
    val rank: String,
)

/** 一页分享文章。 */
data class SharePage(
    val articles: List<ArticleItem>,
    val over: Boolean,
    /** 分享人主页首屏带出的积分信息，我的分享一般为 null。 */
    val userInfo: ShareUserInfo? = null,
)

/**
 * 我的分享列表里的文章审核状态。
 *
 * 玩 Android 的广场文章：`audit == 1` 表示已通过审核、对所有人可见；
 * 未过审或 `selfVisible == 1` 的自见文章只有作者本人能在 10.3 里看到。
 */
enum class ShareStatus {
    PUBLIC,
    PENDING,
    SELF_VISIBLE,
}

fun ArticleItem.shareStatus(): ShareStatus =
    when {
        selfVisible == 1 -> ShareStatus.SELF_VISIBLE
        audit == 1 -> ShareStatus.PUBLIC
        else -> ShareStatus.PENDING
    }
