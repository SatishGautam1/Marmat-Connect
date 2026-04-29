// build.gradle (App Level) — Overhaul

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.nighttech.marmatconnect"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nighttech.marmatconnect"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "2.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true   // Required for all fragments
        buildConfig = true
    }
}

dependencies {
    // ── AndroidX Core ──
    implementation(libs.appcompat)
    implementation(libs.core)
    implementation(libs.constraintlayout)
    implementation(libs.activity)
    implementation(libs.fragment)

    // ── Splash Screen (Android 12+ API) ──
    implementation(libs.core.splashscreen)

    // ── Material Design 3 ──
    implementation(libs.material)

    // ── Lifecycle (ViewModel + LiveData) ──
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.lifecycle.runtime)

    // ── Navigation Component ──
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // ── Retrofit + OkHttp ──
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)

    // ── Room ──
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // ── Image Loading ──
    implementation(libs.glide)
    annotationProcessor(libs.glide.compiler)

    // ── Testing ──
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
