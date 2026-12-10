package com.zqlq.compose.utils.toast

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

/**
 * 跨平台 Toast 管理器（替代原 Toaster 框架的 `ToastUtils`）。
 *
 * - 在根 Composable 挂一次 [ToastProvider]（内部渲染 [ToastHost]）
 * - 页面内直接 `ToastManager.show(...)`，与原 `ToastUtils` object 用法一致
 * - [show] 的 [StringResource] 重载是 suspend 的，在 `LaunchedEffect` 中直接调用；
 *   若在 onClick / BackHandler 等非挂起回调里，先在 Composable 作用域用
 *   `stringResource(Res.string.x)` 取到文本再调 [show] 的 CharSequence 重载。
 *
 * @author Joker.X
 */
object ToastManager {

    internal data class Message(val text: String, val id: Long)

    /** 当前待展示的 Toast，由 [ToastHost] 观察渲染 */
    internal var currentMessage by mutableStateOf<Message?>(null)
        private set

    private var nextId = 0L

    /** 显示一条 Toast（默认 2 秒后自动消失） */
    fun show(text: CharSequence) {
        nextId += 1
        currentMessage = Message(text.toString(), nextId)
    }

    /** 显示一条文案资源 Toast（挂起解析 [StringResource]） */
    suspend fun show(res: StringResource) {
        show(getString(res))
    }

    /** 由 [ToastHost] 在计时结束后回调，仅清除未被新消息覆盖的那条 */
    internal fun dismiss(id: Long) {
        if (currentMessage?.id == id) {
            currentMessage = null
        }
    }
}
