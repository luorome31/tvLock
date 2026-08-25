package com.tvlck.lock.model

/**
 * A daily allowed time window, in minutes-of-day (0..1439).
 *
 * Semantics: [startMinute, endMinute) — start inclusive, end exclusive.
 * First version does not support intervals crossing midnight (start < end required).
 */
data class TimeInterval(val startMinute: Int, val endMinute: Int) {
    init {
        require(startMinute in 0..1439) { "startMinute out of range: $startMinute" }
        require(endMinute in 0..1439) { "endMinute out of range: $endMinute" }
        require(startMinute < endMinute) { "interval must satisfy start < end (no crossing midnight): $startMinute-$endMinute" }
    }

    fun contains(minuteOfDay: Int): Boolean = minuteOfDay >= startMinute && minuteOfDay < endMinute
}
