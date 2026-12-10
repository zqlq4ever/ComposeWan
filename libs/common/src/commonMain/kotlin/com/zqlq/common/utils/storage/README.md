# KeyValueStore 使用指南

跨平台的键值存储抽象，替代原先 Android 专用的 `MMKVUtils`。

## 平台实现

| 平台 | 实现 | 说明 |
|---|---|---|
| Android | `MmkvKeyValueStore` | 底层仍是腾讯 [MMKV](https://github.com/Tencent/MMKV)，**存储位置与老版本完全一致**，升级后已登录状态、语言、主题等设置不会丢 |
| iOS | `UserDefaultsKeyValueStore` | NSUserDefaults |
| JVM | `PropertiesKeyValueStore` | `~/.composewan/prefs.properties`，用于桌面端与跨平台纯度验证 |

业务代码只依赖 `KeyValueStore` 接口和 `defaultKeyValueStore` 单例，不直接接触平台实现。

## 初始化（Android）

```kotlin
// 在 Application.onCreate 中最先调用，必须早于任何一次读写
MmkvKeyValueStore.init(this)
```

其他平台不需要初始化，`defaultKeyValueStore` 首次访问时自动创建。

## 基本读写

```kotlin
import com.zqlq.common.utils.storage.defaultKeyValueStore

defaultKeyValueStore.putString("username", "张三")
val username = defaultKeyValueStore.getString("username", "")

defaultKeyValueStore.putBoolean("isLogin", true)
val isLogin = defaultKeyValueStore.getBoolean("isLogin", false)

defaultKeyValueStore.putInt("userId", 10086)
defaultKeyValueStore.putLong("timestamp", 1_700_000_000_000L)
defaultKeyValueStore.putFloat("price", 99.9f)
defaultKeyValueStore.putDouble("distance", 12.34)

defaultKeyValueStore.putStringSet("tags", setOf("Android", "Kotlin"))
val tags = defaultKeyValueStore.getStringSet("tags")
```

## 存储对象

对象需要标注 `@Serializable`，内部用 kotlinx.serialization 转成 JSON 存字符串：

```kotlin
@Serializable
data class Cart(val id: Long, val count: Int)

defaultKeyValueStore.putObject("cart", Cart(1, 2))
val cart = defaultKeyValueStore.getObject<Cart>("cart")   // 解析失败返回 null
```

## 删除与查询

```kotlin
defaultKeyValueStore.containsKey("userId")
defaultKeyValueStore.remove("username")
defaultKeyValueStore.removeByPrefix("temp_")   // 按前缀批量删
defaultKeyValueStore.allKeys()
defaultKeyValueStore.clearAll()
```

## 与旧 API 的差异

`MMKVUtils` 已于 KMP 迁移（P1）中移除，以下能力**未保留**，因为项目内没有任何调用点：

- `Parcelable` 存取（跨平台不可用，改用 `putObject` / `getObject`）
- 命名实例 `getInstance(name)`
- 多进程模式、加密实例
- `putBytes` / `getBytes`、`totalSize` / `count`
