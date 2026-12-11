package com.zqlq.network

import com.zqlq.common.data.bean.ArticleItem as ApiArticle
import com.zqlq.common.data.bean.BannerItem
import com.zqlq.common.data.bean.ChapterItem
import com.zqlq.common.data.bean.CoinInfo
import com.zqlq.common.data.bean.CoinRecord
import com.zqlq.common.data.bean.HarmonyIndex
import com.zqlq.common.data.bean.HotKeyItem
import com.zqlq.common.data.bean.MessageItem
import com.zqlq.common.data.bean.NaviCategory
import com.zqlq.common.data.bean.SystemCategory
import com.zqlq.common.data.bean.ToolItem
import com.zqlq.common.data.bean.UserCenterInfo
import com.zqlq.common.data.bean.UserInfo
import com.zqlq.common.data.bean.WebsiteItem
import com.zqlq.common.data.bean.WendaComment
import com.zqlq.common.data.response.ArticleListResponse
import com.zqlq.common.data.response.PageResponse
import com.zqlq.common.data.response.ShareArticlesData
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

/** 玩 Android API 仓储。 */
class WanRepository(
    private val network: NetworkManager = NetworkManager.getInstance(),
) {
    /** 所有分页接口共用，避免官方提到的「page_size 前后不一致导致分页错乱」。 */
    private fun pageQuery(vararg extra: Pair<String, Any?>): Map<String, Any?> =
        mapOf("page_size" to WanPaths.PAGE_SIZE, *extra)

    suspend fun getBanners(): List<BannerItem> = network.get(WanPaths.BANNER)

    suspend fun getHomeArticles(page: Int): ArticleListResponse =
        network.get(WanPaths.articleList(page), query = pageQuery())

    suspend fun getHotKeys(): List<HotKeyItem> = network.get(WanPaths.HOT_KEY)

    suspend fun getWebsites(): List<WebsiteItem> = network.get(WanPaths.FRIEND)

    suspend fun getSystemTree(): List<SystemCategory> = network.get(WanPaths.TREE)

    suspend fun getArticlesByCid(
        cid: Int,
        page: Int,
    ): ArticleListResponse =
        network.get(
            WanPaths.articleList(page),
            query = pageQuery("cid" to cid),
        )

    /** 2.3 按作者昵称精确搜索文章，页码从 0 开始。 */
    suspend fun getArticlesByAuthor(
        author: String,
        page: Int,
    ): ArticleListResponse =
        network.get(
            WanPaths.articleList(page),
            query = pageQuery("author" to author),
        )

    suspend fun searchArticles(
        keyword: String,
        page: Int = 0,
    ): ArticleListResponse =
        network.postFormData(
            path = WanPaths.search(page),
            form = mapOf("k" to keyword),
            query = pageQuery(),
        )

    suspend fun login(
        username: String,
        password: String,
    ): UserInfo =
        network.postFormData(
            path = WanPaths.LOGIN,
            form =
                mapOf(
                    "username" to username,
                    "password" to password,
                ),
        )

    suspend fun register(
        username: String,
        password: String,
        repassword: String,
    ): UserInfo =
        network.postFormData(
            path = WanPaths.REGISTER,
            form =
                mapOf(
                    "username" to username,
                    "password" to password,
                    "repassword" to repassword,
                ),
        )

    suspend fun logout() {
        network.getAllowEmpty<JsonElement>(WanPaths.LOGOUT)
    }

    suspend fun collect(id: Int) {
        network.postForm(WanPaths.collect(id))
    }

    suspend fun uncollectOrigin(id: Int) {
        network.postForm(WanPaths.uncollectOrigin(id))
    }

    suspend fun uncollect(
        id: Int,
        originId: Int = -1,
    ) {
        network.postForm(
            path = WanPaths.uncollect(id),
            form = mapOf("originId" to originId.toString()),
        )
    }

    suspend fun getCollectArticles(page: Int): ArticleListResponse =
        network.get(WanPaths.collectList(page), query = pageQuery())

    // ---------- P0：内容型接口 ----------

    /** 1.5 置顶文章，单次返回，不分页。 */
    suspend fun getTopArticles(): List<ApiArticle> = network.get(WanPaths.ARTICLE_TOP)

    /** 3.1 导航数据。 */
    suspend fun getNavi(): List<NaviCategory> = network.get(WanPaths.NAVI)

    /** 4.1 项目分类。 */
    suspend fun getProjectTree(): List<ChapterItem> = network.get(WanPaths.PROJECT_TREE)

    /** 4.2 项目列表，页码从 1 开始。 */
    suspend fun getProjectArticles(
        cid: Int,
        page: Int,
    ): ArticleListResponse =
        network.get(
            WanPaths.projectList(page),
            query = pageQuery("cid" to cid),
        )

    /** 16.1 最新项目，页码从 0 开始。 */
    suspend fun getLatestProjects(page: Int): ArticleListResponse =
        network.get(WanPaths.latestProject(page), query = pageQuery())

    /** 11 问答列表，页码从 1 开始。 */
    suspend fun getWenda(page: Int): ArticleListResponse =
        network.get(WanPaths.wendaList(page), query = pageQuery())

    /** 13 问答评论列表。 */
    suspend fun getWendaComments(id: Int): List<WendaComment> =
        network.get(WanPaths.wendaComments(id))

    /** 15.1 公众号列表。 */
    suspend fun getWxChapters(): List<ChapterItem> = network.get(WanPaths.WX_CHAPTERS)

    /** 15.2 / 15.3 公众号历史文章，页码从 1 开始，k 为空即不搜索。 */
    suspend fun getWxArticles(
        chapterId: Int,
        page: Int,
        keyword: String? = null,
    ): ArticleListResponse =
        network.get(
            WanPaths.wxArticleList(chapterId, page),
            query =
                if (keyword.isNullOrBlank()) {
                    pageQuery()
                } else {
                    pageQuery("k" to keyword)
                },
        )

    /** 18.1 教程列表，547 为固定值。 */
    suspend fun getCourseChapters(): List<ChapterItem> = network.get(WanPaths.COURSE_CHAPTERS)

    /** 18.2 教程目录文章，order_type=1 表示按目录正序，页码从 0 开始。 */
    suspend fun getCourseArticles(
        cid: Int,
        page: Int,
    ): ArticleListResponse =
        network.get(
            WanPaths.articleList(page),
            query = pageQuery("cid" to cid, "order_type" to 1),
        )

    /** 10.1 广场列表，页码从 0 开始。 */
    suspend fun getSquareArticles(page: Int): ArticleListResponse =
        network.get(WanPaths.squareList(page), query = pageQuery())

    /** 17 工具列表。 */
    suspend fun getTools(): List<ToolItem> = network.get(WanPaths.TOOLS)

    /** 2024-5-26 鸿蒙专栏。 */
    suspend fun getHarmonyIndex(): HarmonyIndex = network.get(WanPaths.HARMONY)

    /** 2024-5-26 最受欢迎问答：实测返回文章数组。 */
    suspend fun getPopularWenda(): List<ApiArticle> = network.get(WanPaths.popular("wenda"))

    /**
     * 2024-5-26 最受欢迎专栏 / 路线，kind：column / route。
     * 实测这两个接口返回的是章节 / 专栏对象（name、cover、desc、articleList 等），
     * 不是文章数组，因此按 [ChapterItem] 解析，暂不作为文章流展示。
     */
    suspend fun getPopularChapters(kind: String): List<ChapterItem> = network.get(WanPaths.popular(kind))

    // ---------- P1：积分 / 个人信息 / 消息 ----------

    /** 9.2 个人积分信息（需登录）。 */
    suspend fun getCoinUserInfo(): CoinInfo = network.get(WanPaths.COIN_USERINFO)

    /** 9.1 积分排行榜，页码从 1 开始，无需登录。 */
    suspend fun getCoinRank(page: Int): PageResponse<CoinInfo> =
        network.get(WanPaths.coinRank(page), query = pageQuery())

    /** 9.3 个人积分明细（需登录），页码从 1 开始。 */
    suspend fun getCoinRecords(page: Int): PageResponse<CoinRecord> =
        network.get(WanPaths.coinList(page), query = pageQuery())

    /** 12 个人信息（需登录），含积分信息与 collectIds。 */
    suspend fun getUserCenter(): UserCenterInfo = network.get(WanPaths.USER_CENTER)

    /**
     * 14.1 未读消息数量（需登录）。
     *
     * 服务端返回的 data 可能是数字或字符串，用 [JsonElement] 接住再解析，
     * 避免某个版本类型变化导致整个「我的」页反序列化失败。
     */
    suspend fun getUnreadMessageCount(): Int {
        val element: JsonElement =
            network.getAllowEmpty<JsonElement>(WanPaths.MESSAGE_UNREAD_COUNT) ?: return 0
        return runCatching { element.jsonPrimitive.content.toIntOrNull() }.getOrNull() ?: 0
    }

    /** 14.2 已读消息列表（需登录），页码从 1 开始，安全可轮询。 */
    suspend fun getReadedMessages(page: Int): PageResponse<MessageItem> =
        network.get(WanPaths.readedMessages(page), query = pageQuery())

    /**
     * 14.3 未读消息列表（需登录），页码从 1 开始。
     *
     * 警告：官方明确说明此接口一旦访问，该用户所有消息都会被认为已读，
     * 因此**只能由用户主动点击「未读」Tab 时调用**，绝不能用于红点轮询。
     */
    suspend fun getUnreadMessages(page: Int): PageResponse<MessageItem> =
        network.get(WanPaths.unreadMessages(page), query = pageQuery())

    // ---------- P1：内容产出（投稿 / 删稿 / 我的分享 / 分享人主页） ----------

    /**
     * 10.3 我的分享文章列表（需登录），页码从 1 开始。
     *
     * 返回结构在官方与第三方实现里不统一（直接分页对象 / coinInfo+shareArticles 包装），
     * 用 [ShareArticlesData] 宽松接住再归一化；data 为空时按空数据处理，避免整页崩溃。
     */
    suspend fun getMyShareArticles(page: Int): ShareArticlesData =
        network.getAllowEmpty<ShareArticlesData>(WanPaths.privateArticles(page), query = pageQuery())
            ?: ShareArticlesData(over = true)

    /**
     * 10.2 分享人主页文章列表（无需登录），页码从 1 开始。
     * 返回 `{coinInfo, shareArticles:{...}}`，同样用 [ShareArticlesData] 归一化。
     */
    suspend fun getUserShareArticles(
        userId: Int,
        page: Int,
    ): ShareArticlesData =
        network.getAllowEmpty<ShareArticlesData>(WanPaths.userShareArticles(userId, page), query = pageQuery())
            ?: ShareArticlesData(over = true)

    /**
     * 10.5 投稿分享文章（需登录）。
     *
     * 表单参数 `title` / `link`；成功后 data 可能为空，所以走 [NetworkManager.postForm]
     * 只校验 errorCode，不要求返回 data。CSDN / 简书等白名单链接会直接过审，
     * 其余只能先在自己的分享列表（10.3）里看到。
     */
    suspend fun addArticle(
        title: String,
        link: String,
    ) {
        network.postForm(
            path = WanPaths.ADD_ARTICLE,
            form =
                mapOf(
                    "title" to title.trim(),
                    "link" to link.trim(),
                ),
        )
    }

    /** 10.4 删除自己分享的文章（需登录），文章 id 拼在路径上。 */
    suspend fun deleteMyArticle(id: Int) {
        network.postForm(WanPaths.deleteArticle(id))
    }
}
