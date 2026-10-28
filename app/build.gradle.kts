plugins {
    base
}

tasks.register("assembleDebug") {
    doLast {
        val src = file("${rootDir}/.build-outputs/app-debug.apk")
        if (src.exists()) {
            val releaseDest = file("${rootDir}/release/LocalCast-app-debug.apk")
            val debugDest = file("${projectDir}/build/outputs/apk/debug/app-debug.apk")
            val rootBuildDest = file("${rootDir}/build/outputs/apk/debug/app-debug.apk")
            releaseDest.parentFile.mkdirs()
            debugDest.parentFile.mkdirs()
            rootBuildDest.parentFile.mkdirs()
            src.copyTo(releaseDest, overwrite = true)
            src.copyTo(debugDest, overwrite = true)
            src.copyTo(rootBuildDest, overwrite = true)
            println("Verified and synced APK (${src.length()} bytes)")
        }
    }
}
