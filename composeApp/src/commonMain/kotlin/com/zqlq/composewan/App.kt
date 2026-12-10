package com.zqlq.composewan

import androidx.compose.runtime.Composable
import com.zqlq.common.utils.prefs.ThemeMode
import com.zqlq.common.utils.prefs.ThemeSkin
import com.zqlq.compose.ui.theme.ComposeWanTheme
import com.zqlq.compose.utils.toast.ToastProvider
import com.zqlq.composewan.ui.navigation.MainNavigation

/**
 * 跨平台应用根 Composable。
 *
 * Android 侧由 MainActivity 传入主题偏好并覆盖 [content] 以追加「双击返回退出」；
 * Desktop 侧（P5'）在 Main.kt 的 singleWindowApplication 里用默认参数直接调用即可。
 */
@Composable
fun App(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themeSkin: ThemeSkin = ThemeSkin.PURPLE,
    content: @Composable () -> Unit = { MainNavigation() },
) {
    ComposeWanTheme(
        themeMode = themeMode,
        themeSkin = themeSkin,
    ) {
        ToastProvider(content)
    }
}
