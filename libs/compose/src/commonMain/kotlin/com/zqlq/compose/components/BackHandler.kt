package com.zqlq.compose.components

import androidx.compose.runtime.Composable

/**
 * 返回键处理的跨平台包装。
 *
 * Android 用 `androidx.activity.compose.BackHandler`（走 OnBackPressedDispatcher，与迁移前一致）；
 * JVM/Desktop 无系统返回键，使用 no-op 实现，返回交由页面工具栏与窗口关闭承担。
 */
@Composable
expect fun PlatformBackHandler(
    enabled: Boolean = true,
    onBack: () -> Unit,
)
