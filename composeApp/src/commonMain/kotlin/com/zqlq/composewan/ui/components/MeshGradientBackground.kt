package com.zqlq.composewan.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 流体感 Mesh Gradient 背景组件。
 *
 * Android 用 composemeshgradient（OpenGL ES 渲染 + 噪声动画）；
 * 其余平台先以静态多色渐变兜底（Desktop 端保持静态渐变即可）。
 */
@Composable
expect fun MeshGradientBackground(
    modifier: Modifier = Modifier,
    animated: Boolean = false,
    content: @Composable () -> Unit,
)
