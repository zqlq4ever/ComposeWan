package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable

/** 17 工具列表项。 */
@Serializable
data class ToolItem(
    val id: Int = 0,
    val name: String? = null,
    val desc: String? = null,
    val link: String? = null,
    val icon: String? = null,
    val isNew: Int = 0,
)
