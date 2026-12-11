package com.zqlq.composewan.ui.publish.usecase

import com.zqlq.common.data.bean.CoinInfo
import com.zqlq.composewan.data.mapper.toUi
import com.zqlq.composewan.ui.publish.model.SharePage
import com.zqlq.composewan.ui.publish.model.SharePageArgs
import com.zqlq.composewan.ui.publish.model.SharePageMode
import com.zqlq.composewan.ui.publish.model.ShareUserInfo
import com.zqlq.network.WanRepository

/** 内容产出用例：我的分享 / 分享人主页统一成 [SharePage]，并封装投稿与删稿。 */
class PublishUseCase(
    private val repository: WanRepository,
) {
    suspend fun load(
        args: SharePageArgs,
        page: Int,
    ): SharePage {
        val data =
            when (args.mode) {
                SharePageMode.MY_SHARES -> repository.getMyShareArticles(page)
                SharePageMode.USER_SHARES -> repository.getUserShareArticles(args.userId, page)
            }
        val articlePage = data.articlePage()
        return SharePage(
            articles = articlePage.datas.orEmpty().map { it.toUi() },
            over = articlePage.over,
            userInfo = data.coinInfo?.toShareUserInfo(args.userName),
        )
    }

    suspend fun submit(
        title: String,
        link: String,
    ) {
        repository.addArticle(title, link)
    }

    suspend fun delete(id: Int) {
        repository.deleteMyArticle(id)
    }

    private fun CoinInfo.toShareUserInfo(fallbackName: String): ShareUserInfo =
        ShareUserInfo(
            name =
                nickname
                    ?.takeIf { it.isNotBlank() }
                    ?: username?.takeIf { it.isNotBlank() }
                    ?: fallbackName,
            coinCount = coinCount,
            level = level,
            rank = rankText,
        )
}
