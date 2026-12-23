package com.example.oryn.ui.booking

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.SpannableString
import android.text.style.RelativeSizeSpan
import android.text.style.StyleSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.RadioButton
import androidx.core.view.children
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import com.example.oryn.R
import com.example.oryn.data.Booking
import com.example.oryn.data.Schedule
import com.example.oryn.databinding.ItemDayBinding
import com.example.oryn.databinding.ViewDaysBinding
import com.google.android.material.button.MaterialButton
import kotlin.math.ceil

/** Material's button for one of several answers. TalkBack calls it a radio button. */
open class ChoiceButton(context: Context, attrs: AttributeSet?) : MaterialButton(context, attrs) {
    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (isCheckable) info.className = RadioButton::class.java.name
    }
}

/** A day, with a bar under the date that shows how much of the day is booked. */
class DayButton(context: Context, attrs: AttributeSet?) : ChoiceButton(context, attrs) {

    private val dp = resources.displayMetrics.density
    private val brush = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 4 * dp
    }

    /** From 0 to 1. */
    private var booked = 0f
    private var bar = true

    /** Leaves out the bar, for above a column that shows the same. */
    fun hideBar() {
        bar = false
        minHeight = 0
        updatePadding(bottom = paddingTop)
    }

    fun show(day: String, today: String, bookings: List<Booking>) {
        val meetings = bookings.filter { it.day == day }
        val name = if (day == today) context.getString(R.string.today) else Schedule.label(day, "EEE")
        text = SpannableString(name + "\n" + Schedule.label(day, "d")).apply {
            setSpan(RelativeSizeSpan(1.75f), name.length + 1, length, 0)
            setSpan(StyleSpan(Typeface.BOLD), name.length + 1, length, 0)
        }
        contentDescription = resources.getQuantityString(
            R.plurals.day_meetings, meetings.size, Schedule.label(day, "EEEE d MMMM"), meetings.size,
        )
        booked = meetings.sumOf { it.end - it.start } / (Schedule.CLOSE - Schedule.OPEN).toFloat()
        // All days are as wide as the longest word needs at this font size.
        minWidth = maxOf(minWidth, ceil(paint.measureText(context.getString(R.string.today))).toInt() + paddingLeft + paddingRight)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!bar) return
        val left = (width - BAR * dp) / 2
        val y = height - 12 * dp
        brush.color = currentTextColor
        brush.alpha = 50
        canvas.drawLine(left, y, left + BAR * dp, y, brush)
        if (booked == 0f) return
        brush.color = currentTextColor
        canvas.drawLine(left, y, left + BAR * dp * booked, y, brush)
    }

    private companion object {
        /** Length of the bar, in dp. */
        const val BAR = 24
    }
}

/** Shows the days that can be booked, with [shown] chosen. [open] tells whether a day can be chosen. */
fun ViewDaysBinding.show(
    today: String, bookings: List<Booking>, shown: String, open: (String) -> Boolean = { true }, choose: (String) -> Unit,
) {
    // The buttons stay when only their looks change, so that TalkBack keeps its place.
    if (listDays.childCount == 0) repeat(Schedule.DAYS_AHEAD + 1) {
        ItemDayBinding.inflate(LayoutInflater.from(root.context), listDays, true)
    }
    listDays.children.forEachIndexed { ahead, view ->
        val day = Schedule.addDays(today, ahead)
        with(view as DayButton) {
            show(day, today, bookings)
            isChecked = day == shown
            isEnabled = open(day)
            setOnClickListener { choose(day) }
            if (isChecked && root.tag != day) root.doOnLayout {
                root.smoothScrollTo(left - (root.width - width) / 2, 0)
            }
        }
    }
    root.tag = shown
}
