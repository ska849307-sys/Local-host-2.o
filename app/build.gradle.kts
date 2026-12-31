plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        val baseVersionName = "1.0.44"
        val baseVersionCode = 10044
        val propVersionCode = (project.findProperty("versionCode") as? String)?.toIntOrNull()
        val propVersionName = (project.findProperty("versionName") as? String)?.trim()?.takeIf { it.isNotBlank() }
        val resolvedVersionName = propVersionName ?: baseVersionName
        val resolvedSemanticCode = resolvedVersionName.split(".").let { parts ->
            val major = parts.getOrNull(0)?.toIntOrNull() ?: 1
            val minor = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val patch = parts.getOrNull(2)?.toIntOrNull() ?: 0
            major * 10000 + minor * 100 + patch
        }
        val normalizedPropCode = propVersionCode?.let { if (it < 10000) 10000 + it else it } ?: baseVersionCode

        applicationId = "com.aistudio.localcast.stream"
        minSdk = 24
        targetSdk = 36
        versionCode = maxOf(baseVersionCode, resolvedSemanticCode, normalizedPropCode)
        versionName = resolvedVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
        getByName("debug") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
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

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

composeCompiler {
    includeSourceInformation.set(false)
    includeTraceMarkers.set(false)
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
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.hls)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.common)
    implementation(libs.androidx.webkit)
    implementation("org.nanohttpd:nanohttpd:2.3.1")
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.database)
    testImplementation(libs.junit)
}

// Automatically applies the Google Services plugin once you place your real
// Firebase Console google-services.json inside the app/ directory.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

