package com.example.oryn.ui.booking

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.oryn.data.Booking
import com.example.oryn.data.Schedule
import com.example.oryn.data.Store
import java.util.Calendar

/** [faces] is everyone's character, by name. */
data class RoomState(
    val room: String, val today: String, val now: Int, val bookings: List<Booking>, val faces: Map<String, Int>,
)

/** What the schedule shows. */
enum class ScheduleMode { DAY, WEEK, MONTH, SEARCH }

/** Minutes since midnight. */
fun currentMinute() = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }

class BookingViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)
    private val _state = MutableLiveData<RoomState>()
    val state: LiveData<RoomState> = _state

    // What the schedule shows. Kept here so that rotation keeps it. Change it with [update].
    var mode = ScheduleMode.DAY
    var query = ""

    /** The chosen day; null for today. */
    private var day: String? = null

    /** Today or later: past days are not kept. */
    fun shownDay(today: String) = (day ?: today).coerceIn(today, lastDay(today))

    fun lastDay(today: String) = Schedule.addDays(today, Schedule.DAYS_AHEAD)

    fun update(change: BookingViewModel.() -> Unit) {
        change()
        refresh()
    }

    fun showDay(date: String) = update { day = date }

    /** Shows the hours of a day that was tapped in the week or the month. */
    fun openDay(date: String) = update {
        day = date
        mode = ScheduleMode.DAY
    }

    fun refresh() {
        _state.value = RoomState(store.roomName, store.today(), currentMinute(), store.bookings, store.faces)
    }

    fun cancel(booking: Booking) = update { store.cancel(booking) }

    fun replace(old: Booking, new: Booking) = update { store.replace(old, new) }
}
