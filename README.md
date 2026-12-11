<div align="center">

# ComposeWan

基于 Kotlin Multiplatform + Compose Multiplatform 的 [玩 Android](https://www.wanandroid.com/) 客户端（Android / Desktop 双端）

用于学习 Compose Multiplatform、Navigation 3、Koin 与 Ktor 的开源练习项目。全部界面与业务逻辑位于 `composeApp/commonMain`，Android 与 Desktop 共用一套代码。架构参考 [CoolMallKotlin](https://github.com/Joker-x-dev/CoolMallKotlin)。

简体中文 | [English](README.en.md)

[📥 下载 APK](https://www.pgyer.com/composewan)

<img src="screenshots/QRCode_1400.png" width="180" alt="下载二维码"/>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/CMP-1.13.0-4285F4?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![AGP](https://img.shields.io/badge/AGP-9.5.3-3DDC84?logo=android)](https://developer.android.com/build)
[![Gradle](https://img.shields.io/badge/Gradle-9.9.0-02303A?logo=gradle)](https://gradle.org/)
[![minSdk](https://img.shields.io/badge/minSdk-24-green)](https://developer.android.com/google/play/requirements/target-sdk)

</div>

## 功能

- **首页**：Banner + 文章列表，下拉刷新 / 上拉加载，文章收藏
- **热点**：搜索热词、常用网站
- **体系**：知识体系分类，进入子分类浏览文章
- **搜索**：关键词搜索文章
- **登录 / 注册**：玩 Android 账号登录，Cookie 持久化
- **我的**：用户信息、积分卡片（积分 / 等级 / 排名）、消息中心未读红点、我的分享、收藏列表、关于、设置入口
- **设置**：中英语言切换、浅色 / 深色 / 跟随系统、紫色 / 蓝色 / 绿色 / 橙色换肤、账号管理
- **文章详情**：Android 内置 WebView；Desktop 用系统默认浏览器打开
- **发现**：项目 / 最新项目 / 问答 / 公众号 / 教程 / 广场 / 置顶文章 / 热门板块（通用文章流，支持分类 Tab、下拉刷新、加载更多、收藏）
- **积分中心**：积分排行榜、个人积分明细（分页）
- **消息中心**：已读 / 未读消息列表，未读数红点角标（底栏与「我的」页共享）
- **我的分享**：投稿（标题 + 链接表单校验）、删稿（二次确认）、分页列表、审核状态标签（已公开 / 审核中 / 仅自己可见）、下拉刷新
- **分享人主页**：广场文章点击作者昵称进入，展示分享人积分 / 等级 / 排名 + 只读文章列表

> 注意：玩 Android 的未读消息列表接口一旦访问就会把该用户全部消息标记为已读，因此红点数量只取自 `message/lg/count_unread/json`，且「未读」Tab 需用户主动切换才请求。
>
> 注意：`user/{id}/share_articles` 返回的 data 是 `{coinInfo, shareArticles:{分页}}`，而 `user/lg/private_articles` 的返回结构在不同客户端实现里不统一，已用宽松 Bean 兼容「直接分页对象」与「包装对象」两种形态。分享 / 投稿 / 删稿接口页码均从 **1** 开始。

## 截图

<div align="center">
<table>
  <tr>
    <td><img src="screenshots/首页.png" width="240" alt="首页"/></td>
    <td><img src="screenshots/热点.png" width="240" alt="热点"/></td>
    <td><img src="screenshots/体系.png" width="240" alt="体系"/></td>
  </tr>
  <tr>
    <td align="center">首页</td>
    <td align="center">热点</td>
    <td align="center">体系</td>
  </tr>
  <tr>
    <td><img src="screenshots/搜索.png" width="240" alt="搜索"/></td>
    <td><img src="screenshots/文章详情.png" width="240" alt="文章详情"/></td>
    <td><img src="screenshots/我的.png" width="240" alt="我的"/></td>
  </tr>
  <tr>
    <td align="center">搜索</td>
    <td align="center">文章详情</td>
    <td align="center">我的</td>
  </tr>
  <tr>
    <td><img src="screenshots/收藏.png" width="240" alt="收藏"/></td>
    <td><img src="screenshots/关于.png" width="240" alt="关于"/></td>
    <td><img src="screenshots/换肤.png" width="240" alt="换肤"/></td>
  </tr>
  <tr>
    <td align="center">收藏</td>
    <td align="center">关于</td>
    <td align="center">换肤</td>
  </tr>
</table>
</div>

## 技术栈

| 类别 | 方案 | 版本 |
| --- | --- | --- |
| 语言 / 构建 | Kotlin Multiplatform、AGP、Gradle、Java 21 | Kotlin 2.5.0、AGP 9.5.3、Gradle 9.9.0 |
| UI | Compose Multiplatform Material3、Navigation 3 | CMP 1.13.0、Nav3 runtime 1.2.2 / ui 1.2.0 (JetBrains) |
| 架构 | MVI（UiState / Intent / Event）+ UseCase | — |
| 依赖注入 | Koin（KMP 版） | 4.2.2 |
| 网络 | Ktor Client + Kotlinx Serialization | Ktor 3.6.2（Android / JVM-OkHttp 双引擎） |
| 图片 | Coil 3（coil-network-ktor3） | 3.7.0 |
| 存储 | KeyValueStore 抽象：Android MMKV / Desktop Properties | MMKV 2.4.3 |
| 资源 | compose-resources（values / values-en 文案） | — |

SDK：`minSdk 24`、`targetSdk 36`、`compileSdk 37.1`（Compose 1.13 要求 API 37.1+）。

## 架构

每个 Feature 按 **Screen → ViewModel → UseCase → Repository** 分层：

```
┌─────────────┐     Intent      ┌─────────────┐
│   Screen    │ ───────────────►│  ViewModel  │
│  (Compose)  │ ◄───────────────│  UiState    │
└─────────────┘     Event       └──────┬──────┘
                                       │
                                       ▼
                                ┌─────────────┐
                                │   UseCase   │
                                └──────┬──────┘
                                       │
                                       ▼
                                ┌─────────────┐     Ktor      ┌──────────────┐
                                │ WanRepository│ ───────────► │ wanandroid.com│
                                └─────────────┘               └──────────────┘
```

- **ViewModel**：持有 `UiState`，接收 `Intent`，通过 `SharedFlow` 发送一次性 `Event`（导航、Toast）
- **UseCase**：封装业务逻辑，把网络 Bean 映射成 UI Model
- **WanRepository**：统一访问玩 Android API，Cookie 由 MMKV 持久化
- **导航**：Navigation 3 多 Back Stack，底部四个 Tab 各自保留返回栈

## 模块

```
ComposeWan
├── composeApp/         # KMP + CMP 共享 UI（android / jvm 两个 target）
│   ├── commonMain      # 全部页面、ViewModel、UseCase、DI、导航、composeResources 文案
│   ├── androidMain     # MainActivity + WebView / Locale / 渐变的平台实现
│   └── jvmMain         # Desktop 入口 Main.kt + 系统浏览器兜底
├── androidApp/         # Android 薄壳：Manifest、Application、启动图标、主题
├── libs/
│   ├── common/         # KMP：数据模型、KeyValueStore、日志、偏好、用户会话
│   ├── compose/        # KMP：主题、通用组件、ToastManager
│   └── network/        # KMP：Ktor 封装、WanRepository、跨平台 Cookie 存储
└── gradle/libs.versions.toml
```

## 环境要求

- Android Studio Otter 或更新版本（需支持 AGP 9）
- JDK 21
- Android SDK 37.1+（Compose 1.13 要求）
- Desktop 端无需额外工具，Windows / macOS / Linux 均可直接运行

## 运行

```bash
git clone https://github.com/zqlq4ever/ComposeWan.git
cd ComposeWan
```

Android：用 Android Studio 打开工程，同步 Gradle 后运行 `androidApp`，或命令行：

```bash
./gradlew :androidApp:installDebug
```

Desktop（Windows / macOS / Linux）：

```bash
./gradlew :composeApp:runDesktop
```

### Windows 产物

| 产物 | 命令 | 输出位置 |
| --- | --- | --- |
| MSI 安装包 + EXE 安装程序 | `./gradlew :composeApp:packageDistributionForCurrentOS` | `composeApp/build/compose/binaries/main/{msi,exe}/ComposeWan-1.0.0.*` |
| 免安装目录（内含精简 JRE，双击 `ComposeWan.exe` 即可运行） | `./gradlew :composeApp:createDistributable` | `composeApp/build/compose/binaries/main/app/ComposeWan/` |
| 单文件 Uber Jar（`java -jar` 运行，需本机 JDK） | `./gradlew :composeApp:packageUberJarForCurrentOS` | `composeApp/build/compose/jars/ComposeWan-windows-x64-1.0.0.jar` |

打包配置位于 `composeApp/build.gradle.kts` 的 `compose.desktop.application.nativeDistributions`（`packageName` / `packageVersion` / `windows`）。MSI / EXE 由 JDK 21 自带的 `jpackage` 生成，**依赖 WiX Toolset 3.x**：CMP 插件首次会从 GitHub 下载 `wix311-binaries.zip` 缓存到 `$GRADLE_USER_HOME/compose-jb/wix311.zip`。若该下载被网络拦截，可手动从 [WiX 官方 release](https://github.com/wixtoolset/wix3/releases/download/wix3112rtm/wix311-binaries.zip) 下载后放到上述路径（本机为 `D:/Develop/GradleConfig/compose-jb/wix311.zip`），或设置环境变量 `WIX_PATH` 指向解压后的 WiX 目录，插件即跳过下载。`createDistributable` 与 `packageUberJarForCurrentOS` 不需要 WiX。

Windows 使用 `gradlew.bat`。

## 接口

数据来自 [玩 Android 开放 API](https://www.wanandroid.com/blog/show/2)，Base URL：

```
https://wanandroid.com/
```

登录态通过 Cookie 维持，由跨平台 `PersistentCookiesStorage` 写入 `KeyValueStore`（Android → MMKV，Desktop → properties 文件）。

## 致谢

- [玩 Android](https://www.wanandroid.com/) 提供开放接口
- [CoolMallKotlin](https://github.com/Joker-x-dev/CoolMallKotlin) 提供架构参考

本项目仅供学习交流。
