package com.zqlq.common.utils.log

import android.util.Log

internal actual fun platformLog(
    level: LogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
) {
    val priority = when (level) {
        LogLevel.VERBOSE -> Log.VERBOSE
        LogLevel.DEBUG -> Log.DEBUG
        LogLevel.INFO -> Log.INFO
        LogLevel.WARN -> Log.WARN
        LogLevel.ERROR -> Log.ERROR
        LogLevel.WTF -> Log.ASSERT
    }
    // println 会把换行拆成多条，堆栈直接拼进消息里更完整
    val text = if (throwable == null) message else "$message\n${Log.getStackTraceString(throwable)}"
    Log.println(priority, tag, text)
}
