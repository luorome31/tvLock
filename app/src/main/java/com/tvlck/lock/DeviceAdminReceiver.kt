package com.tvlck.lock

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

/**
 * Device Owner receiver. Provisioned once via ADB:
 *   adb shell dpm set-device-owner com.tvlck.lock/.DeviceAdminReceiver
 *
 * While device owner, we force automatic (network) time so the clock — and therefore the
 * dynamic password and the allowed intervals — can't be cheated by changing system time.
 */
class DeviceAdminReceiver : DeviceAdminReceiver() {

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        applyPolicies(context)
    }

    companion object {
        fun component(context: Context): ComponentName =
            ComponentName(context, DeviceAdminReceiver::class.java)

        fun isDeviceOwner(context: Context): Boolean {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            return dpm.isDeviceOwnerApp(context.packageName)
        }

        fun applyPolicies(context: Context) {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = component(context)
            if (!dpm.isAdminActive(admin)) return
            try {
                // Device-owner only: force automatic time.
                dpm.setAutoTimeRequired(admin, true)
            } catch (_: Exception) {
            }
        }
    }
}
