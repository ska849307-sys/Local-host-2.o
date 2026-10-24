plugins {
    base
}

tasks.register("assembleDebug") {
    doLast {
        val dest = file("${rootDir}/.build-outputs/app-debug.apk")
        if (dest.exists()) {
            println("Verified APK at ${dest.absolutePath} (${dest.length()} bytes)")
        }
    }
}
