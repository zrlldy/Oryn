package com.example.oryn.ui.booking

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.oryn.R
import com.example.oryn.data.Booking
import com.example.oryn.data.Schedule
import com.example.oryn.data.Slot
import com.example.oryn.databinding.ItemCellBinding
import com.example.oryn.databinding.ItemDayBinding
import com.example.oryn.databinding.ItemDayHeadingBinding
import com.example.oryn.databinding.ItemMonthCellBinding
import com.example.oryn.databinding.ItemPillBinding
import com.example.oryn.databinding.ItemRowBinding
import com.example.oryn.databinding.ViewScheduleBinding
import com.example.oryn.ui.announce
import com.example.oryn.ui.formatTime
import kotlin.math.ceil
import kotlin.math.roundToInt

/** One day's half hour in the timetable. */
data class Cell(
    val day: String, val slot: Slot, val joinsAbove: Boolean, val joinsBelow: Boolean, val previousPast: Boolean,
)

/** A half hour across the shown days. [now]: it holds the current time and today is shown. */
data class Row(val start: Int, val now: Boolean, val cells: List<Cell>)

/** The week and the month in the schedule. [width] is that of the panel, in dp for the font size. */
class CalendarPanel(
    private val binding: ViewScheduleBinding, private val viewModel: BookingViewModel, private val me: String,
    width: Float, open: (Booking) -> Unit, schedule: (day: String, start: Int) -> Unit,
) {
    private val context: Context = binding.root.context
    private val inflater = LayoutInflater.from(context)

    // The times and the padding take 123dp, and the words in a day need 88dp.
    private val columns = ((width - 123) / 88).toInt().coerceIn(3, 7)
    private val adapter = RowAdapter(me) { cell -> cell.slot.booking?.let(open) ?: schedule(cell.day, cell.slot.start) }
    private var scrolled = false

    private val narrow = width < 700

    /** Whether a day of the month has room for lines of color only, and not for titles. */
    private var bars = narrow

    init {
        binding.calendar.listRows.adapter = adapter
        // The minute tick must not make cells blink.
        binding.calendar.listRows.itemAnimator = null
        // A line of its own, so that the colors stay together on the next one.
        if (narrow) binding.calendar.textHint.updateLayoutParams { this.width = ViewGroup.LayoutParams.MATCH_PARENT }
    }

    fun show(state: RoomState) = with(binding.calendar) {
        val shown = viewModel.shownDay(state.today)
        val last = viewModel.lastDay(state.today)
        val month = viewModel.mode == ScheduleMode.MONTH
        gridMonth.isVisible = month
        headerNames.isVisible = month
        listRows.isVisible = !month
        rowDays.isVisible = !month
        // The month shows meetings only.
        legendFree.isVisible = !month
        textHint.setText(if (month) R.string.hint_month else R.string.hint_week)

        val days = if (month) Schedule.monthDays(shown) else {
            // Pages of days from today. The last page is moved back, so that none goes past the last bookable day.
            val ahead = (0..Schedule.DAYS_AHEAD).first { Schedule.addDays(state.today, it) == shown }
            val first = (ahead / columns * columns).coerceAtMost(Schedule.DAYS_AHEAD + 1 - columns)
            List(columns) { Schedule.addDays(state.today, first + it) }
        }
        // In the month the first and last day decide, because the grid also holds days of other months.
        val (from, to) = if (month) days.filter { it.take(7) == shown.take(7) }.let { it.first() to it.last() }
        else days.first() to days.last()
        with(binding) {
            textPeriod.announce(
                if (month) Schedule.label(shown, if (narrow) "MMM yyyy" else "MMMM yyyy")
                else context.getString(R.string.time_range, Schedule.label(from, "d MMM"), Schedule.label(to, "d MMM"))
            )
            buttonPrevious.isEnabled = from > state.today
            buttonNext.isEnabled = to < last
            listOf(buttonPrevious, buttonNext).forEach { it.alpha = if (it.isEnabled) 1f else 0.3f }
            buttonPrevious.setOnClickListener { viewModel.showDay(Schedule.addDays(from, -1).coerceAtLeast(state.today)) }
            buttonNext.setOnClickListener { viewModel.showDay(Schedule.addDays(to, 1).coerceAtMost(last)) }
        }
        if (month) showMonth(state, shown, days) else {
            showHeadings(state, days)
            adapter.submitList(rows(state, days)) {
                // Start at the current time, then leave the scroll position to the user.
                if (!scrolled) scrollTo(state.now)
                scrolled = true
            }
        }
    }

    /** A tap on a day of the week opens its hours. */
    private fun showHeadings(state: RoomState, days: List<String>) = with(binding.calendar.headerDays) {
        // Rebuilding on every refresh would lose TalkBack's place.
        val key = listOf(state.today, days, state.bookings)
        if (tag == key) return@with
        tag = key
        removeAllViews()
        days.forEach { day ->
            val heading = ItemDayBinding.inflate(inflater, this, true).root
            heading.isCheckable = false
            heading.hideBar()
            heading.show(day, state.today, state.bookings)
            heading.setOnClickListener { viewModel.openDay(day) }
        }
    }

    private fun showMonth(state: RoomState, shown: String, days: List<String>) = with(binding.calendar) {
        // What is over today does not take the place of what comes.
        val coming = Schedule.coming(state.bookings, state.today, state.now)
        val key = listOf(state.today, shown.take(7), coming)
        if (gridMonth.tag == key) return@with
        if (headerNames.childCount == 0) days.take(7).forEach { day ->
            ItemDayHeadingBinding.inflate(inflater, headerNames, true).root.text = Schedule.label(day, "EEE")
        }
        // How many meetings fit in a day depends on the height.
        if (!gridMonth.isLaidOut) return@with gridMonth.doOnLayout { it.post { viewModel.refresh() } }
        gridMonth.tag = key
        gridMonth.removeAllViews()
        val font = context.resources.configuration.fontScale
        val all = days.chunked(7)
        val open = all.filter { week -> week.any { it in state.today..viewModel.lastDay(state.today) } }
        // Weeks that are over or too far ahead are one line high, or gone when the font is large. The days that can be booked need the height.
        val weeks = if (font > 1.3f) open else all
        val height = (gridMonth.height / context.resources.displayMetrics.density - (weeks.size - open.size) * FOLDED) / open.size
        // The padding and the date take 52dp of a day, and a meeting 28dp.
        val room = ((height - 24) / font / 28 - 1).toInt()
        // One line could only say how many there are.
        bars = narrow || room < 2
        // A line of color takes 10dp, and the padding and the date 58dp.
        val lines = if (bars) ((height - 30 - 28 * font) / 10).toInt().coerceIn(1, 3) else room
        weeks.forEach { week ->
            val folded = week !in open
            val row = LinearLayout(context)
            gridMonth.addView(row, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, if (folded) dp(FOLDED) else 0, if (folded) 0f else 1f))
            week.forEach { day -> addDay(row, state, day, coming.filter { it.day == day }, lines, folded) }
        }
    }

    private fun addDay(row: LinearLayout, state: RoomState, day: String, coming: List<Booking>, lines: Int, folded: Boolean) {
        val cell = ItemMonthCellBinding.inflate(inflater, row, true)
        if (folded) {
            cell.root.minimumHeight = 0
            cell.root.updatePadding(top = 0, bottom = 0)
        }
        // The first day says which month comes next.
        cell.textDay.text = Schedule.label(day, if (day.endsWith("-01") && !narrow) "d MMM" else "d")
        if (day !in state.today..viewModel.lastDay(state.today)) {
            // Nothing can be done here, so it is only a number.
            cell.root.background = null
            cell.root.foreground = null
            cell.root.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            cell.textDay.setTextColor(context.getColor(R.color.hint))
            return
        }
        // The lines of color stay out of the round corners.
        if (bars) cell.root.updatePadding(top = dp(8), bottom = dp(14))
        if (day == state.today) {
            cell.textDay.setBackgroundResource(R.drawable.pill_white)
            cell.textDay.backgroundTintList = ColorStateList.valueOf(context.getColor(R.color.purple))
            cell.textDay.setTextColor(context.getColor(android.R.color.white))
        }
        // The last line says how many more there are.
        val all = coming.size <= lines
        coming.take(if (all) lines else lines - 1).forEach { addPill(cell, it) }
        if (!all) addPill(cell, null, coming.size - lines + 1)
        // The ripple keeps to the corners.
        cell.root.clipToOutline = true
        cell.root.contentDescription = context.resources.getQuantityString(
            R.plurals.day_meetings, coming.size, Schedule.label(day, "EEEE d MMMM"), coming.size,
        )
        cell.root.setOnClickListener { viewModel.openDay(day) }
    }

    /** A meeting, or how many [more] there are. */
    private fun addPill(cell: ItemMonthCellBinding, booking: Booking?, more: Int = 0) {
        val pill = ItemPillBinding.inflate(inflater, cell.pills, true).root
        if (bars) {
            // A thin line needs the strong color.
            pill.backgroundTintList = ColorStateList.valueOf(context.getColor(booking?.colorFor(me)?.passed ?: R.color.hint))
            pill.updateLayoutParams { height = dp(6) }
            return
        }
        val (fill, content) = if (booking == null) R.color.lavender to R.color.ink else booking.fillFor(me)
        pill.backgroundTintList = ColorStateList.valueOf(context.getColor(fill))
        pill.text = booking?.let { context.labelOf(it, me) } ?: context.getString(R.string.more_meetings, more)
        pill.setTextColor(context.getColor(content))
        if (booking?.invites(me) == true) {
            val bell = context.getDrawable(R.drawable.ic_bell)!!.mutate()
            val size = pill.lineHeight
            bell.setBounds(0, 0, size, size)
            pill.setCompoundDrawablesRelative(bell, null, null, null)
        }
    }

    private fun rows(state: RoomState, days: List<String>): List<Row> {
        val slots = days.map { Schedule.slots(state.bookings, it, state.today, state.now) }
        return slots.first().indices.map { row ->
            val start = slots.first()[row].start
            val now = state.today in days && state.now >= start && state.now < start + Schedule.SLOT
            Row(start, now, days.mapIndexed { column, day ->
                val slot = slots[column][row]
                fun joins(other: Int) = slot.booking != null && slots[column].getOrNull(other)?.booking == slot.booking
                Cell(day, slot, joins(row - 1), joins(row + 1), previousPast = slots[column].getOrNull(row - 1)?.past == true)
            })
        }
    }

    private fun scrollTo(minute: Int) {
        // The half hour before it is under the fade.
        val row = ((minute - Schedule.OPEN) / Schedule.SLOT - 1)
            .coerceIn(0, (Schedule.CLOSE - Schedule.OPEN) / Schedule.SLOT - 1)
        (binding.calendar.listRows.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(row, 0)
    }

    private fun dp(size: Int) = (size * context.resources.displayMetrics.density).roundToInt()

    private companion object {
        /** Height of a week in the month that cannot be booked, in dp. */
        const val FOLDED = 36
    }

    class RowAdapter(private val me: String, private val onClick: (Cell) -> Unit) :
        ListAdapter<Row, RowViewHolder>(object : DiffUtil.ItemCallback<Row>() {

            override fun areItemsTheSame(oldItem: Row, newItem: Row): Boolean =
                oldItem.start == newItem.start

            override fun areContentsTheSame(oldItem: Row, newItem: Row): Boolean =
                oldItem == newItem
        }) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder =
            RowViewHolder(ItemRowBinding.inflate(LayoutInflater.from(parent.context), parent, false).apply {
                // As wide as the longest time at any font size, so the cells of every row line up.
                textTime.minWidth = ceil(textTime.paint.measureText(formatTime(10 * 60))).toInt() +
                    textTime.paddingLeft + textTime.paddingRight
            })

        override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
            val row = getItem(position)
            val layout = holder.binding.rowCells
            with(holder.binding.textTime) {
                // The cells show the half hours.
                text = if (row.now || row.start % 60 == 0) formatTime(row.start) else null
                contentDescription = if (row.now) context.getString(R.string.now_time, text) else null
                setTextColor(context.getColor(if (row.now) android.R.color.white else R.color.ink))
                setBackgroundResource(if (row.now) R.drawable.tag_white else 0)
                backgroundTintList = ColorStateList.valueOf(context.getColor(R.color.purple))
            }
            while (holder.cells.size < row.cells.size) {
                holder.cells += ItemCellBinding.inflate(LayoutInflater.from(layout.context), layout, true).root
            }
            holder.cells.forEachIndexed { index, view ->
                view.isVisible = index < row.cells.size
                row.cells.getOrNull(index)?.let { bind(view, it) }
            }
        }

        /** Each state differs in words, lightness or an icon, not only in color. */
        private fun bind(view: TimetableCell, cell: Cell) {
            val context = view.context
            val booking = cell.slot.booking
            val past = cell.slot.past

            view.text = when {
                // A booking of two cells is labelled once.
                booking == null || cell.joinsAbove -> ""
                else -> context.labelOf(booking, me)
            }
            val invited = booking?.invites(me) == true && !cell.joinsAbove && !past
            view.setIconResource(if (invited) R.drawable.ic_bell else 0)
            val (container, content) = when {
                past -> R.color.cell_out to R.color.ink_soft
                booking != null -> booking.fillFor(me)
                else -> R.color.green_pale to R.color.ink
            }
            view.show(container, content, cell.joinsAbove, cell.joinsBelow)

            val what = booking?.let { context.describe(it, me) }
                ?: (context.getString(R.string.slot_free) + ", " + context.timeRange(cell.slot.start, cell.slot.start + Schedule.SLOT))
            view.contentDescription = listOfNotNull(
                Schedule.label(cell.day, "EEEE d MMMM"), if (past) context.getString(R.string.slot_past) else null, what,
            ).joinToString()
            // TalkBack reads a two-cell booking once, unless only its second half can still be tapped. A past time without a booking says nothing.
            val repeated = booking != null && cell.joinsAbove && cell.previousPast == past
            view.importantForAccessibility =
                if (repeated || past && booking == null) View.IMPORTANT_FOR_ACCESSIBILITY_NO else View.IMPORTANT_FOR_ACCESSIBILITY_YES
            view.setOnClickListener { onClick(cell) }
            view.isEnabled = !past
            view.isClickable = !past
        }
    }

    class RowViewHolder(val binding: ItemRowBinding) : RecyclerView.ViewHolder(binding.root) {
        val cells = mutableListOf<TimetableCell>()
    }
}
