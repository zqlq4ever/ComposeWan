plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        namespace = "com.zqlq.network"
    }

    // JVM 目标：Windows 上验证 commonMain 的跨平台纯度
    jvm()

    sourceSets {
        commonMain.dependencies {
            // 引擎由各平台提供，commonMain 只用跨平台的 core / 插件
            api(libs.ktor.client.core)
            api(libs.ktor.client.content.negotiation)
            api(libs.ktor.serialization.kotlinx.json)
            api(libs.ktor.client.logging)
            api(projects.libs.common)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.android)
        }
        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
    }
}
