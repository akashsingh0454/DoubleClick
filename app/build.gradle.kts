plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "io.github.doubleclick"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.doubleclick"
        // GLOBAL_ACTION_LOCK_SCREEN needs Android 9 (API 28).
        minSdk = 28
        targetSdk = 35
        versionCode = 3
        versionName = "1.2"
    }

    signingConfigs {
        // Fixed, public debug key (committed on purpose) so every CI build can be
        // installed over the previous one. Use your own key for a real release.
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

// No app dependencies on purpose: no ads, no analytics, no network, no libraries.
// JUnit is only used by the unit tests on the build machine; it isn't part of the app.
dependencies {
    testImplementation("junit:junit:4.13.2")
}
