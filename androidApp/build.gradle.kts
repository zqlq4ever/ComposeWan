plugins {
    alias(libs.plugins.android.application)
}

// AGP 9.5.3 的 KMP library AAR 不携带 assets（AAR 内只有 classes.jar / R.txt / Manifest），
// 且 CMP 的 copyAndroidMainComposeResourcesToAndroidAssets 在该插件组合下根本不会被配置
// （outputDirectory 未赋值、也不在 Android 任务图中，目录里的 cvr 是拆分前的历史残留）。
// 因此在 application 壳里自建 Copy：把 commonMain 编译出的 .cvr 按 Android 运行时要求的
// composeResources/<packageOfResClass>/values(-en)/ 路径并入 assets，避免首帧闪退。
val composeResourceAssets = layout.buildDirectory.dir("generated/composeResourceAssets")
val copyComposeResourceAssets =
    tasks.register<Copy>("copyComposeResourceAssets") {
        dependsOn(":composeApp:prepareComposeResourcesTaskForCommonMain")
        from(rootProject.file("composeApp/build/generated/compose/resourceGenerator/preparedResources/commonMain/composeResources")) {
            into("composeResources/com.zqlq.composewan.resources")
        }
        into(composeResourceAssets)
    }

android {
    // namespace 与 composeApp（com.zqlq.composewan）错开，避免两模块 R 类全限定名冲突。
    // applicationId 保持不变，Manifest 中 Application/Activity 用全限定类名声明。
    namespace = "com.zqlq.composewan.app"
    compileSdk = 37
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.zqlq.composewan"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file("wan_compose")
            storePassword = "123456"
            keyAlias = "wan_compose"
            keyPassword = "123456"
            storeType = "PKCS12"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        buildConfig = true
    }

    // Android 运行时的 DefaultAndroidResourceReader 从 assets 读取 .cvr，
    // 路径由 compose.resources.packageOfResClass 决定，缺文件会在首帧 stringResource() 抛
    // MissingResourceException（启动即闪退）。
    sourceSets {
        getByName("main") {
            assets.srcDirs(composeResourceAssets.get().asFile)
        }
    }
}

// merge*Assets 必须在 Copy 任务之后执行；Copy 又依赖 composeApp 的 commonMain 资源准备任务，
// 因此 clean build / 改文案后都能自动重建，不依赖任何历史产物。
// 同时 lint 模型任务会把 assets 目录作为输入，Gradle 9.9 的隐式依赖校验要求显式声明。
tasks
    .matching {
        (it.name.startsWith("merge") && it.name.endsWith("Assets")) || it.name.contains("lint", ignoreCase = true)
    }.configureEach {
        dependsOn(copyComposeResourceAssets)
    }

dependencies {
    implementation(projects.composeApp)
    // themes.xml 的 parent 是 Theme.AppCompat，AAPT 链接需要 appcompat 在编译 classpath
    implementation(libs.androidx.appcompat)
    // App.kt 的 startKoin { androidContext(...) } 需要 koin-android
    implementation(libs.koin.android)
}
