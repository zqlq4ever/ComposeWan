package com.zqlq.common.utils.storage

import android.app.Application
import com.tencent.mmkv.MMKV

/**
 * Android 侧 [KeyValueStore] 实现，底层仍然是腾讯 MMKV。
 *
 * 存储位置与历史版本完全一致，升级后老用户的数据不会丢失。
 * 使用前必须在 `Application.onCreate` 中调用 [init]。
 */
object MmkvKeyValueStore : KeyValueStore {
    private var initialized = false

    /** 初始化 MMKV，返回 MMKV 根目录。 */
    fun init(application: Application): String {
        val rootDir = MMKV.initialize(application)
        initialized = true
        return rootDir
    }

    private val kv: MMKV
        get() {
            check(initialized) {
                "MMKV 未初始化，请先在 Application 中调用 MmkvKeyValueStore.init()"
            }
            return MMKV.defaultMMKV()
        }

    override fun putString(key: String, value: String?) {
        kv.encode(key, value)
    }

    override fun getString(key: String, defaultValue: String): String =
        kv.decodeString(key, defaultValue) ?: defaultValue

    override fun putBoolean(key: String, value: Boolean) {
        kv.encode(key, value)
    }

    override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        kv.decodeBool(key, defaultValue)

    override fun putInt(key: String, value: Int) {
        kv.encode(key, value)
    }

    override fun getInt(key: String, defaultValue: Int): Int = kv.decodeInt(key, defaultValue)

    override fun putLong(key: String, value: Long) {
        kv.encode(key, value)
    }

    override fun getLong(key: String, defaultValue: Long): Long = kv.decodeLong(key, defaultValue)

    override fun putFloat(key: String, value: Float) {
        kv.encode(key, value)
    }

    override fun getFloat(key: String, defaultValue: Float): Float =
        kv.decodeFloat(key, defaultValue)

    override fun putDouble(key: String, value: Double) {
        kv.encode(key, value)
    }

    override fun getDouble(key: String, defaultValue: Double): Double =
        kv.decodeDouble(key, defaultValue)

    override fun putStringSet(key: String, value: Set<String>?) {
        if (value == null) {
            kv.removeValueForKey(key)
        } else {
            kv.encode(key, value)
        }
    }

    override fun getStringSet(key: String, defaultValue: Set<String>): Set<String> =
        kv.decodeStringSet(key, defaultValue) ?: defaultValue

    override fun containsKey(key: String): Boolean = kv.containsKey(key)

    override fun remove(key: String) {
        kv.removeValueForKey(key)
    }

    override fun removeByPrefix(keyPrefix: String) {
        val keys = kv.allKeys() ?: return
        val targets = keys.filter { it.startsWith(keyPrefix) }.toTypedArray()
        if (targets.isNotEmpty()) {
            kv.removeValuesForKeys(targets)
        }
    }

    override fun clearAll() {
        kv.clearAll()
    }

    override fun allKeys(): Set<String> = kv.allKeys()?.toSet() ?: emptySet()
}

actual fun createKeyValueStore(): KeyValueStore = MmkvKeyValueStore
