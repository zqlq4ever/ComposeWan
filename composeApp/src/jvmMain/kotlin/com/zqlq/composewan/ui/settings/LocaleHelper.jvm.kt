package com.zqlq.composewan.ui.settings

import com.zqlq.common.utils.prefs.AppLanguage
import com.zqlq.compose.utils.toast.ToastManager

/** Desktop 无 per-app locale：偏好由共享层写入，重启时由 Main.kt 设置 JVM 默认语言后生效。 */
actual fun applyPlatformLanguage(language: AppLanguage) {
    ToastManager.show("语言设置已保存，重启应用后生效")
}
