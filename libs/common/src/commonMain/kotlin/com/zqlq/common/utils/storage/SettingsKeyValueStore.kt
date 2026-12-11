package com.zqlq.common.utils.storage

import com.russhwolf.settings.Settings

/**
 * 基于 multiplatform-settings 的跨平台 [KeyValueStore] 实现。
 *
 * 由 no-arg 模块提供的 [Settings] 工厂构造：Android 走默认 SharedPreferences，
 * JVM/Desktop 走 java.util.prefs.Preferences，两端共用这一份实现，无需平台 actual。
 */
internal class SettingsKeyValueStore(
    private val settings: Settings = Settings(),
) : KeyValueStore {
    override fun putString(
        key: String,
        value: String?,
    ) {
        if (value == null) settings.remove(key) else settings.putString(key, value)
    }

    override fun getString(
        key: String,
        defaultValue: String,
    ): String = settings.getString(key, defaultValue)

    override fun putBoolean(
        key: String,
        value: Boolean,
    ) = settings.putBoolean(key, value)

    override fun getBoolean(
        key: String,
        defaultValue: Boolean,
    ): Boolean = settings.getBoolean(key, defaultValue)

    override fun putInt(
        key: String,
        value: Int,
    ) = settings.putInt(key, value)

    override fun getInt(
        key: String,
        defaultValue: Int,
    ): Int = settings.getInt(key, defaultValue)

    override fun putLong(
        key: String,
        value: Long,
    ) = settings.putLong(key, value)

    override fun getLong(
        key: String,
        defaultValue: Long,
    ): Long = settings.getLong(key, defaultValue)

    override fun putFloat(
        key: String,
        value: Float,
    ) = settings.putFloat(key, value)

    override fun getFloat(
        key: String,
        defaultValue: Float,
    ): Float = settings.getFloat(key, defaultValue)

    override fun putDouble(
        key: String,
        value: Double,
    ) = settings.putDouble(key, value)

    override fun getDouble(
        key: String,
        defaultValue: Double,
    ): Double = settings.getDouble(key, defaultValue)

    override fun putStringSet(
        key: String,
        value: Set<String>?,
    ) {
        putString(key, value?.joinToString(SEPARATOR))
    }

    override fun getStringSet(
        key: String,
        defaultValue: Set<String>,
    ): Set<String> =
        getString(key, "")
            .takeIf { it.isNotEmpty() }
            ?.split(SEPARATOR)
            ?.toSet()
            ?: defaultValue

    override fun containsKey(key: String): Boolean = settings.hasKey(key)

    override fun remove(key: String) = settings.remove(key)

    override fun removeByPrefix(keyPrefix: String) {
        settings.keys.filter { it.startsWith(keyPrefix) }.forEach { settings.remove(it) }
    }

    override fun clearAll() = settings.clear()

    override fun allKeys(): Set<String> = settings.keys
}

/** 集合落盘时的分隔符，取一个正常文本里不会出现的控制字符。 */
private const val SEPARATOR = "\u0001"
