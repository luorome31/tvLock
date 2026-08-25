package com.tvlck.lock.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeIntervalTest {

    private val iv = TimeInterval(540, 1080) // 09:00-18:00

    @Test
    fun contains_startInclusive() {
        assertTrue(iv.contains(540))
    }

    @Test
    fun contains_endExclusive() {
        assertFalse(iv.contains(1080))
    }

    @Test
    fun contains_inside() {
        assertTrue(iv.contains(720))
    }

    @Test
    fun contains_beforeStart() {
        assertFalse(iv.contains(539))
    }

    @Test
    fun rejects_crossMidnight() {
        assertThrows(IllegalArgumentException::class.java) { TimeInterval(1080, 540) }
    }

    @Test
    fun rejects_outOfRange() {
        assertThrows(IllegalArgumentException::class.java) { TimeInterval(-1, 100) }
        assertThrows(IllegalArgumentException::class.java) { TimeInterval(0, 1440) }
    }
}
