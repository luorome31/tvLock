package com.tvlck.lock

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Real-time foreground-window detector. Fires on every window state change so that
 * opening a restricted app locks it immediately (independent of the boundary alarm).
 */
class AppMonitorService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        // On (re)connect (including after reboot) re-arm the boundary alarm if we know
        // the foreground package.
        LockSession.lastForegroundPackage?.let { LockController.scheduleNext(this, it) }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg.isBlank()) return
        LockController.check(this, pkg)
    }

    override fun onInterrupt() {
    }
}
