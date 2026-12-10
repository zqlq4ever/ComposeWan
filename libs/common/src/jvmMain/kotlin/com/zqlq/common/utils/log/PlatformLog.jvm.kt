package com.zqlq.common.utils.log

internal actual fun platformLog(
    level: LogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    println("[${level.name}] $tag: $message")
    throwable?.printStackTrace()
}
