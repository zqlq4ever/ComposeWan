package com.zqlq.composewan.ui.account.model

/** 个人中心列表的统一行模型，四个 Tab 共用一个 LazyColumn。 */
sealed interface AccountItem {
    val key: String

    /** 积分排行榜一行。 */
    data class Rank(
        val rank: String,
        val name: String,
        val coinCount: Int,
        val level: Int,
        val userId: Int,
    ) : AccountItem {
        override val key: String get() = "rank_$userId"
    }

    /** 积分明细一行。 */
    data class Record(
        val id: Int,
        val reason: String,
        val desc: String,
        val dateText: String,
        val coinCount: Int,
    ) : AccountItem {
        override val key: String get() = "record_$id"
    }

    /** 站内消息一行。 */
    data class Message(
        val id: Int,
        val fromUser: String,
        val title: String,
        val content: String,
        val niceDate: String,
        val tag: String,
        val link: String?,
        val isRead: Boolean,
    ) : AccountItem {
        override val key: String get() = "message_$id"
    }
}

/** 一页结果。 */
data class AccountPage(
    val items: List<AccountItem>,
    val over: Boolean,
)
