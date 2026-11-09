import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val buildNumber = (project.findProperty("versionCode") as? String)?.toIntOrNull()
    ?: System.getenv("BUILD_NUMBER")?.toIntOrNull()
    ?: System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull()
    ?: 1

val buildVersionName = (project.findProperty("versionName") as? String)
    ?: System.getenv("VERSION_NAME")
    ?: "1.0.$buildNumber"

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.localcast.stream"
        minSdk = 24
        targetSdk = 34
        versionCode = buildNumber
        versionName = buildVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val keystoreFile = System.getenv("KEYSTORE_FILE")?.let { file(it) }
        ?: if (file("${rootDir}/release.keystore").exists()) {
            file("${rootDir}/release.keystore")
        } else if (file("${rootDir}/debug.keystore").exists()) {
            file("${rootDir}/debug.keystore")
        } else if (file("${rootDir}/debug.keystore.base64").exists()) {
            // Auto-restore debug.keystore from permanent base64 if running in CI or fresh clone
            try {
                val b64 = file("${rootDir}/debug.keystore.base64").readText().trim()
                val decoded = Base64.getMimeDecoder().decode(b64)
                val target = file("${rootDir}/debug.keystore")
                target.writeBytes(decoded)
                target
            } catch (_: Exception) {
                file("${rootDir}/debug.keystore")
            }
        } else {
            file("${rootDir}/debug.keystore")
        }
    val keystorePassword = System.getenv("KEYSTORE_PASSWORD") ?: "android"
    val keystoreAlias = System.getenv("KEY_ALIAS") ?: "androiddebugkey"
    val keystoreKeyPassword = System.getenv("KEY_PASSWORD") ?: "android"

    signingConfigs {
        create("release") {
            storeFile = keystoreFile
            storePassword = keystorePassword
            keyAlias = keystoreAlias
            keyPassword = keystoreKeyPassword
            enableV1Signing = true
            enableV2Signing = true
        }
        getByName("debug") {
            storeFile = keystoreFile
            storePassword = keystorePassword
            keyAlias = keystoreAlias
            keyPassword = keystoreKeyPassword
            enableV1Signing = true
            enableV2Signing = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.coil.compose)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation("androidx.media3:media3-exoplayer:1.5.1")
    implementation("androidx.media3:media3-ui:1.5.1")
    implementation("androidx.media3:media3-common:1.5.1")
}

// afterEvaluate removed to test native Gradle assembleRelease

