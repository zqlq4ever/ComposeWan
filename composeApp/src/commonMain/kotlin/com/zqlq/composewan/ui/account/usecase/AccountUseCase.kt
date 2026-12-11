package com.zqlq.composewan.ui.account.usecase

import com.zqlq.common.data.bean.CoinInfo
import com.zqlq.common.data.bean.CoinRecord
import com.zqlq.common.data.bean.MessageItem
import com.zqlq.common.data.response.PageResponse
import com.zqlq.composewan.ui.account.model.AccountItem
import com.zqlq.composewan.ui.account.model.AccountPage
import com.zqlq.composewan.ui.account.model.AccountTab
import com.zqlq.network.WanRepository

/** 个人中心用例：把四种分页接口统一成 [AccountPage]。 */
class AccountUseCase(
    private val repository: WanRepository,
) {
    suspend fun load(
        tab: AccountTab,
        page: Int,
    ): AccountPage =
        when (tab) {
            AccountTab.COIN_RANK -> repository.getCoinRank(page).toPage(::rankItem)
            AccountTab.COIN_RECORD -> repository.getCoinRecords(page).toPage(::recordItem)
            AccountTab.MESSAGE_UNREAD -> repository.getUnreadMessages(page).toPage(::messageItem)
            AccountTab.MESSAGE_READED -> repository.getReadedMessages(page).toPage(::messageItem)
        }

    private fun <T> PageResponse<T>.toPage(map: (T) -> AccountItem): AccountPage =
        AccountPage(
            items = datas.orEmpty().map(map),
            over = over,
        )

    private fun rankItem(coin: CoinInfo): AccountItem.Rank =
        AccountItem.Rank(
            rank = coin.rankText,
            name = coin.nickname?.takeIf { it.isNotBlank() } ?: coin.username.orEmpty(),
            coinCount = coin.coinCount,
            level = coin.level,
            userId = coin.userId,
        )

    private fun recordItem(record: CoinRecord): AccountItem.Record =
        AccountItem.Record(
            id = record.id,
            reason = record.reason.orEmpty(),
            desc = record.desc.orEmpty(),
            dateText = record.dateText,
            coinCount = record.coinCount,
        )

    private fun messageItem(message: MessageItem): AccountItem.Message =
        AccountItem.Message(
            id = message.id,
            fromUser = message.fromUser.orEmpty(),
            title = message.title.orEmpty().plainText(),
            content = message.message.orEmpty().plainText(),
            niceDate = message.niceDate?.takeIf { it.isNotBlank() } ?: message.dateText,
            tag = message.tag.orEmpty(),
            link = message.fullLink?.takeIf { it.isNotBlank() },
            isRead = message.readFlag,
        )
}

/** 标题里的 HTML 标签简单清洗，与文章列表保持一致。 */
private fun String.plainText(): String =
    replace(HTML_TAG_REGEX, "")
        .replace("&nbsp;", " ")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .trim()

private val HTML_TAG_REGEX = Regex("<[^>]+>")
