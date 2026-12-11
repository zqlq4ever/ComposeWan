package com.zqlq.composewan

import androidx.compose.ui.window.singleWindowApplication
import com.zqlq.common.utils.log.LogUtils
import com.zqlq.common.utils.prefs.AppLanguage
import com.zqlq.common.utils.prefs.AppPreferences
import com.zqlq.composewan.di.appModules
import com.zqlq.network.NetworkClient
import com.zqlq.network.NetworkConfig
import com.zqlq.network.NetworkManager
import com.zqlq.network.WanPaths
import org.koin.core.context.GlobalContext.startKoin
import java.net.URI
import java.util.Locale

/**
 * JVM / Desktop 入口，Windows 上可直接运行。
 *
 * 启动顺序与 Android 的 Application.onCreate 对齐：日志 → 语言 → 网络 → Koin → 窗口。
 * KV 走 libs:common 的 SettingsKeyValueStore（no-arg 工厂，JVM 用 Preferences 后端），网络引擎走 OkHttp。
 */
fun main() {
    LogUtils.init(true)
    applyDesktopLocale(AppPreferences.language())
    configureNetworkProxy()
    NetworkManager.initialize(
        client = NetworkClient.create(),
        config = NetworkConfig(baseUrl = WanPaths.BASE_URL, debug = true),
    )
    startKoin { modules(appModules) }

    singleWindowApplication(title = "ComposeWan") {
        App()
    }
}

/** Desktop 无 per-app locale：按持久化偏好设置 JVM 默认语言，compose-resources 据此选 values / values-en。 */
private fun applyDesktopLocale(language: AppLanguage) {
    when (language) {
        AppLanguage.ZH -> Locale.setDefault(Locale.CHINESE)
        AppLanguage.EN -> Locale.setDefault(Locale.ENGLISH)
        AppLanguage.SYSTEM -> Unit
    }
}

/**
 * 企业网络 / CI 沙箱常通过 HTTPS_PROXY 出网；OkHttp 默认使用 JDK 的
 * ProxySelector，会读取这些系统属性。未设置代理环境变量时不做任何改动。
 */
private fun configureNetworkProxy() {
    val proxy = System.getenv("HTTPS_PROXY") ?: System.getenv("https_proxy") ?: return
    val uri = runCatching { URI(proxy) }.getOrNull() ?: return
    val host = uri.host ?: return
    val port = if (uri.port > 0) uri.port else 80
    System.setProperty("https.proxyHost", host)
    System.setProperty("https.proxyPort", port.toString())
    System.setProperty("http.proxyHost", host)
    System.setProperty("http.proxyPort", port.toString())
}
