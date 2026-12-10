package com.zqlq.composewan

import android.app.Application
import com.zqlq.common.utils.log.LogUtils
import com.zqlq.common.utils.storage.MmkvKeyValueStore
import com.zqlq.composewan.app.BuildConfig
import com.zqlq.composewan.di.appModules
import com.zqlq.composewan.ui.settings.LocaleHelper
import com.zqlq.network.NetworkClient
import com.zqlq.network.NetworkConfig
import com.zqlq.network.NetworkManager
import com.zqlq.network.WanPaths
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext.startKoin

/**
 * 全局 Application（androidApp 薄壳）。
 * Toast 已改为 Compose 自绘（ToastManager + ToastHost），不再需要初始化框架。
 */
class App : Application() {
    override fun onCreate() {
        super.onCreate()
        initLog()
        initMMKV()
        LocaleHelper.applyFromPreferences()
        initNetwork()
        initKoin()
    }

    /** 初始化 Log 框架 */
    private fun initLog() {
        LogUtils.init(BuildConfig.DEBUG)
    }

    /** 初始化 MMKV 框架 */
    private fun initMMKV() {
        MmkvKeyValueStore.init(this)
    }

    /** 初始化玩 Android 网络客户端（Cookie 依赖跨平台 KV 存储）。 */
    private fun initNetwork() {
        NetworkManager.initialize(
            client = NetworkClient.create(),
            config = NetworkConfig(baseUrl = WanPaths.BASE_URL, debug = BuildConfig.DEBUG),
        )
    }

    /** 初始化 Koin */
    private fun initKoin() {
        startKoin {
            androidContext(this@App)
            modules(appModules)
        }
    }
}
