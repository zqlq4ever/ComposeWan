<div align="center">

# ComposeWan

A [WanAndroid](https://www.wanandroid.com/) client built with Kotlin Multiplatform + Compose Multiplatform (Android / Desktop)

An open-source learning project for Compose Multiplatform, Navigation 3, Koin, and Ktor. All UI and business logic live in `composeApp/commonMain`, shared by Android and Desktop. Architecture inspired by [CoolMallKotlin](https://github.com/Joker-x-dev/CoolMallKotlin).

[简体中文](README.md) | English

[📥 Download APK](https://www.pgyer.com/composewan)

<img src="screenshots/QRCode_1400.png" width="180" alt="Download QR code"/>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?logo=kotlin)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/CMP-1.13.0-4285F4?logo=jetpackcompose)](https://www.jetbrains.com/lp/compose-multiplatform/)
[![AGP](https://img.shields.io/badge/AGP-9.5.3-3DDC84?logo=android)](https://developer.android.com/build)
[![Gradle](https://img.shields.io/badge/Gradle-9.9.0-02303A?logo=gradle)](https://gradle.org/)
[![minSdk](https://img.shields.io/badge/minSdk-24-green)](https://developer.android.com/google/play/requirements/target-sdk)

</div>

## Features

- **Home**: Banner + article list, pull-to-refresh / load-more, article collect
- **Hot**: Search hot keys and frequently used websites
- **System**: Knowledge tree categories, browse articles in child categories
- **Search**: Search articles by keyword
- **Login / Register**: WanAndroid account login with persistent cookies
- **Mine**: User info, collected articles, About, and Settings
- **Settings**: Chinese / English locale, light / dark / follow system, purple / blue / green / orange skins, account management
- **Article detail**: Open links in a built-in WebView

## Screenshots

<div align="center">
<table>
  <tr>
    <td><img src="screenshots/首页.png" width="240" alt="Home"/></td>
    <td><img src="screenshots/热点.png" width="240" alt="Hot"/></td>
    <td><img src="screenshots/体系.png" width="240" alt="System"/></td>
  </tr>
  <tr>
    <td align="center">Home</td>
    <td align="center">Hot</td>
    <td align="center">System</td>
  </tr>
  <tr>
    <td><img src="screenshots/搜索.png" width="240" alt="Search"/></td>
    <td><img src="screenshots/文章详情.png" width="240" alt="Article detail"/></td>
    <td><img src="screenshots/我的.png" width="240" alt="Mine"/></td>
  </tr>
  <tr>
    <td align="center">Search</td>
    <td align="center">Article detail</td>
    <td align="center">Mine</td>
  </tr>
  <tr>
    <td><img src="screenshots/收藏.png" width="240" alt="Collect"/></td>
    <td><img src="screenshots/关于.png" width="240" alt="About"/></td>
    <td><img src="screenshots/换肤.png" width="240" alt="Theme"/></td>
  </tr>
  <tr>
    <td align="center">Collect</td>
    <td align="center">About</td>
    <td align="center">Theme</td>
  </tr>
</table>
</div>

## Tech Stack

| Category | Choice | Version |
| --- | --- | --- |
| Language / Build | Kotlin Multiplatform, AGP, Gradle, Java 21 | Kotlin 2.5.0, AGP 9.5.3, Gradle 9.9.0 |
| UI | Compose Multiplatform Material3, Navigation 3 | CMP 1.13.0, Nav3 runtime 1.2.2 / ui 1.2.0 (JetBrains) |
| Architecture | MVI (UiState / Intent / Event) + UseCase | — |
| DI | Koin (KMP artifacts) | 4.2.2 |
| Network | Ktor Client + Kotlinx Serialization | Ktor 3.6.2 (Android / JVM-OkHttp engines) |
| Image | Coil 3 (coil-network-ktor3) | 3.7.0 |
| Storage | KeyValueStore abstraction: Android MMKV / Desktop Properties | MMKV 2.4.3 |
| Resources | compose-resources (values / values-en strings) | — |

SDK: `minSdk 24`, `targetSdk 36`, `compileSdk 37.1` (required by Compose 1.13).

## Architecture

Each feature is layered as **Screen → ViewModel → UseCase → Repository**:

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

- **ViewModel**: Holds `UiState`, accepts `Intent`, emits one-shot `Event`s via `SharedFlow` (navigation, toast)
- **UseCase**: Encapsulates business logic and maps network beans to UI models
- **WanRepository**: Single entry for WanAndroid APIs; cookies persist in MMKV
- **Navigation**: Navigation 3 with multiple back stacks; each of the four bottom tabs keeps its own stack

## Modules

```
ComposeWan
├── composeApp/         # KMP + CMP shared UI (android / jvm targets)
│   ├── commonMain      # Screens, ViewModels, UseCases, DI, navigation, composeResources
│   ├── androidMain     # MainActivity + WebView / Locale / gradient platform impls
│   └── jvmMain         # Desktop Main.kt + system-browser fallback
├── androidApp/         # Thin Android shell: Manifest, Application, launcher icons, theme
├── libs/
│   ├── common/         # KMP: models, KeyValueStore, logging, prefs, user session
│   ├── compose/        # KMP: theme, shared components, ToastManager
│   └── network/        # KMP: Ktor wrapper, WanRepository, cross-platform cookie storage
└── gradle/libs.versions.toml
```

## Requirements

- Android Studio Otter or newer (AGP 9 support required)
- JDK 21
- Android SDK 37.1+ (required by Compose 1.13)
- Desktop needs no extra tooling; runs on Windows / macOS / Linux

## Run

```bash
git clone https://github.com/zqlq4ever/ComposeWan.git
cd ComposeWan
```

Android: open the project in Android Studio, sync Gradle, then run `androidApp`, or from the command line:

```bash
./gradlew :androidApp:installDebug
```

Desktop (Windows / macOS / Linux):

```bash
./gradlew :composeApp:runDesktop
```

### Windows artifacts

| Artifact | Command | Output |
| --- | --- | --- |
| MSI installer + EXE installer | `./gradlew :composeApp:packageDistributionForCurrentOS` | `composeApp/build/compose/binaries/main/{msi,exe}/ComposeWan-1.0.0.*` |
| Portable app dir (bundled JRE, launch `ComposeWan.exe` directly) | `./gradlew :composeApp:createDistributable` | `composeApp/build/compose/binaries/main/app/ComposeWan/` |
| Single Uber Jar (`java -jar`, requires a local JDK) | `./gradlew :composeApp:packageUberJarForCurrentOS` | `composeApp/build/compose/jars/ComposeWan-windows-x64-1.0.0.jar` |

Packaging settings live in `compose.desktop.application.nativeDistributions` in `composeApp/build.gradle.kts` (`packageName` / `packageVersion` / `windows`). MSI / EXE are produced by the `jpackage` shipped with JDK 21 and **require WiX Toolset 3.x**: the CMP plugin downloads `wix311-binaries.zip` from GitHub into `$GRADLE_USER_HOME/compose-jb/wix311.zip` on first run. If that download is blocked, fetch the [official WiX release](https://github.com/wixtoolset/wix3/releases/download/wix3112rtm/wix311-binaries.zip) manually and place it at that path (on this machine: `D:/Develop/GradleConfig/compose-jb/wix311.zip`), or set the `WIX_PATH` environment variable to an extracted WiX directory; the plugin then skips downloading. `createDistributable` and `packageUberJarForCurrentOS` do not need WiX.

On Windows, use `gradlew.bat`.

## API

Data comes from the [WanAndroid open API](https://www.wanandroid.com/blog/show/2). Base URL:

```
https://www.wanandroid.com/
```

Login state is kept via cookies, stored through `PersistentCookiesStorage` into `KeyValueStore` (Android → MMKV, Desktop → properties file).

## Acknowledgments

- [WanAndroid](https://www.wanandroid.com/) for the public API
- [CoolMallKotlin](https://github.com/Joker-x-dev/CoolMallKotlin) for architecture reference

This project is for learning and discussion only.
