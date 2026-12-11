package com.zqlq.composewan.di

import com.zqlq.composewan.ui.account.di.accountModule
import com.zqlq.composewan.ui.collect.di.collectModule
import com.zqlq.composewan.ui.feed.di.feedModule
import com.zqlq.composewan.ui.home.di.homeModule
import com.zqlq.composewan.ui.hot.di.hotModule
import com.zqlq.composewan.ui.login.di.loginModule
import com.zqlq.composewan.ui.mine.di.mineModule
import com.zqlq.composewan.ui.publish.di.publishModule
import com.zqlq.composewan.ui.search.di.searchModule
import com.zqlq.composewan.ui.settings.di.settingsModule
import com.zqlq.composewan.ui.system.di.systemModule

/**
 * 聚合各 Feature 的 Koin Module
 */
val appModules =
    listOf(
        networkModule,
        homeModule,
        hotModule,
        systemModule,
        searchModule,
        loginModule,
        collectModule,
        settingsModule,
        feedModule,
        mineModule,
        accountModule,
        publishModule,
    )
