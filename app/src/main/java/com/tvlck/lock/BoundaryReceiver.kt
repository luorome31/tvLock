package com.tvlck.lock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fires exactly at an interval boundary; re-checks the foreground app and re-arms. */
class BoundaryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pkg = LockSession.lastForegroundPackage ?: return
        LockController.check(context, pkg)
        LockController.scheduleNext(context, pkg)
    }
}
