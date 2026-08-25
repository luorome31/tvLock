package com.tvlck.lock

/**
 * Cross-component volatile state, shared between the accessibility service,
 * the lock activity, and the boundary alarm receiver.
 */
object LockSession {
    /** Package the user has unlocked for the current foreground session. */
    @Volatile var unlockedPackage: String? = null

    /** Most recently seen foreground package (excluding our own). */
    @Volatile var lastForegroundPackage: String? = null
}
