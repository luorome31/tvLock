package com.tvlck.lock.model

/** A directional key pressed on the remote. */
enum class Direction {
    UP, RIGHT;

    companion object {
        /** Password convention: bit 1 -> RIGHT, bit 0 -> UP. */
        fun fromBit(bit: Int): Direction = if (bit == 1) RIGHT else UP
    }
}
