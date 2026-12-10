# LogUtils 使用指南

跨平台日志工具，替代原先基于 [Timber](https://github.com/JakeWharton/timber) 的 Android 专用实现。
Timber 依赖已从项目中移除。

- Android 走 `android.util.Log`
- iOS / JVM 输出到标准输出

## 初始化

```kotlin
// Application.onCreate
LogUtils.init(BuildConfig.DEBUG)
```

只有 `init(true)` 之后才会真正输出，默认关闭。这一步没有安全风险：release 包不传 `BuildConfig.DEBUG` 就不会打日志。

## 记录日志

```kotlin
LogUtils.d("普通消息")
LogUtils.i("普通消息", tag = "Network")
LogUtils.w(throwable, "退出登录接口调用失败")
LogUtils.e("请求失败：${url}")
```

完整级别：`v` / `d` / `i` / `w` / `e` / `wtf`，每个都有两个重载：

```kotlin
fun d(message: String, tag: String = DEFAULT_TAG)
fun d(throwable: Throwable, message: String, tag: String = DEFAULT_TAG)
```

需要自定义级别时用通用入口：

```kotlin
LogUtils.log(LogLevel.INFO, "消息", throwable = null, tag = "Custom")
```

## 与旧 API 的差异

旧版基于 Timber，支持 `plant(tree)` / `clearLogs()` / `CrashReportingTree`、以及 `%s` 格式化参数。
这些能力在迁移中**未保留**：项目内没有任何调用点，且 Timber 的树机制依赖 JVM/Android 运行时。
后续如果需要崩溃上报，建议在平台源集里各自实现一个上报入口，而不是在 common 里保留 Timber。
