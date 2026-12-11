package com.zqlq.composewan.data.model

/**
 * 文章数据类
 * @param id 标识
 * @param title 标题
 * @param author 作者（作者为空时回退到分享人）
 * @param time 时间
 * @param url 链接
 * @param chapterName 分类名称
 * @param isCollect 是否收藏
 * @param shareUserId 分享人 id，广场 / 我的分享里用于跳转分享人主页
 * @param shareUser 分享人昵称
 * @param audit 审核状态：1 已通过公开，0 待审核
 * @param selfVisible 是否仅自己可见（未过审的自见文章）
 */
data class ArticleItem(
    val id: Int,
    val title: String,
    val author: String,
    val time: String,
    val url: String,
    val chapterName: String = "",
    val isCollect: Boolean = false,
    val originId: Int = -1,
    val shareUserId: Int = 0,
    val shareUser: String = "",
    val audit: Int = 0,
    val selfVisible: Int = 0,
)
