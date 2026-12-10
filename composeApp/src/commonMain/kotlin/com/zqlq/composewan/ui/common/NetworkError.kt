package com.zqlq.composewan.ui.common

/**
 * 无网/DNS 失败时写入 UiState.error 的标记，由界面转成资源文案。
 *
 * 跨平台版本按异常类名识别：Android 的 UnknownHostException / ConnectException、
 * Ktor 的 UnresolvedAddressException 都覆盖，不依赖 java.net 具体类型。
 */
const val NETWORK_UNAVAILABLE_MARKER = "network_unavailable"

fun Throwable.isOfflineNetworkError(): Boolean {
    var current: Throwable? = this
    while (current != null) {
        val name = current::class.simpleName.orEmpty()
        if (name.contains("UnknownHost", ignoreCase = true) ||
            name.contains("UnresolvedAddress", ignoreCase = true) ||
            name.contains("ConnectException", ignoreCase = true) ||
            name.contains("ConnectTimeout", ignoreCase = true)
        ) {
            return true
        }
        current = current.cause
    }
    return false
}

fun Throwable.toLoadError(): String = if (isOfflineNetworkError()) NETWORK_UNAVAILABLE_MARKER else message.orEmpty()
