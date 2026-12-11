package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable

/** 3.1 导航数据：一个分类下挂多条文章。 */
@Serializable
data class NaviCategory(
    val cid: Int = 0,
    val name: String? = null,
    val articles: List<ArticleItem>? = null,
)
