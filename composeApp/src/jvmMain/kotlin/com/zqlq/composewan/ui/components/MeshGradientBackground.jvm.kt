package com.zqlq.composewan.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** JVM 侧静态渐变兜底（Windows 纯度验证用）。 */
@Composable
actual fun MeshGradientBackground(
    modifier: Modifier,
    animated: Boolean,
    content: @Composable () -> Unit,
) {
    Box(
        modifier =
            modifier.background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFF8E8F0),
                        Color(0xFFEFE8F8),
                        Color(0xFFE8EEF8),
                    ),
                ),
            ),
    ) {
        content()
    }
}
