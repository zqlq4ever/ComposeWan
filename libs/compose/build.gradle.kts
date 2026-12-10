plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.compose.multiplatform)
}

kotlin {
    android {
        namespace = "com.zqlq.compose"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
    }

    // JVM 目标：Windows 上验证 commonMain 的跨平台纯度
    jvm()


    sourceSets {
        commonMain.dependencies {
            // CMP 1.13 废弃了 compose.runtime / compose.material3 等访问器，
            // 且不存在 org.jetbrains.compose:compose-bom，因此显式写坐标。
            // 源码 import 仍是 androidx.compose.*（CMP 在 Android 上复用 androidx 产物）。
            api(libs.jetbrains.compose.runtime)
            api(libs.jetbrains.compose.foundation)
            api(libs.jetbrains.compose.material3)
            api(libs.jetbrains.compose.ui)
            api(libs.jetbrains.compose.ui.tooling.preview)
            api(libs.jetbrains.compose.material.icons.core)
            api(libs.jetbrains.compose.material.icons.extended)
            // Toast 的 StringResource 解析需要 components-resources，api 暴露给下游
            api(libs.jetbrains.compose.components.resources)
            api(projects.libs.common)
        }
        androidMain.dependencies {
            // 平台实现自用：Activity / Context 扩展与 lifecycle 收集 API
            api(libs.androidx.core.ktx)
            api(libs.androidx.activity.compose)
            implementation(libs.jetbrains.lifecycle.runtime.compose)
        }
    }
}
