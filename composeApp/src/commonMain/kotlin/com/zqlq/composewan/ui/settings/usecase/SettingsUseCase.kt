package com.zqlq.composewan.ui.settings.usecase

import com.zqlq.common.utils.log.LogUtils
import com.zqlq.common.utils.session.UserSession
import com.zqlq.network.PersistentCookiesStorage
import com.zqlq.network.WanRepository

/** 设置页账号相关用例。 */
class SettingsUseCase(
    private val repository: WanRepository,
) {
    /** 退出登录：请求接口、清空会话与 Cookie。 */
    suspend fun logout(): Result<Unit> =
        runCatching {
            // 退出接口失败不阻断本地清理，仅记录日志
            val requestResult = runCatching { repository.logout() }
            requestResult.exceptionOrNull()?.let { LogUtils.w(it, "退出登录接口调用失败") }
            UserSession.clear()
            PersistentCookiesStorage.clearStored()
        }
}
