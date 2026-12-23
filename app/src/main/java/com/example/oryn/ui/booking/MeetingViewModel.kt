package com.example.oryn.ui.booking

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.oryn.data.Booking
import com.example.oryn.data.Guest
import com.example.oryn.data.Schedule
import com.example.oryn.data.Store
import kotlin.math.abs

/** The booking form. [draft] is what is typed so far, kept here so that rotation keeps it. */
class MeetingViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)

    /** The booking being changed; null for a new one. */
    var original: Booking? = null
        private set
    lateinit var draft: Booking

    /** Topics, notes and files are folded until someone asks for them. */
    var detailsOpen = false

    val today get() = store.today()

    /** Everyone's character, by name. */
    val faces get() = store.faces

    /** Bookings that can be in the way: all but the one being changed. */
    val others get() = store.bookings.filter { it != original }

    /** Whether the booking gets another time. Its guests must then answer again. */
    val moved get() = original?.run { day != draft.day || start != draft.start || end != draft.end } ?: false

    fun open(day: String, start: Int, edit: Boolean, me: String) {
        if (::draft.isInitialized) return
        if (edit) original = store.bookings.find { it.day == day && it.start == start && it.employee == me }
        draft = original ?: Booking(day, start, start + Schedule.SLOT, me)
        detailsOpen = draft.run { agenda.isNotEmpty() || description.isNotEmpty() || files.isNotEmpty() }
        if (original == null) chooseDay(day)
    }

    /** Days on which the meeting fits. */
    fun days() = (0..Schedule.DAYS_AHEAD).map { Schedule.addDays(today, it) }.filter { starts(it).isNotEmpty() }

    /** When a meeting of [minutes] can start. The booking being changed can keep its time, also when it has begun. */
    fun starts(day: String = draft.day, minutes: Int = draft.end - draft.start): List<Int> {
        val kept = original?.takeIf { it.day == day && it.end - it.start == minutes }?.start
        return (Schedule.starts(others, day, today, currentMinute(), minutes) + listOfNotNull(kept)).distinct()
    }

    /** Keeps the time when it is free on that day, or takes the free one that is nearest. A full day gives way to the next that is not. */
    fun chooseDay(day: String) {
        draft = draft.copy(day = day)
        // Nothing that is left may be as long as an hour.
        if (starts().isEmpty()) draft = draft.copy(end = draft.start + Schedule.SLOT)
        if (starts().isEmpty()) days().let { days -> days.find { it > day } ?: days.firstOrNull() }?.let { draft = draft.copy(day = it) }
        chooseStart(starts().minByOrNull { abs(it - draft.start) } ?: Schedule.OPEN)
    }

    /** Keeps the length. */
    fun chooseStart(start: Int) {
        draft = draft.copy(start = start, end = start + draft.end - draft.start)
    }

    /** Adds [name] to the guests or takes them off. Someone who is put back keeps the answer they gave before. */
    fun toggleGuest(name: String) {
        val guests = draft.guests.filter { it.name != name }
        val guest = original?.guests?.find { it.name == name } ?: Guest(name)
        draft = draft.copy(guests = if (guests.size < draft.guests.size) guests else guests + guest)
    }

    /** Returns what was saved, or null when the time was taken or has passed since it was chosen. */
    fun save(): Booking? {
        val new = draft.copy(
            subject = draft.subject.trim(), description = draft.description.trim(),
            agenda = draft.agenda.map { it.copy(text = it.text.trim()) }.filter { it.text.isNotEmpty() },
        )
        val old = original
        if ((old == null || moved) && !Schedule.canBook(others, new.day, new.start, new.end - new.start, today, currentMinute())) return null
        val saved = if (moved) new.copy(guests = new.guests.map { it.copy(accepted = null) }) else new
        if (old == null) store.book(saved) else store.replace(old, saved)
        return saved
    }
}
