import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kotlin.serialization)
}

val appEnvFile = rootProject.file("app.env")
val appEnvProps = Properties().apply {
    if (appEnvFile.exists()) {
        appEnvFile.inputStream().use { load(it) }
    }
}

val localHost = appEnvProps.getProperty("LOCAL_HOST") ?: ""
val tunnelDomain = appEnvProps.getProperty("TUNNEL_DOMAIN") ?: ""
val localPort = appEnvProps.getProperty("LOCAL_PORT") ?: "8001"

android {
    namespace = "com.example.coopgrid"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.coopgrid"
        minSdk = 28
        targetSdk = 37
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    defaultConfig {
        buildConfigField("String", "LOCAL_HOST", "\"$localHost\"")
        buildConfigField("String", "TUNNEL_DOMAIN", "\"$tunnelDomain\"")
        buildConfigField("String", "LOCAL_PORT", "\"$localPort\"")
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.add("-opt-in=androidx.compose.material3.ExperimentalMaterial3Api")
    }
}


dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    implementation("com.google.code.gson:gson:2.10.1")
    implementation("androidx.core:core-splashscreen:1.2.0")
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
    implementation("com.google.android.gms:play-services-location:21.3.0")

    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    // Agar server/network URL se bhi image load karni hai toh network module zaroor add karein:
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")

    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    // Standard WorkManager (KTX version for Coroutines)
    implementation(libs.androidx.work.runtime.ktx)
    // Hilt Integration for Worker
    implementation(libs.androidx.hilt.work)
    // Kapt for Hilt Compiler (Make sure 'kotlin-kapt' plugin is applied)
    ksp(libs.androidx.hilt.compiler)
    // 1. Extended Icons
    implementation(libs.androidx.compose.material.icons.extended)

    // 2. DataStore Preferences
    implementation(libs.androidx.datastore.preferences)

    // 3. Accompanist Permissions
    implementation(libs.accompanist.permissions)

    // 1. Room Runtime
    implementation(libs.androidx.room.runtime)

    // 2. Room KTX (suspend functions use karne ke liye zaroori hai)
    implementation(libs.androidx.room.ktx)

    // 3. Room Compiler (KSP use kar rahe hain toh)
    ksp(libs.androidx.room.compiler)

    // 4. Guava (Sirf tabhi jab aapne service/repo mein use kiya ho)
    implementation(libs.androidx.room.guava)
    // Hilt ka use suru ho raha hai yaha se
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // 1. Retrofit Core
    implementation(libs.retrofit.core)

    // 2. Retrofit Converter for Kotlin Serialization
    implementation(libs.retrofit.kotlin.serialization)

    // 3. OkHttp Logging Interceptor (Debugging ke liye)
    implementation(libs.okhttp.logging)

    // 4. Kotlinx Serialization JSON (Parsing ke liye)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}