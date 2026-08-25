package com.tvlck.lock

import com.tvlck.lock.model.Direction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DynamicPasswordGeneratorTest {

    private fun dirs(vararg d: Direction): List<Direction> = d.toList()

    @Test
    fun hour0_isAllUp() {
        assertEquals(
            dirs(Direction.UP, Direction.UP, Direction.UP, Direction.UP, Direction.UP),
            DynamicPasswordGenerator.generate(0)
        )
    }

    @Test
    fun hour8_matchesBinary01000() {
        assertEquals(
            dirs(Direction.UP, Direction.RIGHT, Direction.UP, Direction.UP, Direction.UP),
            DynamicPasswordGenerator.generate(8)
        )
    }

    @Test
    fun hour23_matchesBinary10111() {
        assertEquals(
            dirs(Direction.RIGHT, Direction.UP, Direction.RIGHT, Direction.RIGHT, Direction.RIGHT),
            DynamicPasswordGenerator.generate(23)
        )
    }

    @Test
    fun hour16_matchesBinary10000() {
        assertEquals(
            dirs(Direction.RIGHT, Direction.UP, Direction.UP, Direction.UP, Direction.UP),
            DynamicPasswordGenerator.generate(16)
        )
    }

    @Test
    fun allHours_haveLength5() {
        for (h in 0..23) {
            assertEquals(5, DynamicPasswordGenerator.generate(h).size)
        }
    }

    @Test
    fun outOfRange_throws() {
        assertThrows(IllegalArgumentException::class.java) { DynamicPasswordGenerator.generate(24) }
        assertThrows(IllegalArgumentException::class.java) { DynamicPasswordGenerator.generate(-1) }
    }
}
