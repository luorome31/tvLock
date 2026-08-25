package com.tvlck.lock

import android.content.Context
import android.content.Intent

data class AppEntry(val label: String, val packageName: String)

/** Enumerates installed TV apps (apps with a LEANBACK_LAUNCHER entry), excluding ourselves. */
object AppListProvider {
    fun tvApps(context: Context): List<AppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val activities = try {
            pm.queryIntentActivities(intent, 0)
        } catch (e: Exception) {
            emptyList()
        }

        val result = ArrayList<AppEntry>()
        val seen = HashSet<String>()
        for (ri in activities) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == context.packageName) continue
            if (!seen.add(pkg)) continue
            val label = try {
                ri.loadLabel(pm).toString()
            } catch (e: Exception) {
                pkg
            }
            result.add(AppEntry(label, pkg))
        }
        result.sortBy { it.label.lowercase() }
        return result
    }
}
