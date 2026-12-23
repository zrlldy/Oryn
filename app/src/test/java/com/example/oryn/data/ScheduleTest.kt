package com.example.oryn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {
    private val ten = 600
    private val today = "2026-12-22"
    private val tomorrow = "2026-12-23"
    private val booked = listOf(Booking(today, ten, ten + 60, "Ana"))

    private fun canBook(
        bookings: List<Booking> = emptyList(), day: String = today, start: Int, minutes: Int = 30, now: Int = 0,
    ) = Schedule.canBook(bookings, day, start, minutes, today, now)


    @Test
    fun bookingsCannotOverlapButCanTouch() {
        assertFalse(canBook(booked, start = ten))
        assertFalse(canBook(booked, start = ten + 30))
        assertFalse(canBook(booked, start = ten - 30, minutes = 60))
        assertTrue(canBook(booked, start = ten - 30))
        assertTrue(canBook(booked, start = ten + 60))
        assertTrue("another day", canBook(booked, day = tomorrow, start = ten))
    }

    @Test
    fun finishedSlotsAndClosedHoursCannotBeBooked() {
        assertTrue(canBook(start = ten, now = ten + 29))
        assertFalse(canBook(start = ten, now = ten + 30))
        assertFalse(canBook(start = Schedule.CLOSE - 30, minutes = 60))
        assertFalse(canBook(start = Schedule.OPEN - 30))
    }

    @Test
    fun onlyTodayAndThirteenDaysAheadCanBeBooked() {
        assertTrue(canBook(day = "2027-01-04", start = 8 * 60, now = ten))
        assertFalse(canBook(day = "2027-01-05", start = 8 * 60, now = ten))
        assertFalse(canBook(day = "2026-12-21", start = 17 * 60, now = ten))
        assertFalse(canBook(day = today, start = 9 * 60, now = ten))
        assertTrue(canBook(day = tomorrow, start = 9 * 60, now = ten))
    }

    @Test
    fun daysAreAddedAndOldSavedDaysAreRead() {
        assertEquals("2027-01-01", Schedule.addDays("2026-12-31", 1))
        assertEquals("2026-12-22", Schedule.legacyDay("2026-356"))
    }

    @Test
    fun daysAreWrittenForPeople() {
        assertEquals("Wed 23 Dec", Schedule.label(tomorrow, "EEE d MMM", java.util.Locale.US))
    }

    @Test
    fun onlyFreeTimesAreOffered() {
        val starts = Schedule.starts(booked, today, today, now = ten - 40)
        assertEquals(listOf(ten - 60, ten - 30, ten + 60), starts.take(3))
        // An hour does not fit in the last half hour before a meeting or before closing time.
        val hours = Schedule.starts(booked, today, today, now = ten - 40, minutes = 60)
        assertEquals(listOf(ten - 60, ten + 60), hours.take(2))
        assertEquals(Schedule.CLOSE - 60, hours.last())
    }

    @Test
    fun nextFreeSkipsBookingsAndClosedHours() {
        assertEquals(today to ten + 60, Schedule.nextFree(booked, today, now = ten))
        assertEquals(tomorrow to Schedule.OPEN, Schedule.nextFree(booked, today, now = Schedule.CLOSE))
        // From the day that the schedule shows.
        assertEquals(tomorrow to Schedule.OPEN, Schedule.nextFree(booked, today, now = ten, from = tomorrow))
        assertEquals(null, Schedule.nextFree(booked, today, now = ten, from = Schedule.addDays(today, Schedule.DAYS_AHEAD + 1)))
    }

    @Test
    fun comingBookingsAreInOrderWithoutEndedOnes() {
        val later = Booking(tomorrow, 9 * 60, ten, "Ben")
        assertEquals(booked + later, Schedule.coming(listOf(later) + booked, today, now = ten + 59))
        assertEquals(listOf(later), Schedule.coming(listOf(later) + booked, today, now = ten + 60))
    }

    @Test
    fun monthsStartOnSunday() {
        val december = Schedule.monthDays(today)
        assertEquals("2026-11-29", december.first())
        assertEquals("2027-01-02", december.last())
        assertEquals(28, Schedule.monthDays("2026-02-10").size)
        assertEquals(42, Schedule.monthDays("2026-08-10").size)
    }

    @Test
    fun guestsAnswerTheirInvitation() {
        val asked = booked.single().copy(guests = listOf(Guest("Ben"), Guest("Cara")))
        assertTrue(asked.invites("Ben") && asked.involves("Ben") && asked.involves("Ana"))
        val answered = asked.answer("Ben", false).answer("Cara", true)
        assertFalse(answered.invites("Ben") || answered.involves("Ben") || answered.invites("Cara"))
        assertTrue(answered.involves("Cara"))
    }

    @Test
    fun slotsShowWhoBookedThem() {
        val slots = Schedule.slots(booked, today, today, now = ten).associateBy { it.start }
        assertEquals(20, slots.size)
        assertEquals("Ana", slots.getValue(ten + 30).booking?.employee)
        assertNull(slots.getValue(ten + 60).booking)
        assertTrue(slots.getValue(ten - 30).past)
        assertFalse(slots.getValue(ten).past)
        assertFalse(Schedule.slots(booked, tomorrow, today, now = ten).any { it.past || it.booking != null })
    }

    @Test
    fun freeStretchesLeaveOutMeetingsAndFinishedTime() {
        assertEquals(listOf(Schedule.OPEN to ten, ten + 60 to Schedule.CLOSE), Schedule.free(booked, today, today, now = 0))
        assertEquals("the half hour in progress", listOf(ten - 30 to ten, ten + 60 to Schedule.CLOSE), Schedule.free(booked, today, today, now = ten - 1))
        assertEquals(emptyList<Pair<Int, Int>>(), Schedule.free(booked, today, today, now = Schedule.CLOSE))
    }

    @Test
    fun freeUntilNextBookingOrClosing() {
        assertEquals(ten, Schedule.freeUntil(booked, today, now = 500))
        assertEquals(Schedule.CLOSE, Schedule.freeUntil(booked, today, now = ten + 60))
        assertEquals(Schedule.CLOSE, Schedule.freeUntil(booked, tomorrow, now = 500))
    }

    @Test
    fun fifthWrongPinLocksForThirtySeconds() {
        var lock = PinLock()
        repeat(4) { lock = lock.afterWrong(now = 1000) }
        assertEquals(0, lock.secondsLeft(1000))
        lock = lock.afterWrong(now = 1000)
        assertEquals(30, lock.secondsLeft(1000))
        assertEquals(0, lock.secondsLeft(31_000))
        assertEquals("clock set back", 30, lock.secondsLeft(-1_000_000))
    }
}