package com.example.localcast.admin

import android.app.admin.DeviceAdminReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * Device Admin receiver used by Android TV Device Owner mode so LocalCast can genuinely
 * hide and unhide selected TV apps from the Android TV system launcher via
 * DevicePolicyManager.setApplicationHidden().
 */
class LocalCastDeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "LocalCast Device Admin enabled")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.i(TAG, "LocalCast Device Admin disabled")
    }

    companion object {
        private const val TAG = "LocalCastDeviceAdmin"

        fun getComponentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, LocalCastDeviceAdminReceiver::class.java)
    }
}
