package com.zqlq.common.utils.storage

import kotlinx.serialization.json.Json

/**
 * 跨平台键值存储抽象，底层由 multiplatform-settings 提供，两端共用一份实现。
 *
 * Android 走默认 SharedPreferences，JVM/Desktop 走 java.util.prefs.Preferences。
 * 业务代码只需要用 [defaultKeyValueStore]。
 */
interface KeyValueStore {
    fun putString(
        key: String,
        value: String?,
    )

    fun getString(
        key: String,
        defaultValue: String = "",
    ): String

    fun putBoolean(
        key: String,
        value: Boolean,
    )

    fun getBoolean(
        key: String,
        defaultValue: Boolean = false,
    ): Boolean

    fun putInt(
        key: String,
        value: Int,
    )

    fun getInt(
        key: String,
        defaultValue: Int = 0,
    ): Int

    fun putLong(
        key: String,
        value: Long,
    )

    fun getLong(
        key: String,
        defaultValue: Long = 0L,
    ): Long

    fun putFloat(
        key: String,
        value: Float,
    )

    fun getFloat(
        key: String,
        defaultValue: Float = 0f,
    ): Float

    fun putDouble(
        key: String,
        value: Double,
    )

    fun getDouble(
        key: String,
        defaultValue: Double = 0.0,
    ): Double

    fun putStringSet(
        key: String,
        value: Set<String>?,
    )

    fun getStringSet(
        key: String,
        defaultValue: Set<String> = emptySet(),
    ): Set<String>

    fun containsKey(key: String): Boolean

    fun remove(key: String)

    /** 移除所有以 [keyPrefix] 开头的键。 */
    fun removeByPrefix(keyPrefix: String)

    fun clearAll()

    fun allKeys(): Set<String>
}

/** 全局默认实例，首次访问时通过 no-arg 工厂构造。 */
val defaultKeyValueStore: KeyValueStore by lazy { SettingsKeyValueStore() }

/** 以 JSON 形式存储可序列化对象。 */
inline fun <reified T> KeyValueStore.putObject(
    key: String,
    value: T,
) {
    putString(key, Json.encodeToString(value))
}

/** 读取 JSON 形式的可序列化对象，不存在或解析失败时返回 null。 */
inline fun <reified T> KeyValueStore.getObject(key: String): T? {
    val json = getString(key, "")
    if (json.isEmpty()) return null
    return runCatching { Json.decodeFromString<T>(json) }.getOrNull()
}
