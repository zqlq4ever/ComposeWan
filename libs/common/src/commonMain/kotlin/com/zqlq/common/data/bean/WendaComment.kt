package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable

/** 13 问答评论列表项（按点赞数倒序，登录时本人评论置顶）。 */
@Serializable
data class WendaComment(
    val id: Int = 0,
    val content: String? = null,
    val userName: String? = null,
    val niceDate: String? = null,
    val zan: Int = 0,
)
