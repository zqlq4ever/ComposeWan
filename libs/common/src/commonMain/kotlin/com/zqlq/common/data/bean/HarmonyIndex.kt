package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable

/** 2024-5-26 鸿蒙专栏首页：常用链接 / 开源项目 / 常用工具。 */
@Serializable
data class HarmonyIndex(
    val links: HarmonySection? = null,
    val open_sources: HarmonySection? = null,
    val tools: HarmonySection? = null,
)

@Serializable
data class HarmonySection(
    val articleList: List<ArticleItem>? = null,
    val name: String? = null,
    val chapterName: String? = null,
)
