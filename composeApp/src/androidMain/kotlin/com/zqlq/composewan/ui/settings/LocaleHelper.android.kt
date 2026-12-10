package com.zqlq.composewan.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.zqlq.common.utils.prefs.AppLanguage

actual fun applyPlatformLanguage(language: AppLanguage) {
    val locales =
        when (language) {
            AppLanguage.SYSTEM -> LocaleListCompat.getEmptyLocaleList()
            AppLanguage.ZH -> LocaleListCompat.forLanguageTags("zh")
            AppLanguage.EN -> LocaleListCompat.forLanguageTags("en")
        }
    AppCompatDelegate.setApplicationLocales(locales)
}
