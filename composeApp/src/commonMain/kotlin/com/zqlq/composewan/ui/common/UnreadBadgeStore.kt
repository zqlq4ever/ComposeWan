package com.zqlq.composewan.ui.common

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 全局未读消息数，供「我的」页菜单角标与底栏「我的」Tab 角标共享。
 *
 * 数据来源只能是 `message/lg/count_unread/json`：
 * 官方明确说明 `message/lg/unread_list/{page}/json` 一旦访问就会把该用户所有消息标记为已读，
 * 因此**绝不能用未读列表接口做红点轮询**。
 */
object UnreadBadgeStore {
    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    fun set(value: Int) {
        _count.value = value.coerceAtLeast(0)
    }

    fun clear() {
        _count.value = 0
    }
}
