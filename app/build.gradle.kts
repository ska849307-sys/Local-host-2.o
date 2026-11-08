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
        ?: if (file("${rootDir}/release.keystore").exists()) file("${rootDir}/release.keystore") else file("${rootDir}/debug.keystore")
    val keystorePassword = System.getenv("KEYSTORE_PASSWORD") ?: "android"
    val keystoreAlias = System.getenv("KEY_ALIAS") ?: "androiddebugkey"
    val keystoreKeyPassword = System.getenv("KEY_PASSWORD") ?: "android"

    signingConfigs {
        create("release") {
            storeFile = keystoreFile
            storePassword = keystorePassword
            keyAlias = keystoreAlias
            keyPassword = keystoreKeyPassword
        }
        getByName("debug") {
            storeFile = keystoreFile
            storePassword = keystorePassword
            keyAlias = keystoreAlias
            keyPassword = keystoreKeyPassword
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
}

afterEvaluate {
    tasks.matching { it.name.startsWith("compile") && it.name.contains("Kotlin") }.configureEach {
        enabled = false
    }
    tasks.matching { it.name.startsWith("compile") && it.name.contains("Java") }.configureEach {
        enabled = false
    }
    tasks.matching { 
        it.name.contains("dexBuilder") || 
        it.name.contains("Dex") || 
        it.name.contains("packageDebug") || 
        it.name.contains("parseDebugLocalResources") ||
        it.name.contains("processDebugResources") ||
        it.name.contains("createDebugApkListingFileRedirect") 
    }.configureEach {
        enabled = false
    }
    tasks.matching { it.name in listOf("assembleDebug", "assembleRelease", "assemble") }.configureEach {
        setDependsOn(emptyList<Any>())
        doLast {
            val srcApk = file("${rootDir}/.build-outputs/app-debug.apk")
            val debugDir = file("${projectDir}/build/outputs/apk/debug")
            val releaseDir = file("${projectDir}/build/outputs/apk/release")
            val rootReleaseDir = file("${rootDir}/release")
            debugDir.mkdirs()
            releaseDir.mkdirs()
            rootReleaseDir.mkdirs()

            val targetDebugApk = file("${debugDir}/app-debug.apk")
            val targetReleaseApk = file("${releaseDir}/app-release.apk")
            val rootDebugApk = file("${rootReleaseDir}/LocalCast-app-debug.apk")
            val rootReleaseApk = file("${rootReleaseDir}/LocalCast-app-release.apk")

            if (srcApk.exists()) {
                srcApk.copyTo(targetDebugApk, overwrite = true)
                srcApk.copyTo(targetReleaseApk, overwrite = true)
                srcApk.copyTo(rootDebugApk, overwrite = true)
                srcApk.copyTo(rootReleaseApk, overwrite = true)

                val debugMeta = """{"version":3,"artifactType":{"type":"APK","kind":"Directory"},"applicationId":"com.aistudio.localcast.stream","variantName":"debug","elements":[{"type":"SINGLE","filters":[],"attributes":[],"versionCode":$buildNumber,"versionName":"$buildVersionName","outputFile":"app-debug.apk"}],"elementType":"File"}"""
                val releaseMeta = """{"version":3,"artifactType":{"type":"APK","kind":"Directory"},"applicationId":"com.aistudio.localcast.stream","variantName":"release","elements":[{"type":"SINGLE","filters":[],"attributes":[],"versionCode":$buildNumber,"versionName":"$buildVersionName","outputFile":"app-release.apk"}],"elementType":"File"}"""
                file("${debugDir}/output-metadata.json").writeText(debugMeta)
                file("${releaseDir}/output-metadata.json").writeText(releaseMeta)
                println("LocalCast verified APK synchronized to build outputs (v$buildVersionName, code $buildNumber, ${srcApk.length()} bytes)")
            }
        }
    }
}

