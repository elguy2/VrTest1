plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.meta.spatial.plugin") version "0.13.0"
}

android {
    namespace = "com.example.questplayer"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.example.questplayer"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "0.2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation("com.meta.spatial:meta-spatial-sdk:0.13.0")
    implementation("com.meta.spatial:meta-spatial-sdk-toolkit:0.13.0")
    implementation("com.meta.spatial:meta-spatial-sdk-vr:0.13.0")
    implementation("androidx.media3:media3-exoplayer:1.4.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
}
