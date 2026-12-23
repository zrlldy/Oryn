package com.example.oryn.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** Days are yyyy-MM-dd, so they sort as text. Times are minutes since midnight. */
data class Booking(
    val day: String, val start: Int, val end: Int, val employee: String,
    val subject: String = "", val guests: List<Guest> = emptyList(), val agenda: List<AgendaItem> = emptyList(),
    val description: String = "", val files: List<MeetingFile> = emptyList(),
) {
    fun invites(name: String) = guests.any { it.name == name && it.accepted == null }

    /** [name] booked it, or is a guest who did not reject it. */
    fun involves(name: String) = employee == name || guests.any { it.name == name && it.accepted != false }

    fun answer(name: String, accepted: Boolean) =
        copy(guests = guests.map { if (it.name == name) it.copy(accepted = accepted) else it })
}

/** [accepted] is null until the guest answers. */
data class Guest(val name: String, val accepted: Boolean? = null)

data class AgendaItem(val text: String, val done: Boolean = false)

data class MeetingFile(val name: String, val uri: String)

data class Slot(val start: Int, val booking: Booking?, val past: Boolean)

object Schedule {
    const val OPEN = 8 * 60
    const val CLOSE = 18 * 60
    const val SLOT = 30
    const val DAYS_AHEAD = 13

    fun addDays(day: String, days: Int): String {
        val format = dayFormat("yyyy-MM-dd")
        val calendar = Calendar.getInstance(format.timeZone, Locale.ROOT)
        calendar.time = format.parse(day)!!
        calendar.add(Calendar.DATE, days)
        return format.format(calendar.time)
    }

    /** A day written for people, such as "Tue 22" for the pattern "EEE d". */
    fun label(day: String, pattern: String, locale: Locale = Locale.getDefault()): String {
        val format = dayFormat("yyyy-MM-dd")
        return SimpleDateFormat(pattern, locale).apply { timeZone = format.timeZone }.format(format.parse(day)!!)
    }

    /** Bookings saved before they carried a day used year-dayOfYear. */
    fun legacyDay(saved: String): String = dayFormat("yyyy-MM-dd").format(dayFormat("yyyy-D").parse(saved)!!)

    // UTC, so no day is skipped or repeated by daylight saving.
    private fun dayFormat(pattern: String) =
        SimpleDateFormat(pattern, Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }

    fun slots(bookings: List<Booking>, day: String, today: String, now: Int): List<Slot> =
        (OPEN until CLOSE step SLOT).map {
            Slot(it, bookingAt(bookings, day, it), day < today || day == today && it + SLOT <= now)
        }

    fun bookingAt(bookings: List<Booking>, day: String, minute: Int): Booking? =
        bookings.find { it.day == day && minute >= it.start && minute < it.end }

    /** The slot in progress can still be booked; finished ones cannot. */
    fun canBook(
        bookings: List<Booking>, day: String, start: Int, minutes: Int, today: String, now: Int,
    ): Boolean =
        day >= today && day <= addDays(today, DAYS_AHEAD) &&
            start >= OPEN && start + minutes <= CLOSE && (day > today || start + SLOT > now) &&
            bookings.none { it.day == day && start < it.end && it.start < start + minutes }

    fun freeUntil(bookings: List<Booking>, day: String, now: Int): Int =
        bookings.filter { it.day == day && it.start > now }.minOfOrNull { it.start } ?: CLOSE

    /** When a meeting of [minutes] can start on [day]. */
    fun starts(bookings: List<Booking>, day: String, today: String, now: Int, minutes: Int = SLOT): List<Int> =
        (OPEN until CLOSE step SLOT).filter { canBook(bookings, day, it, minutes, today, now) }

    /** The stretches of [day] that can still be booked, as start to end. */
    fun free(bookings: List<Booking>, day: String, today: String, now: Int): List<Pair<Int, Int>> =
        starts(bookings, day, today, now).fold(emptyList()) { free, start ->
            val last = free.lastOrNull()
            if (last?.second == start) free.dropLast(1) + (last.first to start + SLOT) else free + (start to start + SLOT)
        }

    /** The first free half hour from now on, and not before the day [from], with its day. */
    fun nextFree(bookings: List<Booking>, today: String, now: Int, from: String = today): Pair<String, Int>? =
        (0..DAYS_AHEAD).map { addDays(today, it) }.filter { it >= from }.firstNotNullOfOrNull { day ->
            starts(bookings, day, today, now).firstOrNull()?.let { day to it }
        }

    /** Bookings that have not ended, first one first. */
    fun coming(bookings: List<Booking>, today: String, now: Int): List<Booking> =
        bookings.filter { it.day > today || it.day == today && it.end > now }.sortedWith(compareBy({ it.day }, { it.start }))

    /** The weeks, from Sunday, that show the month of [day]. Holds days of the months beside it. */
    fun monthDays(day: String): List<String> {
        val month = day.take(7)
        val first = "$month-01"
        // "u" is 1 for Monday to 7 for Sunday.
        val before = label(first, "u", Locale.ROOT).toInt() % 7
        return List(42) { addDays(first, it - before) }.chunked(7).filter { week -> week.any { it.take(7) == month } }.flatten()
    }
}
