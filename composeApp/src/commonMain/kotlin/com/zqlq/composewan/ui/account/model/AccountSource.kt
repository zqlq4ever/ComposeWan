package com.zqlq.composewan.ui.account.model

import com.zqlq.composewan.resources.Res
import com.zqlq.composewan.resources.account_tab_rank
import com.zqlq.composewan.resources.account_tab_readed
import com.zqlq.composewan.resources.account_tab_record
import com.zqlq.composewan.resources.account_tab_unread
import com.zqlq.composewan.resources.account_title_coin
import com.zqlq.composewan.resources.account_title_message
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

/** 个人中心的两个入口：积分中心 / 消息中心。 */
@Serializable
enum class AccountSource {
    COIN,
    MESSAGE,
}

/** 两个入口各自的二级 Tab，页码统一从 1 开始。 */
enum class AccountTab {
    COIN_RANK,
    COIN_RECORD,
    MESSAGE_UNREAD,
    MESSAGE_READED,
}

val AccountSource.tabs: List<AccountTab>
    get() =
        when (this) {
            AccountSource.COIN -> listOf(AccountTab.COIN_RANK, AccountTab.COIN_RECORD)
            // 默认落在「已读」：未读列表一访问就把消息全标记已读，
            // 不能因为点开页面就悄悄清掉红点，必须由用户主动切 Tab 触发。
            AccountSource.MESSAGE -> listOf(AccountTab.MESSAGE_READED, AccountTab.MESSAGE_UNREAD)
        }

val AccountSource.titleRes: StringResource
    get() =
        when (this) {
            AccountSource.COIN -> Res.string.account_title_coin
            AccountSource.MESSAGE -> Res.string.account_title_message
        }

val AccountTab.titleRes: StringResource
    get() =
        when (this) {
            AccountTab.COIN_RANK -> Res.string.account_tab_rank
            AccountTab.COIN_RECORD -> Res.string.account_tab_record
            AccountTab.MESSAGE_UNREAD -> Res.string.account_tab_unread
            AccountTab.MESSAGE_READED -> Res.string.account_tab_readed
        }

/** 排行榜是公开接口，其余均需登录。 */
val AccountTab.requiresLogin: Boolean
    get() = this != AccountTab.COIN_RANK

/** 访问后会把该用户全部消息标记为已读，绝不能用于轮询。 */
val AccountTab.consumesUnread: Boolean
    get() = this == AccountTab.MESSAGE_UNREAD
