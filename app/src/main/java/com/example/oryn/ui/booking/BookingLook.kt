package com.example.oryn.ui.booking

import android.content.Context
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import com.example.oryn.R
import com.example.oryn.data.Booking
import com.example.oryn.databinding.ItemEmptyBinding
import com.example.oryn.databinding.ItemPersonBinding
import com.example.oryn.ui.formatTime
import kotlin.math.roundToInt
import kotlin.random.Random

/** A meeting's card, the strip under it, and the part of the strip that has passed. */
enum class MeetingColor(val fill: Int, val strip: Int, val passed: Int) {
    PURPLE(R.color.meeting_purple, R.color.meeting_purple_strip, R.color.purple_mid),
    YELLOW(R.color.meeting_yellow, R.color.meeting_yellow_strip, R.color.orange),
    PINK(R.color.meeting_pink, R.color.meeting_pink_strip, R.color.meeting_pink_passed),
}

/** After login the color tells whose meeting it is: one you are in, one that waits for your answer, or someone else's. */
fun Booking.colorFor(me: String) = when {
    invites(me) -> MeetingColor.YELLOW
    involves(me) -> MeetingColor.PURPLE
    else -> MeetingColor.PINK
}

/** The fill and the text of a small block in the week and the month. Yours are dark, so they stand out without hue. */
fun Booking.fillFor(me: String) = when (colorFor(me)) {
    MeetingColor.PURPLE -> R.color.purple to android.R.color.white
    MeetingColor.YELLOW -> R.color.meeting_yellow to R.color.ink
    MeetingColor.PINK -> R.color.meeting_pink to R.color.ink
}

fun Context.titleOf(booking: Booking, me: String) = booking.subject.ifEmpty {
    if (booking.employee == me) getString(R.string.your_meeting) else getString(R.string.meeting_of, booking.employee)
}

/** For a small block in the week or the month: the title, or who booked it. */
fun Context.labelOf(booking: Booking, me: String) = booking.subject.ifEmpty { nameOf(booking.employee, me) }

/** Such as "9:00 to 9:30 AM". AM or PM is written once when both times have the same. */
fun Context.timeRange(start: Int, end: Int): String {
    val from = formatTime(start)
    val to = formatTime(end)
    return getString(R.string.time_range, if (from.takeLast(2) == to.takeLast(2)) from.dropLast(3) else from, to)
}

fun Context.nameOf(name: String, me: String) = if (name == me) getString(R.string.you) else name

/** What a meeting is to you, or else who booked it. */
fun Context.whose(booking: Booking, me: String) = when {
    booking.employee == me -> getString(R.string.you)
    booking.invites(me) -> getString(R.string.invited)
    booking.involves(me) -> getString(R.string.coming)
    else -> booking.employee
}

/** What TalkBack reads for a meeting: its title, time and people. */
fun Context.describe(booking: Booking, me: String): String {
    val by = when {
        booking.employee == me -> getString(R.string.your_booking)
        booking.invites(me) -> getString(R.string.invitation_from, booking.employee)
        else -> getString(R.string.booked_by, booking.employee)
    }
    val guests = booking.people.drop(1)
    return listOfNotNull(
        titleOf(booking, me), timeRange(booking.start, booking.end), by,
        if (guests.isEmpty()) null else getString(R.string.with_people, guests.joinToString { nameOf(it, me) }),
    ).joinToString()
}

/** The person who booked, then the guests who did not reject. */
val Booking.people get() = listOf(employee) + guests.filter { it.accepted != false }.map { it.name }

/** With more people than this, some share a character. */
private val CHARACTERS = listOf(
    R.drawable.person_1, R.drawable.person_2, R.drawable.person_3, R.drawable.person_4,
    R.drawable.person_5, R.drawable.person_6, R.drawable.person_7, R.drawable.person_8,
)

fun characterOf(face: Int) = CHARACTERS[face % CHARACTERS.size]

/** The character that someone keeps on every screen after login. */
fun characterOf(name: String, faces: Map<String, Int>) = characterOf(faces[name] ?: 0)

/** A character for the login screen, dealt anew each day, so that nobody in the hall can learn who is in a meeting. */
fun strangerOf(index: Int, day: String) = CHARACTERS.shuffled(Random(day.hashCode()))[index % CHARACTERS.size]

fun ItemPersonBinding.show(name: String, face: Int) {
    imageFace.setImageResource(face)
    textName.text = name
    // 88dp for text of 14dp. It grows with the font, so that a name keeps its lines.
    root.updateLayoutParams { width = (textName.textSize * 88 / 14).roundToInt() }
}

/** In the place of meetings that are not there. In a list of cards it looks like one of them, and elsewhere it has a picture. */
fun LinearLayout.addEmpty(title: Int, hint: Int? = null, card: Boolean = false) =
    with(ItemEmptyBinding.inflate(LayoutInflater.from(context), this, true)) {
        picture.isVisible = !card
        if (card) root.setBackgroundResource(R.drawable.track)
        textTitle.setText(title)
        textHint.isVisible = hint != null
        hint?.let(textHint::setText)
    }

/** Adds overlapping circles: three people, or two and how many more. */
fun LinearLayout.showFaces(faces: List<Int>) {
    val shown = if (faces.size <= 3) faces else faces.take(2)
    val circles: List<View> = shown.map { face -> ImageView(context).apply { setImageResource(face) } } +
        if (shown.size == faces.size) emptyList() else listOf(TextView(context).apply {
            text = context.getString(R.string.more_people, faces.size - shown.size)
            gravity = Gravity.CENTER
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            setTextColor(context.getColor(android.R.color.white))
            setBackgroundResource(R.drawable.avatar)
        })
    val size = (36 * resources.displayMetrics.density).roundToInt()
    circles.forEachIndexed { index, circle ->
        addView(circle, LinearLayout.LayoutParams(size, size).apply { if (index > 0) marginStart = -size / 4 })
    }
}
