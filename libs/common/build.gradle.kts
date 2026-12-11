plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    // Android 目标由 AGP 的 KMP library 插件提供，编译任务为 compileAndroidMain
    android {
        namespace = "com.zqlq.common"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
    }

    // JVM 目标：Windows 上即可编译，用来验证 commonMain 的跨平台纯度
    jvm()

    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
            api(libs.kotlinx.serialization.json)
            // 跨平台 KV 存储：no-arg 模块提供 Settings() 工厂，两端共用一份实现
            implementation(libs.multiplatform.settings.no.arg)
        }
        androidMain.dependencies {
            api(libs.kotlinx.coroutines.android)
        }
    }
}
