plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "pt.retrogames.colortvgame6"
    compileSdk = 30

    defaultConfig {
        applicationId = "pt.retrogames.colortvgame6"
        minSdk = 23
        targetSdk = 30
        versionCode = 3
        versionName = "0.3.0-sdk30"
    }
}
