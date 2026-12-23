package com.example.oryn.data

/** Who may log in, and how long they stay logged in without a touch. */
object Login {
    const val IDLE_MS = 60_000L

    fun find(employees: List<Employee>, username: String, pin: String): Employee? =
        employees.find { it.name.trim().equals(username.trim(), ignoreCase = true) && it.pin == pin }

    fun idleLeft(lastTouch: Long, now: Long): Long = (lastTouch + IDLE_MS - now).coerceAtLeast(0)
}
