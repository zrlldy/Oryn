package com.example.oryn.ui.booking

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.LinearLayout
import androidx.activity.addCallback
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.children
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.widget.NestedScrollView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.oryn.MainActivity
import com.example.oryn.R
import com.example.oryn.data.Booking
import com.example.oryn.data.Schedule
import com.example.oryn.databinding.FragmentBookingBinding
import com.example.oryn.databinding.ItemDayRowBinding
import com.example.oryn.databinding.ItemHeadingBinding
import com.example.oryn.databinding.ItemMeetingBinding
import com.example.oryn.ui.SessionViewModel
import com.example.oryn.ui.announce
import com.example.oryn.ui.fade
import com.example.oryn.ui.formatTime
import com.example.oryn.ui.hideWhileTyping
import com.example.oryn.ui.moveTalkBackHere
import com.example.oryn.ui.padForBars
import com.example.oryn.ui.refreshEveryMinute
import com.example.oryn.ui.show
import com.example.oryn.ui.showGreen
import com.example.oryn.ui.shrink
import com.example.oryn.ui.startTyping
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.snackbar.Snackbar

/** The dashboard: the room and its schedule on the left, and your own meetings on the right. */
class BookingFragment : Fragment() {

    private var _binding: FragmentBookingBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private lateinit var viewModel: BookingViewModel
    private lateinit var session: SessionViewModel

    /** Its view belongs to the activity, and login must not show whose meeting it is about. */
    private var snackbar: Snackbar? = null

    /** Until this uptime the room panel says what was booked. */
    private var savedUntil = 0L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this).get(BookingViewModel::class.java)
        session = ViewModelProvider(requireActivity()).get(SessionViewModel::class.java)
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        // On a phone the page scrolls. Elsewhere only the lists in the panels do.
        val page = binding.root.children.first() as? NestedScrollView
        (page ?: binding.root).padForBars(top = true, bottom = true)
        // As on the login screen, a phone has no room for the logo and clock.
        if (page == null) binding.you.brand.root.hideWhileTyping() else binding.you.brand.root.isVisible = false
        binding.you.account.root.hideWhileTyping()
        val width = requireContext().leftPanelWidth(stacked = binding.root.orientation == LinearLayout.VERTICAL)
        val calendar = CalendarPanel(binding.schedule, viewModel, me(), width, ::open, ::schedule)
        // Back leaves a week, a month or a search before it leaves the dashboard.
        val back = requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner) { showMode(ScheduleMode.DAY) }

        with(binding.schedule) {
            if (width < 560) header.stackSegments(groupMode)
            groupMode.addOnButtonCheckedListener { _, id, checked ->
                val mode = MODES.getValue(id)
                if (checked && mode != viewModel.mode) showMode(mode)
            }
            timeline.me = me()
            timeline.onOpen = ::open
            timeline.onBook = { start -> viewModel.state.value?.let { schedule(viewModel.shownDay(it.today), start) } }
            buttonSearch.setOnClickListener {
                showMode(ScheduleMode.SEARCH)
                editSearch.startTyping(requireActivity().window)
            }
            buttonCloseSearch.setOnClickListener { showMode(ScheduleMode.DAY) }
            editSearch.setText(viewModel.query)
            editSearch.doAfterTextChanged { text ->
                // Typing on the on-screen keyboard does not reach onUserInteraction.
                activity?.onUserInteraction()
                viewModel.update { query = text.toString() }
            }
            editSearch.setOnEditorActionListener { _, _, _ ->
                keyboard().hide(WindowInsetsCompat.Type.ime())
                true
            }
        }
        with(binding.you) {
            buttonBook.setOnClickListener { nextFree()?.let { (day, start) -> schedule(day, start) } }
            account.buttonSettings.setOnClickListener { (activity as? MainActivity)?.openSettings() }
            account.buttonLogOut.setOnClickListener { (activity as? MainActivity)?.logOut() }
        }
        session.saved?.let { (booking, _) -> viewModel.openDay(booking.day) }
        viewModel.state.observe(viewLifecycleOwner) { state ->
            val mode = viewModel.mode
            val saved = session.saved
            session.saved = null
            back.isEnabled = mode != ScheduleMode.DAY
            // The week and the month need the height, and so do the results above a keyboard and all of it on a small tablet.
            val wide = mode == ScheduleMode.WEEK || mode == ScheduleMode.MONTH
            val small = resources.configuration.smallestScreenWidthDp < LOW
            binding.state.shrink(page == null && (wide || small))
            binding.state.root.isVisible = page != null || mode == ScheduleMode.DAY ||
                wide && !small
            if (saved != null) showSaved(state, saved.first, saved.second)
            else if (SystemClock.uptimeMillis() >= savedUntil) binding.state.show(state)
            showYou(state)
            with(binding.schedule) {
                header.isVisible = mode != ScheduleMode.SEARCH
                rowSearch.isVisible = mode == ScheduleMode.SEARCH
                groupMode.check(MODES.entries.find { it.value == mode }?.key ?: View.NO_ID)
                days.root.isVisible = mode == ScheduleMode.DAY
                scrollTimeline.isVisible = mode == ScheduleMode.DAY
                buttonPrevious.isVisible = mode != ScheduleMode.DAY
                buttonNext.isVisible = mode != ScheduleMode.DAY
                this.calendar.root.isVisible = wide
                scrollResults.isVisible = mode == ScheduleMode.SEARCH
            }
            when (mode) {
                ScheduleMode.DAY -> {
                    showDay(state)
                    // On a phone this would scroll past the panel that says it.
                    if (saved != null && page == null) growIntoPlace(saved.first)
                }
                ScheduleMode.SEARCH -> showResults(state)
                else -> calendar.show(state)
            }
        }
        refreshEveryMinute(viewModel::refresh)
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        snackbar?.dismiss()
        _binding = null
    }

    private fun me() = session.employee.orEmpty()

    private fun keyboard() = WindowCompat.getInsetsController(requireActivity().window, binding.root)

    private fun showMode(mode: ScheduleMode) {
        if (viewModel.mode == ScheduleMode.SEARCH) {
            keyboard().hide(WindowInsetsCompat.Type.ime())
            binding.schedule.editSearch.text = null
        }
        viewModel.update { this.mode = mode }
    }

    private fun showDay(state: RoomState) = with(binding.schedule) {
        val shown = viewModel.shownDay(state.today)
        textPeriod.announce(Schedule.label(shown, "EEEE d MMMM"))
        days.show(state.today, state.bookings, shown) { viewModel.showDay(it) }
        timeline.faces = state.faces
        timeline.show(
            state.bookings.filter { it.day == shown }, Schedule.free(state.bookings, shown, state.today, state.now),
            if (shown == state.today) state.now else 0,
        )
        if (timeline.tag != shown) scrollTimeline.scrollTo(0, 0)
        timeline.tag = shown
    }

    /** The room panel stays green after the form and says for a while that it worked. */
    private fun showSaved(state: RoomState, booking: Booking, said: String) {
        val time = Schedule.label(booking.day, "EEEE d MMMM") + ", " + requireContext().timeRange(booking.start, booking.end)
        binding.state.showGreen(state.room, said, time, read = "$said, $time")
        savedUntil = SystemClock.uptimeMillis() + MESSAGE_MS
        binding.root.postDelayed({ if (_binding != null) viewModel.refresh() }, MESSAGE_MS)
    }

    /** Brings the meeting that was just saved into sight. */
    private fun growIntoPlace(booking: Booking) {
        val row = binding.schedule.timeline.rowAt(booking.start) ?: return
        val card = ItemDayRowBinding.bind(row).card
        card.scaleX = 0.8f
        card.scaleY = 0.8f
        row.doOnLayout {
            row.post { row.requestRectangleOnScreen(Rect(0, 0, row.width, row.height), true) }
            // After the screen has faded in.
            card.animate().scaleX(1f).scaleY(1f).setStartDelay(150).setDuration(350).setInterpolator(OvershootInterpolator(3f))
        }
    }

    private fun showResults(state: RoomState) = with(binding.schedule) {
        val query = viewModel.query.trim()
        // shortcut: only the first 30 are shown, add pages when a room has more meetings in two weeks.
        val found = Schedule.coming(state.bookings, state.today, state.now).filter { booking ->
            (booking.people + requireContext().titleOf(booking, me())).any { it.contains(query, ignoreCase = true) }
        }.take(30)
        val key = listOf(found, query.isEmpty(), state.today, state.faces)
        // Rebuilding on every refresh would lose TalkBack's place.
        if (listResults.tag == key) return@with
        listResults.tag = key
        listResults.removeAllViews()
        when {
            // The names tell why a meeting was found.
            found.isNotEmpty() -> found.forEach { booking ->
                val names = booking.people.sortedByDescending { it == me() }.joinToString { requireContext().nameOf(it, me()) }
                addMeeting(listResults, booking, state, who = names)
            }
            query.isEmpty() -> listResults.addEmpty(R.string.no_meetings_yet)
            else -> listResults.addEmpty(R.string.no_results, R.string.no_results_hint)
        }
    }

    private fun showYou(state: RoomState) = with(binding.you) {
        val coming = Schedule.coming(state.bookings, state.today, state.now)
        val invitations = coming.filter { it.invites(me()) }
        val mine = coming.filter { it.involves(me()) } - invitations.toSet()
        val next = mine.firstOrNull()
        val isNow = next != null && next.day == state.today && next.start <= state.now
        hello.imageMe.setImageResource(characterOf(me(), state.faces))
        hello.textHello.text = getString(R.string.hello, me().substringBefore(' '))
        val left = mine.count { it.day == state.today }
        hello.textIntro.text =
            if (left == 0) getString(R.string.no_more_meetings) else resources.getQuantityString(R.plurals.meetings_left, left, left)
        nextFree().let { free ->
            buttonBook.isVisible = free != null
            if (free == null) return@let
            val (day, start) = free
            buttonBook.text = when {
                day > state.today -> getString(R.string.book_at, Schedule.label(day, "EEE d MMM") + ", " + formatTime(start))
                start > state.now -> getString(R.string.book_at, formatTime(start))
                else -> getString(R.string.book_now)
            }
        }

        val key = listOf(invitations, mine, isNow, state.today, state.faces)
        // Rebuilding on every refresh would lose TalkBack's place.
        if (listMine.tag == key) return@with
        listMine.tag = key
        listMine.removeAllViews()
        // It comes before the invitations, which would push it out of sight.
        if (next != null) {
            addHeading(listMine, if (isNow) R.string.now else R.string.up_next)
            addMeeting(listMine, next, state)
        }
        if (invitations.isNotEmpty()) addHeading(listMine, R.string.invitations)
        invitations.forEach { addMeeting(listMine, it, state, who = getString(R.string.from_person, it.employee), answer = true) }
        if (mine.size > 1) addHeading(listMine, R.string.later)
        mine.drop(1).forEach { addMeeting(listMine, it, state) }
        if (next == null) {
            addHeading(listMine, R.string.your_meetings)
            listMine.addEmpty(R.string.no_meetings_yet, R.string.no_meetings_hint, card = true)
        }
    }

    /** The first free time from the day that the schedule shows, or else from today. Not the last minutes of a half hour. */
    private fun nextFree() = viewModel.state.value?.run {
        val soon = now + 10
        Schedule.nextFree(bookings, today, soon, viewModel.shownDay(today)) ?: Schedule.nextFree(bookings, today, soon)
    }

    private fun addHeading(list: LinearLayout, title: Int) =
        ItemHeadingBinding.inflate(layoutInflater, list, true).root.setText(title)

    /** [who] is a line about its people, and [answer] adds the buttons for an invitation. */
    private fun addMeeting(list: LinearLayout, booking: Booking, state: RoomState, who: String? = null, answer: Boolean = false) {
        val card = ItemMeetingBinding.inflate(layoutInflater, list, true)
        val context = requireContext()
        val title = context.titleOf(booking, me())
        card.root.setCardBackgroundColor(context.getColor(booking.colorFor(me()).fill))
        card.textDay.text = if (booking.day == state.today) getString(R.string.today) else Schedule.label(booking.day, "EEE")
        card.textDate.text = Schedule.label(booking.day, "d")
        card.textTitle.text = title
        card.textTime.text = context.timeRange(booking.start, booking.end)
        card.textWho.isVisible = who != null
        card.textWho.text = who
        // The title needs the width when the font is large.
        card.people.isVisible = resources.configuration.fontScale < 1.3f
        card.people.showFaces(booking.people.map { characterOf(it, state.faces) })
        card.root.contentDescription = Schedule.label(booking.day, "EEEE d MMMM") + ", " + context.describe(booking, me())
        card.root.setOnClickListener { open(booking) }
        card.rowAnswer.isVisible = answer
        card.buttonDecline.contentDescription = getString(R.string.decline_title, title)
        card.buttonAccept.contentDescription = getString(R.string.accept_title, title)
        listOf(card.buttonDecline, card.buttonAccept).forEach { button ->
            button.setOnClickListener {
                val place = list.indexOfChild(card.root)
                answer(booking, accepted = button == card.buttonAccept)
                // To the card that took its place, or else the last one. A heading cannot have the focus.
                (list.children.drop(place).find { it.isFocusable } ?: list.children.lastOrNull { it.isFocusable })?.moveTalkBackHere()
            }
        }
    }

    private fun schedule(day: String, start: Int) =
        findNavController().navigate(R.id.nav_meeting, MeetingFragment.arguments(day, start), navOptions { fade() })

    private fun edit(booking: Booking) = findNavController()
        .navigate(R.id.nav_meeting, MeetingFragment.arguments(booking.day, booking.start, edit = true), navOptions { fade() })

    private fun open(booking: Booking) {
        showMeeting(
            booking, me(), viewModel.state.value?.faces.orEmpty(),
            replace = viewModel::replace, answer = ::answer, edit = ::edit, cancel = ::cancel,
        )
        (activity as? MainActivity)?.ignoreDoubleTap()
    }

    private fun answer(booking: Booking, accepted: Boolean) {
        val answered = booking.answer(me(), accepted)
        viewModel.replace(booking, answered)
        // The next invitation moves up to where this one was.
        (activity as? MainActivity)?.ignoreDoubleTap()
        val title = requireContext().titleOf(booking, me())
        say(getString(if (accepted) R.string.accepted_message else R.string.declined_message, title)) {
            // It may have changed since.
            if (answered in viewModel.state.value?.bookings.orEmpty()) viewModel.replace(answered, booking)
        }
    }

    private fun cancel(booking: Booking) {
        viewModel.cancel(booking)
        say(getString(R.string.cancelled_message, requireContext().titleOf(booking, me())))
    }

    /** TalkBack reads it too. */
    private fun say(message: String, undo: (() -> Unit)? = null) = Snackbar.make(binding.root, message, MESSAGE_MS.toInt()).run {
        snackbar = this
        if (undo != null) setAction(R.string.undo) { undo() }
        // In portrait the button that books is at the bottom too.
        if (binding.root.orientation == LinearLayout.VERTICAL && binding.root.childCount > 1) anchorView = binding.you.root
        show()
    }

    private companion object {
        /** How long a message stays, in the room panel or at the bottom. */
        const val MESSAGE_MS = 5000L

        val MODES = mapOf(
            R.id.mode_day to ScheduleMode.DAY, R.id.mode_week to ScheduleMode.WEEK, R.id.mode_month to ScheduleMode.MONTH,
        )
    }
}

/** How wide the panels of the room are, in dp for the font size. Decides what fits in one row. */
fun Context.leftPanelWidth(stacked: Boolean) =
    resources.configuration.run { screenWidthDp * (if (stacked) 1f else 0.6f) / fontScale }

/** Whether the screen has no height to spare, such as that of a small tablet on its side. */
fun Context.isLow() = resources.configuration.screenHeightDp < LOW

// In dp. Up to Android 14 the size leaves out the system bars, so a tablet of 800dp can say 716.
private const val LOW = 640

/** Puts the title above the segments, which then share the width. For a window that is too narrow for one row. */
fun LinearLayout.stackSegments(group: MaterialButtonToggleGroup) {
    orientation = LinearLayout.VERTICAL
    children.forEach { it.updateLayoutParams { width = ViewGroup.LayoutParams.MATCH_PARENT } }
    group.updateLayoutParams<LinearLayout.LayoutParams> { marginStart = 0 }
    group.children.forEach { segment ->
        segment.updateLayoutParams<LinearLayout.LayoutParams> {
            width = 0
            weight = 1f
        }
    }
}
