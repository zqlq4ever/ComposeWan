package com.zqlq.compose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Popup

/** JVM 侧用 CMP Popup 兜底（Windows 纯度验证用）。 */
@Composable
actual fun ContentOverlay(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    if (visible) {
        Popup {
            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }
}
