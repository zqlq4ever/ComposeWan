package com.zqlq.common.data.response

import kotlinx.serialization.Serializable

/**
 * 通用分页响应（积分排行榜 / 积分明细 / 已读消息 / 未读消息等）。
 *
 * 玩 Android 后期接口统一为从 1 开始的分页对象，字段与 [ArticleListResponse] 一致，
 * 只是 datas 的元素类型不同，故抽成泛型复用。
 */
@Serializable
data class PageResponse<T>(
    val curPage: Int = 0,
    val offset: Int = 0,
    val over: Boolean = false,
    val pageCount: Int = 0,
    val size: Int = 0,
    val total: Int = 0,
    val datas: List<T>? = null,
)
