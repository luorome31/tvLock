package com.tvlck.lock

import com.tvlck.lock.model.TimeInterval
import java.util.Calendar

object TimeUtil {

    fun minuteOfDay(millis: Long): Int {
        val c = Calendar.getInstance()
        c.timeInMillis = millis
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    }

    fun hourOfDay(millis: Long): Int {
        val c = Calendar.getInstance()
        c.timeInMillis = millis
        return c.get(Calendar.HOUR_OF_DAY)
    }

    /**
     * Next future minute at which any interval boundary (start or end) occurs,
     * relative to [currentMinute]. Returns null when there is nothing to schedule.
     * Pure / testable: [currentMinute] is passed explicitly to stay timezone-independent.
     */
    fun nextBoundaryMillis(intervals: List<TimeInterval>, currentMinute: Int, nowMillis: Long): Long? {
        if (intervals.isEmpty()) return null
        var best: Long? = null
        for (iv in intervals) {
            for (m in intArrayOf(iv.startMinute, iv.endMinute)) {
                val delta = (m - currentMinute + 1440) % 1440
                if (delta == 0) continue // boundary is right now; current state already reflects it
                val t = nowMillis + delta * 60_000L
                if (best == null || t < best) best = t
            }
        }
        return best
    }

    fun formatMinute(minuteOfDay: Int): String =
        String.format("%02d:%02d", minuteOfDay / 60, minuteOfDay % 60)

    fun formatTime(millis: Long): String =
        String.format("%02d:%02d", hourOfDay(millis), minuteOfDay(millis) % 60)
}
