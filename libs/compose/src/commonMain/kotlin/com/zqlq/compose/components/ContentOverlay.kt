package com.zqlq.compose.components

import androidx.compose.runtime.Composable

/**
 * 全屏内容浮层。
 *
 * Android 挂到 `android.R.id.content`（不新建 Dialog Window），
 * 其余平台用 CMP 的 Popup 兜底。供 [ConfirmPop] 等弹窗组件复用。
 */
@Composable
expect fun ContentOverlay(
    visible: Boolean,
    content: @Composable () -> Unit,
)
