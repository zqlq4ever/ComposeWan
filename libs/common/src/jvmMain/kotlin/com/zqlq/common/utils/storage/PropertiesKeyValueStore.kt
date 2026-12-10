package com.zqlq.common.utils.storage

import java.io.File
import java.util.Properties

/**
 * JVM 侧 [KeyValueStore] 实现：落在用户目录下的 properties 文件里。
 *
 * Desktop 端使用：落在用户目录的 properties 文件，跨启动持久化。
 */
private object PropertiesKeyValueStore : KeyValueStore {
    private val file: File = File(System.getProperty("user.home"), ".composewan/prefs.properties")

    private val props = Properties().apply {
        if (file.isFile) {
            file.inputStream().use { load(it) }
        }
    }

    private fun persist() {
        file.parentFile?.mkdirs()
        file.outputStream().use { props.store(it, null) }
    }

    override fun putString(key: String, value: String?) {
        if (value == null) props.remove(key) else props.setProperty(key, value)
        persist()
    }

    override fun getString(key: String, defaultValue: String): String =
        props.getProperty(key) ?: defaultValue

    override fun putBoolean(key: String, value: Boolean) = putString(key, value.toString())

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        props.getProperty(key)?.toBooleanStrictOrNull() ?: defaultValue

    override fun putInt(key: String, value: Int) = putString(key, value.toString())

    override fun getInt(key: String, defaultValue: Int): Int =
        props.getProperty(key)?.toIntOrNull() ?: defaultValue

    override fun putLong(key: String, value: Long) = putString(key, value.toString())

    override fun getLong(key: String, defaultValue: Long): Long =
        props.getProperty(key)?.toLongOrNull() ?: defaultValue

    override fun putFloat(key: String, value: Float) = putString(key, value.toString())

    override fun getFloat(key: String, defaultValue: Float): Float =
        props.getProperty(key)?.toFloatOrNull() ?: defaultValue

    override fun putDouble(key: String, value: Double) = putString(key, value.toString())

    override fun getDouble(key: String, defaultValue: Double): Double =
        props.getProperty(key)?.toDoubleOrNull() ?: defaultValue

    override fun putStringSet(key: String, value: Set<String>?) = putString(key, value?.joinToString(SEPARATOR))

    override fun getStringSet(key: String, defaultValue: Set<String>): Set<String> =
        props.getProperty(key)
            ?.takeIf { it.isNotEmpty() }
            ?.split(SEPARATOR)
            ?.toSet()
            ?: defaultValue

    override fun containsKey(key: String): Boolean = props.containsKey(key)

    override fun remove(key: String) {
        props.remove(key)
        persist()
    }

    override fun removeByPrefix(keyPrefix: String) {
        val targets = props.keys.filterIsInstance<String>().filter { it.startsWith(keyPrefix) }
        targets.forEach { props.remove(it) }
        if (targets.isNotEmpty()) persist()
    }

    override fun clearAll() {
        props.clear()
        persist()
    }

    override fun allKeys(): Set<String> = props.keys.filterIsInstance<String>().toSet()
}

/** 集合落盘时的分隔符，取一个正常文本里不会出现的控制字符。 */
private const val SEPARATOR = "\u0001"

actual fun createKeyValueStore(): KeyValueStore = PropertiesKeyValueStore
