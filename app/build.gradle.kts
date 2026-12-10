plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.zqlq.composewan"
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
        compose = true
        buildConfig = true
    }
}

dependencies {
    api(projects.libs.network)
    api(projects.libs.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.composemeshgradient)
}
