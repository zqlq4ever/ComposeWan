package com.zqlq.network

/** 玩 Android 接口路径（相对 [NetworkConfig.baseUrl]）。 */
object WanPaths {
    /** 官方明确建议优先使用不带 www 的域名，部分地区 www 访问异常。 */
    const val BASE_URL = "https://wanandroid.com/"

    /**
     * 统一分页大小。
     * 官方要求：某个接口一旦传入 page_size，后续该接口的每一页都必须带上且保持一致，
     * 否则会造成分页读取错误，所以所有分页接口共用这个常量。
     */
    const val PAGE_SIZE = 20

    const val BANNER = "banner/json"
    const val HOT_KEY = "hotkey/json"
    const val FRIEND = "friend/json"
    const val TREE = "tree/json"
    const val LOGIN = "user/login"
    const val REGISTER = "user/register"
    const val LOGOUT = "user/logout/json"

    // 1.5 置顶文章 / 3 导航 / 16 最新项目 / 17 工具 / 18 教程 / 2024 新增
    const val ARTICLE_TOP = "article/top/json"
    const val NAVI = "navi/json"
    const val LATEST_PROJECT = "article/listproject"
    const val PROJECT_TREE = "project/tree/json"
    const val WENDA_LIST = "wenda/list"
    const val WENDA_COMMENTS = "wenda/comments"
    const val WX_CHAPTERS = "wxarticle/chapters/json"
    const val WX_LIST = "wxarticle/list"
    const val COURSE_CHAPTERS = "chapter/547/sublist/json"
    const val SQUARE_LIST = "user_article/list"
    const val TOOLS = "tools/list/json"
    const val HARMONY = "harmony/index/json"
    const val POPULAR = "popular"

    // 9 积分 / 12 个人信息 / 14 站内消息（P1）
    const val COIN_USERINFO = "lg/coin/userinfo/json"
    const val COIN_RANK = "coin/rank"
    const val COIN_LIST = "lg/coin/list"
    const val USER_CENTER = "user/lg/userinfo/json"
    const val MESSAGE_UNREAD_COUNT = "message/lg/count_unread/json"
    /** 官方文档路径是 readed_list，不是 list。 */
    const val MESSAGE_READED_LIST = "message/lg/readed_list"
    const val MESSAGE_UNREAD_LIST = "message/lg/unread_list"

    // 10 内容产出（P1）：投稿 / 删稿 / 我的分享 / 分享人主页
    const val ADD_ARTICLE = "lg/user_article/add/json"
    const val DELETE_ARTICLE = "lg/user_article/delete"
    const val PRIVATE_ARTICLES = "user/lg/private_articles"
    const val USER_SHARE = "user"

    fun articleList(page: Int): String = "article/list/$page/json"

    fun search(page: Int): String = "article/query/$page/json"

    fun collect(id: Int): String = "lg/collect/$id/json"

    fun uncollectOrigin(id: Int): String = "lg/uncollect_originId/$id/json"

    fun uncollect(id: Int): String = "lg/uncollect/$id/json"

    fun collectList(page: Int): String = "lg/collect/list/$page/json"

    /** 16 最新项目，页码从 0 开始。 */
    fun latestProject(page: Int): String = "$LATEST_PROJECT/$page/json"

    /** 4.2 项目列表，页码从 1 开始。 */
    fun projectList(page: Int): String = "project/list/$page/json"

    /** 11 问答，页码从 1 开始。 */
    fun wendaList(page: Int): String = "$WENDA_LIST/$page/json"

    /** 13 问答评论列表。 */
    fun wendaComments(id: Int): String = "$WENDA_COMMENTS/$id/json"

    /** 15.2 公众号历史文章，页码从 1 开始。 */
    fun wxArticleList(
        chapterId: Int,
        page: Int,
    ): String = "$WX_LIST/$chapterId/$page/json"

    /** 10.1 广场，页码从 0 开始。 */
    fun squareList(page: Int): String = "$SQUARE_LIST/$page/json"

    /** 2024-5-26 首页最受欢迎板块：wenda / column / route。 */
    fun popular(kind: String): String = "$POPULAR/$kind/json"

    // ---------- P1：积分 / 个人信息 / 消息 ----------

    /** 9.1 积分排行榜，页码从 1 开始，无需登录。 */
    fun coinRank(page: Int): String = "$COIN_RANK/$page/json"

    /** 9.3 个人积分获取列表（需登录），页码从 1 开始。 */
    fun coinList(page: Int): String = "$COIN_LIST/$page/json"

    /** 14.2 已读消息列表（需登录），页码从 1 开始。 */
    fun readedMessages(page: Int): String = "$MESSAGE_READED_LIST/$page/json"

    /** 14.3 未读消息列表（需登录），页码从 1 开始。访问即全部标记已读。 */
    fun unreadMessages(page: Int): String = "$MESSAGE_UNREAD_LIST/$page/json"

    // ---------- P1：内容产出（投稿 / 删稿 / 分享） ----------

    /** 10.4 删除自己分享的文章，文章 id 拼在路径上（POST）。 */
    fun deleteArticle(id: Int): String = "$DELETE_ARTICLE/$id/json"

    /** 10.3 我的分享文章列表（需登录），页码从 1 开始。 */
    fun privateArticles(page: Int): String = "$PRIVATE_ARTICLES/$page/json"

    /** 10.2 分享人主页列表（无需登录），页码从 1 开始。 */
    fun userShareArticles(
        userId: Int,
        page: Int,
    ): String = "$USER_SHARE/$userId/share_articles/$page/json"
}
