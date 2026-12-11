package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable

/**
 * 通用章节 / 分类项。
 * 项目分类、公众号列表、教程列表返回的是同一套字段，未声明的字段会被
 * `ignoreUnknownKeys = true` 忽略。
 */
@Serializable
data class ChapterItem(
    val id: Int = 0,
    val name: String? = null,
    val cover: String? = null,
    val desc: String? = null,
    val author: String? = null,
    val order: Int = 0,
    val visible: Int = 0,
)
