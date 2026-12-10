package com.zqlq.network

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * 跨平台网络客户端工厂。
 *
 * 引擎由各平台通过 [createHttpClientEngine] 提供（Android / JVM-OkHttp），
 * 其余配置（超时、Cookie 持久化、JSON、日志）在 commonMain 统一维护一份。
 */
object NetworkClient {
    fun create(): HttpClient =
        HttpClient(createHttpClientEngine()) {
            install(HttpTimeout) {
                connectTimeoutMillis = 5_000
                requestTimeoutMillis = 5_000
                socketTimeoutMillis = 5_000
            }
            install(HttpCookies) {
                storage = PersistentCookiesStorage()
            }
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                        coerceInputValues = true
                        prettyPrint = false
                    },
                )
            }
            install(Logging) {
                level = LogLevel.INFO
                logger =
                    object : Logger {
                        override fun log(message: String) {
                            println("[Network] $message")
                        }
                    }
            }
        }
}
