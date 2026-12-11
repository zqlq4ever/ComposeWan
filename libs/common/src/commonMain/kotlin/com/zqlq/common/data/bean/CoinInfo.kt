package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

/**
 * 积分信息。
 *
 * 注意：`rank` 字段在不同接口里类型不一致 ——
 * - `lg/coin/userinfo/json`（个人积分）返回数字 `7`
 * - `coin/rank/{page}/json`（排行榜）、`user/lg/userinfo/json`（用户中心）返回字符串 `"1"`
 *
 * 因此用 [JsonElement] 接收，再通过 [rankText] 统一转成展示文本，避免反序列化崩溃。
 *
 * JSON 示例：
 * ```
 * {"coinCount": 430, "level": 9, "rank": "3", "userId": 12345, "username": "x**oyang", "nickname": ""}
 * ```
 */
@Serializable
data class CoinInfo(
    val coinCount: Int = 0,
    val level: Int = 0,
    val rank: JsonElement? = null,
    val userId: Int = 0,
    val username: String? = null,
    val nickname: String? = null,
) {
    /** 把数字 / 字符串 / null 统一成可展示文本。 */
    val rankText: String
        get() = runCatching { rank?.jsonPrimitive?.content }.getOrNull().orEmpty()
}
