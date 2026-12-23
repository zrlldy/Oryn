package com.example.oryn.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.TypedValue
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.widget.TextViewCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.oryn.R
import com.example.oryn.data.Schedule
import com.example.oryn.databinding.ViewStateBinding
import com.example.oryn.databinding.ViewStatusBinding
import com.example.oryn.ui.booking.RoomState
import com.google.android.material.color.MaterialColors
import com.google.android.material.R as MaterialR

/** Fills the room panel with what the room is doing now. It never shows who booked it. */
fun ViewStateBinding.show(state: RoomState) {
    val context = root.context
    val now = state.now
    val current = Schedule.bookingAt(state.bookings, state.today, now)
    val until = current?.end ?: Schedule.freeUntil(state.bookings, state.today, now)
    // Free is dark text on a light field and in use is the reverse, so the state reads without hue.
    when {
        now < Schedule.OPEN || now >= Schedule.CLOSE -> show(
            state.room, context.getString(R.string.status_closed),
            context.getString(R.string.opens_at, formatTime(Schedule.OPEN)),
            ContextCompat.getColor(context, R.color.meeting_purple), MaterialR.attr.colorOnSurface, R.drawable.door_closed,
        )
        current != null -> show(
            state.room, context.getString(R.string.status_in_use), context.getString(R.string.until_time, formatTime(until)),
            MaterialColors.getColor(root, R.attr.colorBusy), R.attr.colorOnBusy, R.drawable.door_busy,
        )
        else -> showGreen(state.room, context.getString(R.string.status_available), context.getString(R.string.until_time, formatTime(until)))
    }
}

/** The look of a free room. TalkBack says [read] instead of the [status]. */
fun ViewStateBinding.showGreen(room: String, status: String, detail: String, read: String? = null) =
    show(room, status, detail, MaterialColors.getColor(root, R.attr.colorFree), R.attr.colorOnFree, R.drawable.door_free, read)

/**
 * The time that someone is choosing in the form. Pale with an outline, as free time in the schedule, because it is not
 * booked yet. [note] says so, or that the time before it is [taken].
 */
fun ViewStateBinding.showChoice(note: String, time: String, detail: String, taken: Boolean) {
    val context = root.context
    show(
        note, time, detail, ContextCompat.getColor(context, if (taken) R.color.meeting_yellow else R.color.green_pale),
        R.attr.colorOnFree, if (taken) R.drawable.door_busy else R.drawable.door_free, read = if (taken) "$note. $time" else null,
    )
    root.strokeColor = ContextCompat.getColor(context, if (taken) R.color.orange else R.color.green)
    root.strokeWidth = (2 * context.resources.displayMetrics.density).toInt()
}

/** One line lower and without the name of the room, for when the week or the month needs the height. */
fun ViewStateBinding.shrink(small: Boolean) {
    if (textRoom.isVisible != small) return
    val res = root.resources
    val dp = res.displayMetrics.density
    textRoom.isVisible = !small
    val style = TypedValue()
    root.context.theme.resolveAttribute(
        if (small) MaterialR.attr.textAppearanceTitleLargeEmphasized else MaterialR.attr.textAppearanceDisplaySmallEmphasized, style, true,
    )
    TextViewCompat.setTextAppearance(textStatus, style.resourceId)
    texts.updatePadding(top = ((if (small) 12 else 16) * dp).toInt(), bottom = ((if (small) 12 else 16) * dp).toInt())
    val door = if (small) (56 * dp).toInt() else res.getDimensionPixelSize(R.dimen.mascot_size)
    imageDoor.updateLayoutParams {
        width = door
        height = door
    }
}

/** [text] is a theme attribute. */
private fun ViewStateBinding.show(
    room: String, status: String, detail: String, field: Int, text: Int, door: Int, read: String? = null,
) {
    textRoom.text = room
    textStatus.contentDescription = read
    textStatus.announce(status)
    textDetail.text = detail
    root.setCardBackgroundColor(field)
    listOf(textRoom, textStatus, textDetail).forEach { it.setTextColor(MaterialColors.getColor(root, text)) }
    imageDoor.setImageResource(door)
}

/** Fills the room panels of the login screen: the state, today's date, meeting times and free times. */
fun ViewStatusBinding.show(state: RoomState) {
    val context = root.context
    this.state.show(state)
    textDay.text = Schedule.label(state.today, if (context.resources.configuration.screenWidthDp < 600) "EEE d MMM" else "EEEE d MMMM")
    val free = Schedule.free(state.bookings, state.today, state.today, state.now)
    textSummary.text = when {
        state.now >= Schedule.CLOSE -> context.getString(R.string.closed_today)
        free.isEmpty() -> context.getString(R.string.fully_booked)
        else -> context.resources.getQuantityString(R.plurals.free_times_left, free.size, free.size)
    }
    timeline.show(state.bookings.filter { it.day == state.today }, free, state.now)
}

/** Runs [refresh] when the view starts, every minute after that, and when the clock is changed. */
fun Fragment.refreshEveryMinute(refresh: () -> Unit) {
    val clock = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refresh()
    }
    viewLifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
        override fun onStart(owner: LifecycleOwner) {
            val filter = IntentFilter(Intent.ACTION_TIME_TICK).apply {
                addAction(Intent.ACTION_TIME_CHANGED)
                addAction(Intent.ACTION_TIMEZONE_CHANGED)
            }
            ContextCompat.registerReceiver(requireContext(), clock, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            refresh()
        }

        override fun onStop(owner: LifecycleOwner) = requireContext().unregisterReceiver(clock)
    })
}
