package com.zqlq.common.utils.log

/** 日志级别，与 Android 的 Log 常量一一对应。 */
enum class LogLevel {
    VERBOSE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    WTF,
}

/** 平台日志落地实现：Android 走 android.util.Log，其余平台输出到标准输出。 */
internal expect fun platformLog(
    level: LogLevel,
    tag: String,
    message: String,
    throwable: Throwable?,
)

/**
 * 跨平台日志工具。
 *
 * 与旧实现（Timber + android.util.Log）相比，这里不再依赖 Android API，
 * 但保留了按级别、按 tag、带异常的调用方式。默认关闭，需要 [init] 打开。
 */
object LogUtils {
    private const val DEFAULT_TAG = "ComposeWan"

    /** 是否输出日志，由 [init] 决定。 */
    var enabled: Boolean = false
        private set

    /** 初始化，通常在 Application 启动时传入 `BuildConfig.DEBUG`。 */
    fun init(isDebug: Boolean) {
        enabled = isDebug
    }

    fun log(
        level: LogLevel,
        message: String,
        throwable: Throwable? = null,
        tag: String = DEFAULT_TAG,
    ) {
        if (!enabled) return
        platformLog(level, tag, message, throwable)
    }

    fun v(message: String, tag: String = DEFAULT_TAG) = log(LogLevel.VERBOSE, message, tag = tag)

    fun v(throwable: Throwable, message: String, tag: String = DEFAULT_TAG) =
        log(LogLevel.VERBOSE, message, throwable, tag)

    fun d(message: String, tag: String = DEFAULT_TAG) = log(LogLevel.DEBUG, message, tag = tag)

    fun d(throwable: Throwable, message: String, tag: String = DEFAULT_TAG) =
        log(LogLevel.DEBUG, message, throwable, tag)

    fun i(message: String, tag: String = DEFAULT_TAG) = log(LogLevel.INFO, message, tag = tag)

    fun i(throwable: Throwable, message: String, tag: String = DEFAULT_TAG) =
        log(LogLevel.INFO, message, throwable, tag)

    fun w(message: String, tag: String = DEFAULT_TAG) = log(LogLevel.WARN, message, tag = tag)

    fun w(throwable: Throwable, message: String, tag: String = DEFAULT_TAG) =
        log(LogLevel.WARN, message, throwable, tag)

    fun e(message: String, tag: String = DEFAULT_TAG) = log(LogLevel.ERROR, message, tag = tag)

    fun e(throwable: Throwable, message: String, tag: String = DEFAULT_TAG) =
        log(LogLevel.ERROR, message, throwable, tag)

    fun wtf(message: String, tag: String = DEFAULT_TAG) = log(LogLevel.WTF, message, tag = tag)

    fun wtf(throwable: Throwable, message: String, tag: String = DEFAULT_TAG) =
        log(LogLevel.WTF, message, throwable, tag)
}
