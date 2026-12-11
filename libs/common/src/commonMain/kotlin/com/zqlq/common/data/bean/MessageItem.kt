package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonPrimitive

/**
 * 14 站内消息项（已读 / 未读列表通用）。
 *
 * `isRead`、`date` 在不同版本里可能是数字或布尔 / 字符串，用 [JsonElement] 兜底。
 * `niceDate` 是服务端格式化好的时间文本，UI 优先展示它。
 */
@Serializable
data class MessageItem(
    val category: Int = 0,
    val date: JsonElement? = null,
    val fromUser: String? = null,
    val fromUserId: Int = 0,
    val fullLink: String? = null,
    val id: Int = 0,
    val isRead: JsonElement? = null,
    val message: String? = null,
    val niceDate: String? = null,
    val tag: String? = null,
    val title: String? = null,
    val userId: Int = 0,
) {
    val readFlag: Boolean
        get() = runCatching { isRead?.jsonPrimitive?.content }.getOrNull().let {
            it == "1" || it.equals("true", ignoreCase = true)
        }

    val dateText: String
        get() = runCatching { date?.jsonPrimitive?.content }.getOrNull().orEmpty()
}
