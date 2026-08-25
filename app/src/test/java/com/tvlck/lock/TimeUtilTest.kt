package com.tvlck.lock

import com.tvlck.lock.model.TimeInterval
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimeUtilTest {

    @Test
    fun nextBoundary_emptyReturnsNull() {
        assertNull(TimeUtil.nextBoundaryMillis(emptyList(), 0, 0L))
    }

    @Test
    fun nextBoundary_fromStartOfDay() {
        val intervals = listOf(TimeInterval(540, 1080))
        assertEquals(540 * 60_000L, TimeUtil.nextBoundaryMillis(intervals, 0, 0L))
    }

    @Test
    fun nextBoundary_oneMinuteBeforeStart() {
        val intervals = listOf(TimeInterval(540, 1080))
        assertEquals(60_000L, TimeUtil.nextBoundaryMillis(intervals, 539, 0L))
    }

    @Test
    fun nextBoundary_atEnd_wrapsToNextDayStart() {
        val intervals = listOf(TimeInterval(540, 1080))
        // at 18:00 (end exclusive -> disallowed), next is tomorrow 09:00 = 900 min later
        assertEquals(900 * 60_000L, TimeUtil.nextBoundaryMillis(intervals, 1080, 0L))
    }

    @Test
    fun nextBoundary_midInterval_nextIsEnd() {
        val intervals = listOf(TimeInterval(540, 1080))
        assertEquals(360 * 60_000L, TimeUtil.nextBoundaryMillis(intervals, 720, 0L))
    }

    @Test
    fun nextBoundary_multiple_picksEarliest() {
        val intervals = listOf(TimeInterval(540, 720), TimeInterval(840, 1020))
        assertEquals(40 * 60_000L, TimeUtil.nextBoundaryMillis(intervals, 500, 0L))
    }
}
