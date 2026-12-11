package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

/**
 * 9.3 个人积分明细项 `lg/coin/list/{page}/json`（需登录）。
 *
 * `date` 在不同版本里可能是数字时间戳或字符串，用 [JsonElement] 兜底；
 * `desc` 本身已包含可读日期文本，UI 优先展示它。
 */
@Serializable
data class CoinRecord(
    val coinCount: Int = 0,
    val date: JsonElement? = null,
    val desc: String? = null,
    val id: Int = 0,
    val reason: String? = null,
    val type: Int = 0,
    val userId: Int = 0,
    val userName: String? = null,
) {
    val dateText: String
        get() = runCatching { date?.jsonPrimitive?.content }.getOrNull().orEmpty()
}
