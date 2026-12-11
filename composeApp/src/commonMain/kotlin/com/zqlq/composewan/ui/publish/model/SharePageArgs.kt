package com.zqlq.composewan.ui.publish.model

import kotlinx.serialization.Serializable

/**
 * 「分享文章」页面的来源模式。
 *
 * 我的分享与分享人主页共用一套列表 / 分页 / 错误重试逻辑，差异全部收敛在这里：
 * - [MY_SHARES]：10.3 我的分享（需登录），可投稿、可删稿，含未过审的自见文章；
 * - [USER_SHARES]：10.2 分享人主页（无需登录），只读，顶部带积分信息。
 */
@Serializable
enum class SharePageMode {
    MY_SHARES,
    USER_SHARES,
}

/** 页面参数，作为 Navigation 3 的 key 载荷与 ViewModel 入参。 */
@Serializable
data class SharePageArgs(
    val mode: SharePageMode,
    /** 分享人主页的用户 id，[SharePageMode.MY_SHARES] 时为 0。 */
    val userId: Int = 0,
    /** 分享人昵称，用于标题与头部展示。 */
    val userName: String = "",
)

/** 是否需要登录态才能加载。 */
val SharePageMode.requiresLogin: Boolean
    get() = this == SharePageMode.MY_SHARES

/** 是否展示投稿 / 删除操作。 */
val SharePageMode.canEdit: Boolean
    get() = this == SharePageMode.MY_SHARES
