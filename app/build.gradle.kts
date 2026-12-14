plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.cloudpos.customerdisplaydemo"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cloudpos.customerdisplaydemo"
        minSdk = 23
        targetSdk = 35
        versionCode = 8
        versionName = "1.8"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        aidl = true
    }

    // 纯 Java 项目，关闭 AGP 9 内置 Kotlin，避免自动附带 kotlin-stdlib
    enableKotlin = false
}

dependencies {
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))
}