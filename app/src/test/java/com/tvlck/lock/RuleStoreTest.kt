package com.tvlck.lock

import com.tvlck.lock.model.TimeInterval
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleStoreTest {

    @Test
    fun matches_emptyMeansUnrestricted() {
        assertTrue(RuleStore.matches(emptyList(), 0))
        assertTrue(RuleStore.matches(emptyList(), 1439))
    }

    @Test
    fun matches_singleInterval() {
        val intervals = listOf(TimeInterval(540, 1080))
        assertTrue(RuleStore.matches(intervals, 720))
        assertFalse(RuleStore.matches(intervals, 0))
        assertFalse(RuleStore.matches(intervals, 1080)) // end exclusive
    }

    @Test
    fun matches_multipleIntervals() {
        val intervals = listOf(TimeInterval(540, 720), TimeInterval(840, 1020))
        assertTrue(RuleStore.matches(intervals, 600))
        assertTrue(RuleStore.matches(intervals, 900))
        assertFalse(RuleStore.matches(intervals, 800))
        assertFalse(RuleStore.matches(intervals, 1100))
    }

    @Test
    fun serializeParse_roundTrip() {
        val intervals = listOf(TimeInterval(540, 1080), TimeInterval(0, 60))
        assertEquals(intervals, RuleStore.parse(RuleStore.serialize(intervals)))
    }

    @Test
    fun parse_emptyAndNull() {
        assertEquals(emptyList<TimeInterval>(), RuleStore.parse(null))
        assertEquals(emptyList<TimeInterval>(), RuleStore.parse(""))
    }

    @Test
    fun parse_skipsMalformed() {
        assertEquals(emptyList<TimeInterval>(), RuleStore.parse("abc"))
        assertEquals(listOf(TimeInterval(540, 1080)), RuleStore.parse("540-1080;garbage"))
    }
}
