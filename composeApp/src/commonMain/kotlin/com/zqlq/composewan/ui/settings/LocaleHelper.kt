package com.zqlq.composewan.ui.settings

import com.zqlq.common.utils.prefs.AppLanguage
import com.zqlq.common.utils.prefs.AppPreferences

/** 按偏好应用语言。平台侧仅实现 [applyPlatformLanguage]，其余逻辑跨平台共用。 */
object LocaleHelper {
    fun applyFromPreferences() {
        apply(AppPreferences.language())
    }

    fun apply(language: AppLanguage) {
        applyPlatformLanguage(language)
    }

    fun setAndApply(language: AppLanguage) {
        AppPreferences.setLanguage(language)
        apply(language)
    }
}

/** 平台实现：Android 用 AppCompatDelegate，JVM/Desktop 写偏好 + 重启生效。 */
expect fun applyPlatformLanguage(language: AppLanguage)
