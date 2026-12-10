package com.zqlq.network

import io.ktor.client.engine.HttpClientEngine

/**
 * 各平台提供实际的 HTTP 引擎实例。
 *
 * - Android → [io.ktor.client.engine.android.Android]（HttpURLConnection）
 * - JVM     → [io.ktor.client.engine.okhttp.OkHttp]
 * - JVM     → [io.ktor.client.engine.cio.CIO]
 *
 * 公共配置统一放在 [NetworkClient] 中，这里只负责选引擎。
 */
expect fun createHttpClientEngine(): HttpClientEngine
