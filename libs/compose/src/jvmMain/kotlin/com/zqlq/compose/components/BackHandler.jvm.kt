package com.zqlq.compose.components

import androidx.compose.runtime.Composable

/**
 * Desktop 端没有系统返回键，返回由页面工具栏按钮 / 关闭窗口承担。
 * 不使用 CMP 1.13 已废弃且依赖 LocalNavigationEventDispatcherOwner 的 BackHandler。
 */
@Composable
actual fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    // no-op on JVM/Desktop
}
