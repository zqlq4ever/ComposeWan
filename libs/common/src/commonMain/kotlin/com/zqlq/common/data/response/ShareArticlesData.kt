package com.zqlq.common.data.response

import com.zqlq.common.data.bean.ArticleItem
import com.zqlq.common.data.bean.CoinInfo
import kotlinx.serialization.Serializable

/**
 * 广场「分享文章」类接口的 data，宽松兼容两种服务端返回形态。
 *
 * 玩 Android 这块接口结构不统一：
 * - `user/{id}/share_articles/{page}/json`（10.2 分享人主页）返回
 *   `{ "coinInfo": {...}, "shareArticles": { 分页对象 } }`；
 * - `user/lg/private_articles/{page}/json`（10.3 我的分享，需登录）官方文档
 *   没有给出完整返回示例，实测环境未登录拿不到 data，客户端实现里既有
 *   「直接分页对象」也有「coinInfo + shareArticles 包装」两种写法。
 *
 * 因此这里把所有字段都设为可空/带默认值，再用 [articlePage] 归一化成
 * [ArticleListResponse]，避免因为结构猜测错误导致整页反序列化失败。
 * 依赖网络层已配置的 `ignoreUnknownKeys = true` 忽略其余无关字段。
 */
@Serializable
data class ShareArticlesData(
    /** 分享人积分信息，仅分享人主页 / 部分版本的我的分享返回。 */
    val coinInfo: CoinInfo? = null,
    /** 包装形态下的分页对象。 */
    val shareArticles: ArticleListResponse? = null,
    // 直接分页对象形态（兼容 private_articles 的可能返回）
    val curPage: Int = 0,
    val offset: Int = 0,
    val over: Boolean = false,
    val pageCount: Int = 0,
    val size: Int = 0,
    val total: Int = 0,
    val datas: List<ArticleItem>? = null,
) {
    /** 归一化为统一的分页文章结果。 */
    fun articlePage(): ArticleListResponse =
        shareArticles
            ?: ArticleListResponse(
                curPage = curPage,
                offset = offset,
                over = over,
                pageCount = pageCount,
                size = size,
                total = total,
                datas = datas,
            )
}
