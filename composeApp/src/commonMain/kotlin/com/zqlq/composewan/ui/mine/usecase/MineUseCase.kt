package com.zqlq.composewan.ui.mine.usecase

import com.zqlq.common.data.bean.UserCenterInfo
import com.zqlq.composewan.ui.mine.viewmodel.contract.CoinCardUi
import com.zqlq.network.WanRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope

/** 积分卡片 + 未读数的并行结果，单独失败不影响另一项。 */
data class MineSnapshot(
    val center: Result<UserCenterInfo>,
    val unreadCount: Result<Int>,
)

/** 「我的」页用例：一次进入并行拉取个人信息和未读消息数。 */
class MineUseCase(
    private val repository: WanRepository,
) {
    suspend fun load(): MineSnapshot =
        supervisorScope {
            val center = async { resultOf { repository.getUserCenter() } }
            val unread = async { resultOf { repository.getUnreadMessageCount() } }
            MineSnapshot(center.await(), unread.await())
        }

    /** 与 runCatching 相同，但让 [CancellationException] 正常传播，避免旧请求覆盖新状态。 */
    private inline fun <T> resultOf(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            Result.failure(e)
        }

    /** 用户信息接口里的 coinInfo 与 userInfo 互补，合成卡片展示数据。 */
    fun toCard(center: UserCenterInfo): CoinCardUi {
        val coin = center.coinInfo
        val user = center.userInfo
        val name =
            user?.nickname?.takeIf { it.isNotBlank() }
                ?: user?.publicName?.takeIf { it.isNotBlank() }
                ?: user?.username
                ?: coin?.username
                ?: ""
        return CoinCardUi(
            username = name,
            coinCount = coin?.coinCount ?: user?.coinCount ?: 0,
            level = coin?.level ?: 0,
            rank = coin?.rankText?.takeIf { it.isNotBlank() } ?: "-",
        )
    }
}
