package com.zqlq.common.data.bean

import kotlinx.serialization.Serializable

/**
 * 12 个人信息接口 `user/lg/userinfo/json` 的 data（需登录）。
 *
 * 积分和排名可能不是实时的，每天更新；`userInfo` 里的 collectIds 可用来校准本地收藏态。
 */
@Serializable
data class UserCenterInfo(
    val coinInfo: CoinInfo? = null,
    val userInfo: UserInfo? = null,
)
