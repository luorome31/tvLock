package com.tvlck.lock

import com.tvlck.lock.model.Direction
import java.util.Calendar

/**
 * The dynamic password rule. Pure and deterministic so both the lock screen and the
 * admin console derive the exact same sequence.
 *
 * Rule: current hour (24h, 0..23) -> fixed 5-bit binary -> directions (1->RIGHT, 0->UP).
 *   hour 8  = 01000 -> UP, RIGHT, UP, UP, UP
 *   hour 23 = 10111 -> RIGHT, UP, RIGHT, RIGHT, RIGHT
 */
object DynamicPasswordGenerator {
    const val LENGTH = 5

    fun generate(hour: Int): List<Direction> {
        require(hour in 0..23) { "hour must be 0..23, was $hour" }
        val out = ArrayList<Direction>(LENGTH)
        for (shift in (LENGTH - 1) downTo 0) {
            val bit = (hour shr shift) and 1
            out.add(Direction.fromBit(bit))
        }
        return out
    }

    fun generateNow(): List<Direction> =
        generate(Calendar.getInstance().get(Calendar.HOUR_OF_DAY))
}
