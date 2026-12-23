package com.example.oryn.data

/** Blocks PIN entry for a while after too many wrong PINs in a row. */
data class PinLock(val wrong: Int = 0, val lockedUntil: Long = 0) {

    /** Capped at LOCK_MS so that setting the clock back cannot lock the tablet for longer. */
    fun secondsLeft(now: Long): Int =
        ((lockedUntil - now).coerceIn(0, LOCK_MS) + 999).toInt() / 1000

    fun afterWrong(now: Long): PinLock =
        if (wrong + 1 >= MAX_WRONG) PinLock(0, now + LOCK_MS) else PinLock(wrong + 1)

    companion object {
        const val MAX_WRONG = 5
        const val LOCK_MS = 30_000L
    }
}
