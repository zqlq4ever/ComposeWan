import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.zqlq.composewan"
        compileSdk {
            version =
                release(37) {
                    minorApiLevel = 2
                }
        }
        minSdk = 24
    }

    // JVM/Desktop 是 Android 之外的第二端，Windows 上可直接运行与验证
    jvm()

    // CMP 的 BackHandler 由 libs:compose 的 PlatformBackHandler 封装（Android 走原 activity 实现）
    compilerOptions {
        optIn.add("kotlin.ExperimentalStdlibApi")
    }

    sourceSets {
        commonMain.dependencies {
            api(projects.libs.network)
            api(projects.libs.compose)

            // KMP 版 lifecycle / navigation3（源码 import 保持 androidx.* 不变）
            implementation(libs.jetbrains.lifecycle.viewmodel)
            implementation(libs.jetbrains.lifecycle.viewmodel.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
            implementation(libs.jetbrains.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.navigation3.runtime)
            implementation(libs.jetbrains.navigation3.ui)

            // KMP 版 koin
            implementation(libs.koin.compose.cmp)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.koin.core.viewmodel)

            // Coil（网络层走 ktor3，与 libs:network 统一）
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor3)

            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            // Compose Unstyled 是 KMP 聚合模块，滚动条等基础组件在 commonMain 使用
            implementation(libs.compose.unstyled)
        }
        androidMain.dependencies {
            // MainActivity 继承 AppCompatActivity、LocaleHelper 用 AppCompatDelegate
            api(libs.androidx.appcompat)
            implementation(libs.composemeshgradient)
        }
        jvmMain.dependencies {
            // Compose Desktop 运行时（singleWindowApplication / Skiko / 窗口管理）
            implementation(libs.jetbrains.compose.desktop)
        }
    }
}

compose.desktop {
    application {
        mainClass = "com.zqlq.composewan.MainKt"

        nativeDistributions {
            // Windows 安装包格式；MSI / EXE 由 jpackage 生成，需要 WiX Toolset 3.x
            targetFormats(TargetFormat.Msi, TargetFormat.Exe)
            packageName = "ComposeWan"
            packageVersion = "1.0.0"
            description = "WanAndroid client built with Kotlin Multiplatform + Compose Multiplatform"
            vendor = "zqlq"
            windows {
                menu = true
                shortcut = true
                dirChooser = true
                perUserInstall = true
                // 固定 UUID，保证后续版本能覆盖安装而不是并列安装
                upgradeUuid = "87dab171-5d35-435a-aae3-8dfe049ff196"
            }
        }
    }
}

tasks.register<JavaExec>("runDesktop") {
    group = "application"
    description = "启动 Compose Desktop 应用（Windows / macOS / Linux）"
    val jvmMainCompilation =
        kotlin.targets
            .getByName("jvm")
            .compilations
            .getByName("main")
    classpath = jvmMainCompilation.runtimeDependencyFiles!! + jvmMainCompilation.output.allOutputs
    mainClass.set("com.zqlq.composewan.MainKt")
}

compose.resources {
    packageOfResClass = "com.zqlq.composewan.resources"
    generateResClass = always
}
