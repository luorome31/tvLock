package com.tvlck.lock

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build

/**
 * Single place for the "should this foreground package be locked?" decision and for
 * arming the boundary alarm. Called by both the accessibility service (window events)
 * and the boundary alarm receiver.
 */
object LockController {

    private const val ACTION_BOUNDARY = "com.tvlck.lock.ACTION_BOUNDARY"

    fun check(context: Context, pkg: String) {
        if (pkg == context.packageName) return
        LockSession.lastForegroundPackage = pkg

        if (isWhitelisted(context, pkg)) {
            resetUnlockIfLeft(pkg)
            scheduleNext(context, pkg)
            return
        }

        val store = RuleStore(context)
        if (!store.isEnabled()) return

        val nowMinute = TimeUtil.minuteOfDay(System.currentTimeMillis())
        val allowed = store.isAllowed(pkg, nowMinute)
        if (allowed) {
            resetUnlockIfLeft(pkg)
        } else if (LockSession.unlockedPackage != pkg) {
            launchLock(context, pkg)
        }
        scheduleNext(context, pkg)
    }

    private fun resetUnlockIfLeft(pkg: String) {
        val u = LockSession.unlockedPackage
        if (u != null && u != pkg) LockSession.unlockedPackage = null
    }

    private fun launchLock(context: Context, pkg: String) {
        val intent = Intent(context, LockActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            .putExtra(LockActivity.EXTRA_PACKAGE, pkg)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }

    /** Whitelist: system apps, the home launcher(s), and unknown packages are never locked. */
    fun isWhitelisted(context: Context, pkg: String): Boolean {
        val pm = context.packageManager
        try {
            val info = pm.getApplicationInfo(pkg, 0)
            if (info.flags and ApplicationInfo.FLAG_SYSTEM != 0) return true
        } catch (e: Exception) {
            return true // unknown package -> treat as whitelisted to avoid locking everything
        }
        return homePackages(pm).contains(pkg)
    }

    private fun homePackages(pm: PackageManager): Set<String> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return try {
            pm.queryIntentActivities(intent, 0).mapNotNull { it.activityInfo?.packageName }.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    /** Arm (or cancel) the exact alarm for the next interval boundary of [pkg]. */
    fun scheduleNext(context: Context, pkg: String) {
        val store = RuleStore(context)
        val intervals = store.getIntervals(pkg)
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val next = TimeUtil.nextBoundaryMillis(intervals, TimeUtil.minuteOfDay(now), now)
        if (next == null) {
            alarm.cancel(boundaryPi(context))
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, boundaryPi(context))
        } else {
            alarm.setExact(AlarmManager.RTC_WAKEUP, next, boundaryPi(context))
        }
    }

    private fun boundaryPi(context: Context): PendingIntent {
        val intent = Intent(context, BoundaryReceiver::class.java).setAction(ACTION_BOUNDARY)
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
