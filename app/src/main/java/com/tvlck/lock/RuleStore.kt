package com.tvlck.lock

import android.content.Context
import android.content.SharedPreferences
import com.tvlck.lock.model.TimeInterval

/**
 * Persists per-app allowed intervals and answers "is this package allowed right now?".
 *
 * Storage: SharedPreferences with one key per package name holding a compact
 * "start-end;start-end" string, plus a reserved key for the global enable switch.
 * Uses a plain text format (no org.json) so serialization stays unit-testable on the JVM.
 */
class RuleStore(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getIntervals(packageName: String): List<TimeInterval> =
        parse(prefs.getString(packageName, null))

    fun setIntervals(packageName: String, intervals: List<TimeInterval>) {
        val e = prefs.edit()
        if (intervals.isEmpty()) e.remove(packageName) else e.putString(packageName, serialize(intervals))
        e.apply()
    }

    fun packagesWithRules(): List<String> =
        prefs.all.keys.filter { it != KEY_ENABLED }

    /** true if unrestricted (no rule) or any interval contains the minute. */
    fun isAllowed(packageName: String, minuteOfDay: Int): Boolean =
        matches(getIntervals(packageName), minuteOfDay)

    fun isEnabled(): Boolean = prefs.getBoolean(KEY_ENABLED, true)

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    companion object {
        private const val PREFS = "tvlck_rules"
        private const val KEY_ENABLED = "__enabled__"

        /** Pure: empty intervals -> unrestricted; else any containing interval. */
        fun matches(intervals: List<TimeInterval>, minuteOfDay: Int): Boolean =
            intervals.isEmpty() || intervals.any { it.contains(minuteOfDay) }

        fun serialize(intervals: List<TimeInterval>): String =
            intervals.joinToString(";") { "${it.startMinute}-${it.endMinute}" }

        fun parse(s: String?): List<TimeInterval> {
            if (s.isNullOrBlank()) return emptyList()
            val out = ArrayList<TimeInterval>()
            for (part in s.split(';')) {
                val parts = part.split('-')
                if (parts.size != 2) continue
                val start = parts[0].toIntOrNull() ?: continue
                val end = parts[1].toIntOrNull() ?: continue
                try {
                    out.add(TimeInterval(start, end))
                } catch (e: IllegalArgumentException) {
                    // skip malformed entry
                }
            }
            return out
        }
    }
}
