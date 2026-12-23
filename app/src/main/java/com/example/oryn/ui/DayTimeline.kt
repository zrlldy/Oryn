package com.example.oryn.ui

import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import com.example.oryn.R
import com.example.oryn.data.Booking
import com.example.oryn.data.Schedule
import com.example.oryn.databinding.ItemDayRowBinding
import com.example.oryn.ui.booking.MeetingColor
import com.example.oryn.ui.booking.addEmpty
import com.example.oryn.ui.booking.characterOf
import com.example.oryn.ui.booking.colorFor
import com.example.oryn.ui.booking.describe
import com.example.oryn.ui.booking.people
import com.example.oryn.ui.booking.showFaces
import com.example.oryn.ui.booking.strangerOf
import com.example.oryn.ui.booking.timeRange
import com.example.oryn.ui.booking.titleOf
import com.example.oryn.ui.booking.whose
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlin.math.roundToInt

/**
 * A day's hours as a list on a rail: a card for each meeting and for each stretch that can still be booked.
 * Meetings that ended fold into one row. Shows times and never names, unless [me] is set.
 */
class DayTimeline(context: Context, attrs: AttributeSet?) : LinearLayout(context, attrs) {

    /** Who is logged in. Null on the login screen, where titles, names and people's own characters stay hidden. */
    var me: String? = null
    var faces: Map<String, Int> = emptyMap()

    /** Called with a meeting when someone who is logged in taps it. */
    var onOpen: (Booking) -> Unit = {}

    /** Called with the start of a free stretch when someone taps it. */
    var onBook: (Int) -> Unit = {}

    /** The start of the free stretch that was tapped. Set it before [show]. */
    var chosen: Int? = null

    private val inflater = LayoutInflater.from(context)
    private var showEnded = false

    // What is on screen. The rows stay when only the minute changed, so that TalkBack keeps its place.
    private var shown: Any? = null
    private var current: Pair<Booking, LinearProgressIndicator>? = null
    private var minute = 0

    /** The width of this list for the font size. Decides what fits beside the times. */
    private val room = resources.configuration.run {
        val beside = screenWidthDp >= 840 || orientation == Configuration.ORIENTATION_LANDSCAPE
        screenWidthDp * (if (beside) 0.6f else 1f) / fontScale
    }

    /** The row of the meeting or the free stretch that starts at [start], to scroll to. */
    fun rowAt(start: Int): View? = findViewWithTag(start)

    /** [today] holds only that day's bookings, and [free] the stretches that can be booked, as start to end. For a later day [now] is 0. */
    fun show(today: List<Booking>, free: List<Pair<Int, Int>>, now: Int) {
        minute = now
        val ended = today.count { it.end <= now }
        val closed = now >= Schedule.CLOSE
        val state = listOf(today, free, ended, today.find { now in it.start until it.end }, now >= Schedule.OPEN, closed, showEnded, chosen)
        if (state == shown) {
            current?.let { (meeting, strip) -> strip.progress = passed(meeting, now) }
            return
        }
        shown = state
        current = null
        removeAllViews()

        val meetings = today.sortedBy { it.start }
        // Each person keeps one character all day. It does not tell who they are.
        val everyone = meetings.flatMap { it.people }.distinct()
        // After closing time the day is all there is to see, so it stays open.
        if (ended > 0 && !closed) {
            addEnded(ended) {
                showEnded = !showEnded
                show(today, free, minute)
                ItemDayRowBinding.bind(getChildAt(0)).card.moveTalkBackHere()
            }
        }
        val rows = free.map { (start, end) -> start to { addFree(start, end, now) } } +
            meetings.mapIndexed { index, meeting -> meeting.start to { addMeeting(meeting, index, everyone, now) } }
                .filterIndexed { index, _ -> closed || showEnded || meetings[index].end > now }
        rows.sortedBy { it.first }.forEach { (_, add) -> add() }

        if (childCount > 0) {
            // The rail starts and ends at a mark.
            ItemDayRowBinding.bind(getChildAt(0)).railAbove.isInvisible = true
            val last = getChildAt(childCount - 1)
            ItemDayRowBinding.bind(last).railBelow.isInvisible = true
            // Without the space under its card, the corners of card and panel run parallel.
            last.updateLayoutParams<LayoutParams> { bottomMargin = -dp(6) }
        }
        if (today.isEmpty()) addEmpty(if (now > 0) R.string.no_meetings_today else R.string.no_meetings_day)
    }

    private fun addEnded(count: Int, toggle: () -> Unit) = addRow(R.string.earlier).run {
        mark.setImageResource(R.drawable.ic_check)
        icon.isVisible = false
        texts.setPaddingRelative(dp(8), 0, 0, 0)
        textTime.isVisible = false
        strip.isVisible = false
        people.isVisible = false
        card.setCardBackgroundColor(color(R.color.lavender))
        textTitle.text = resources.getQuantityString(R.plurals.meetings_ended, count, count)
        textState.setText(if (showEnded) R.string.hide else R.string.show)
        textState.setTextColor(color(R.color.purple))
        card.contentDescription = "${textTitle.text}. ${textState.text}"
        card.setOnClickListener { toggle() }
    }

    private fun addFree(start: Int, end: Int, now: Int) = addRow(start, now in start until end, R.color.green).run {
        val isNow = now >= start
        val isChosen = start == chosen
        icon.setImageResource(R.drawable.ic_clock)
        fitIcon()
        // Free time has an outline and meetings do not, so they differ without color.
        card.setCardBackgroundColor(color(R.color.green_pale))
        card.strokeColor = color(if (isChosen) R.color.purple else R.color.green)
        card.strokeWidth = dp(if (isChosen) 3 else 2)
        strip.isVisible = false
        people.isVisible = false
        textTitle.setText(R.string.slot_free)
        // Part of the time that runs now has passed, so its length would be wrong.
        textTime.text = if (isNow) timeRange(start, end) else timeAndLength(start, end)
        textState.setText(if (isChosen) R.string.chosen else R.string.book)
        textState.backgroundTintList = ColorStateList.valueOf(color(if (isChosen) R.color.purple else R.color.green))
        if (isChosen) {
            textState.setTextColor(color(android.R.color.white))
        }
        card.contentDescription = listOfNotNull(
            if (isNow) context.getString(R.string.now) else null, textTitle.text, timeRange(start, end), textState.text,
        ).joinToString()
        card.setOnClickListener { onBook(start) }
    }

    private fun addMeeting(meeting: Booking, index: Int, everyone: List<String>, now: Int) {
        val isNow = now in meeting.start until meeting.end
        val me = me
        // Before login meetings take turns, so that neighbors differ.
        val colors = if (me == null) MeetingColor.values()[index % MeetingColor.values().size] else meeting.colorFor(me)
        addRow(meeting.start, isNow, R.color.purple_mid).run {
            icon.setImageResource(R.drawable.ic_calendar)
            fitIcon()
            card.setCardBackgroundColor(color(colors.fill))
            if (isNow) {
                card.strokeColor = color(R.color.purple)
                card.strokeWidth = dp(2)
                current = meeting to strip
            }
            if (meeting.end <= now) mark.setImageResource(R.drawable.ic_check)
            strip.trackColor = color(colors.strip)
            strip.setIndicatorColor(color(colors.passed))
            strip.progress = passed(meeting, now)
            textTime.text = timeAndLength(meeting.start, meeting.end)
            textState.isVisible = room >= 420
            people.isVisible = room >= 260
            if (me == null) {
                textTitle.setText(R.string.timeline_meeting)
                textState.setText(
                    when {
                        meeting.end <= now -> R.string.meeting_ended
                        isNow -> R.string.meeting_now
                        else -> R.string.meeting_booked
                    }
                )
                people.showFaces(meeting.people.map { strangerOf(everyone.indexOf(it), meeting.day) })
                card.contentDescription = resources.getQuantityString(
                    R.plurals.meeting_people, meeting.people.size,
                    listOf(textTitle.text, timeRange(meeting.start, meeting.end), textState.text).joinToString(), meeting.people.size,
                )
            } else {
                textTitle.text = context.titleOf(meeting, me)
                textState.text = context.whose(meeting, me)
                // Without the pill, the time says that a meeting is yours.
                if (!textState.isVisible && colors != MeetingColor.PINK) {
                    textTime.text = context.getString(R.string.time_length, textState.text, textTime.text)
                }
                people.showFaces(meeting.people.map { characterOf(it, faces) })
                card.contentDescription = listOfNotNull(
                    if (isNow) context.getString(R.string.now) else null, context.describe(meeting, me),
                ).joinToString()
                card.setOnClickListener { onOpen(meeting) }
            }
        }
    }

    private fun addRow(start: Int, isNow: Boolean, markColor: Int) = addRow(R.string.now).apply {
        root.tag = start
        if (isNow) {
            textStart.setBackgroundResource(R.drawable.pill_white)
            textStart.backgroundTintList = ColorStateList.valueOf(color(R.color.purple))
            textStart.setTextColor(color(android.R.color.white))
        } else {
            textStart.text = formatTime(start)
        }
        mark.setImageDrawable(GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color(if (isNow) R.color.purple else android.R.color.white))
            setStroke(dp(3), color(if (isNow) R.color.purple else markColor))
        })
    }

    private fun addRow(label: Int): ItemDayRowBinding {
        val row = ItemDayRowBinding.inflate(inflater, this, false)
        row.boxStart.isVisible = room >= 560
        row.boxStart.updateLayoutParams { width = (dp(88) * resources.configuration.fontScale).roundToInt() }
        row.textStart.setText(label)
        addView(row.root)
        return row
    }

    /** The words need the width of the icon in a narrow list. */
    private fun ItemDayRowBinding.fitIcon() {
        icon.isVisible = room >= 420
        if (!icon.isVisible) texts.setPaddingRelative(dp(8), 0, 0, 0)
    }

    private fun passed(meeting: Booking, now: Int) =
        ((now - meeting.start) * 100 / (meeting.end - meeting.start)).coerceIn(0, 100)

    private fun timeRange(start: Int, end: Int) = context.timeRange(start, end)

    private fun timeAndLength(start: Int, end: Int): String {
        val minutes = end - start
        if (room < 420) return timeRange(start, end)
        val length = if (minutes < 60) context.getString(R.string.minutes, minutes) else context.hoursText(minutes)
        return context.getString(R.string.time_length, timeRange(start, end), length)
    }

    private fun dp(size: Int) = (size * resources.displayMetrics.density).roundToInt()

    private fun color(id: Int) = ContextCompat.getColor(context, id)
}
