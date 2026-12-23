package com.example.oryn.ui.booking

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.children
import androidx.core.view.doOnLayout
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.widget.NestedScrollView
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.oryn.R
import com.example.oryn.data.AgendaItem
import com.example.oryn.data.Booking
import com.example.oryn.data.MeetingFile
import com.example.oryn.data.Schedule
import com.example.oryn.databinding.FragmentMeetingBinding
import com.example.oryn.databinding.ItemAgendaFieldBinding
import com.example.oryn.databinding.ItemFileBinding
import com.example.oryn.databinding.ItemPersonBinding
import com.example.oryn.databinding.ItemTimeBinding
import com.example.oryn.ui.SessionViewModel
import com.example.oryn.ui.formatTime
import com.example.oryn.ui.hideWhileTyping
import com.example.oryn.ui.moveTalkBackHere
import com.example.oryn.ui.padForBars
import com.example.oryn.ui.showChoice
import com.example.oryn.ui.startTyping
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup

/** The booking form, for a new meeting or one of your own: when on the left, what and who on the right. */
class MeetingFragment : Fragment() {

    private var _binding: FragmentMeetingBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private lateinit var viewModel: MeetingViewModel

    /** A button for each half hour, by its start. */
    private val times = mutableMapOf<Int, MaterialButton>()
    private val pickFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let(::attach) }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMeetingBinding.inflate(inflater, container, false)
        // In one column the page scrolls, up to the top of the screen.
        val page = (binding.root.children.first() as? NestedScrollView)?.children?.first()
        page?.padForBars(top = true)
        binding.root.padForBars(top = page == null, bottom = true)
        viewModel = ViewModelProvider(this).get(MeetingViewModel::class.java)
        val session = ViewModelProvider(requireActivity()).get(SessionViewModel::class.java)
        // Android restored this screen in a new process. MainActivity goes to login.
        val me = session.employee ?: return binding.root
        with(requireArguments()) { viewModel.open(getString(DAY)!!, getInt(START), getBoolean(EDIT), me) }

        // A low screen has no room for the logo and clock, and above a keyboard none for the buttons.
        val low = requireContext().isLow()
        if (low) binding.footer.root.hideWhileTyping()
        // Only the wide layout has it.
        binding.root.findViewById<View>(R.id.brand)?.run { if (low) isVisible = false else hideWhileTyping() }
        with(binding.time) {
            val width = requireContext().leftPanelWidth(stacked = binding.root.orientation == LinearLayout.VERTICAL)
            if (width < 560) header.stackSegments(groupLength)
            groupLength.addOnButtonCheckedListener { _, id, checked ->
                val end = viewModel.draft.start + if (id == R.id.length_hour) 2 * Schedule.SLOT else Schedule.SLOT
                if (checked && end != viewModel.draft.end) {
                    change { copy(end = end) }
                    showTime()
                }
            }
            times.clear()
            // A row is four hours, two, or one.
            listOf(gridMorning, gridAfternoon).forEach { it.columnCount = if (width < 300) 2 else if (width < 560) 4 else 8 }
            for (start in Schedule.OPEN until Schedule.CLOSE step Schedule.SLOT) addTime(if (start < NOON) gridMorning else gridAfternoon, start)
        }
        with(binding.what) {
            // The tablet is shared, so the form says whose meeting it is.
            hello.imageMe.setImageResource(characterOf(me, viewModel.faces))
            hello.textHello.setText(if (viewModel.original == null) R.string.new_meeting else R.string.edit_meeting)
            hello.textIntro.text = getString(if (viewModel.original == null) R.string.booking_as else R.string.booked_by, me)
            editSubject.setText(viewModel.draft.subject)
            editSubject.doAfterTextChanged { change { copy(subject = it.toString()) } }
            editDescription.setText(viewModel.draft.description)
            editDescription.doAfterTextChanged { change { copy(description = it.toString()) } }
            // One empty line to start with.
            repeat(maxOf(1, viewModel.draft.agenda.size)) { addAgendaField() }
            buttonAddItem.setOnClickListener { addAgendaField().startTyping(requireActivity().window) }
            buttonAttach.setOnClickListener { pickFile.launch(arrayOf("*/*")) }
            buttonDetails.setOnClickListener {
                viewModel.detailsOpen = true
                showDetails()
                ItemAgendaFieldBinding.bind(listAgenda.getChildAt(0)).editItem.moveTalkBackHere()
            }
        }
        with(binding.footer) {
            buttonBack.setOnClickListener { findNavController().navigateUp() }
            buttonBook.setOnClickListener {
                val saved = viewModel.save()
                if (saved == null) {
                    val lost = viewModel.draft
                    viewModel.chooseDay(lost.day)
                    val day = if (viewModel.draft.day == lost.day) "" else Schedule.label(lost.day, "EEE d MMM") + ", "
                    showTime(taken = day + formatTime(lost.start))
                } else {
                    session.saved = saved to getString(if (viewModel.original == null) R.string.booked_message else R.string.saved)
                    findNavController().navigateUp()
                }
            }
        }
        showTime()
        showDetails()
        showPeople(me)
        showFiles()
        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun change(new: Booking.() -> Booking) {
        // Typing on the on-screen keyboard does not reach onUserInteraction.
        activity?.onUserInteraction()
        viewModel.draft = viewModel.draft.new()
    }

    private fun addTime(grid: GridLayout, start: Int) {
        val button = ItemTimeBinding.inflate(layoutInflater, grid, true).root
        // The heading above it says whether it is morning.
        button.text = formatTime(start).substringBefore(Typography.nbsp)
        button.contentDescription = formatTime(start)
        button.setOnClickListener {
            viewModel.chooseStart(start)
            showTime()
        }
        times[start] = button
    }

    /** [taken] is a time that was lost while the form was open. */
    private fun showTime(taken: String? = null) {
        val draft = viewModel.draft
        val range = requireContext().timeRange(draft.start, draft.end)
        val hour = draft.end - draft.start > Schedule.SLOT
        val note = when {
            taken != null -> getString(R.string.no_longer_free, taken)
            viewModel.original == null -> getString(R.string.not_booked_yet)
            viewModel.moved -> getString(R.string.not_saved_yet)
            else -> getString(R.string.meeting_booked)
        }
        binding.state.showChoice(
            note, range,
            getString(R.string.time_length, Schedule.label(draft.day, "EEEE d MMMM"), getString(if (hour) R.string.one_hour else R.string.half_hour)),
            taken = taken != null,
        )
        showTell()
        binding.footer.buttonBook.text = if (viewModel.original == null) getString(R.string.book_at, range) else getString(R.string.save_changes)

        val days = viewModel.days()
        binding.time.days.show(viewModel.today, viewModel.others, draft.day, open = { it in days }) { day ->
            viewModel.chooseDay(day)
            showTime()
        }
        val starts = viewModel.starts()
        times.forEach { (start, button) ->
            button.isEnabled = start in starts
            button.isChecked = start == draft.start
        }
        binding.time.lengthHalf.isEnabled = draft.start in viewModel.starts(minutes = Schedule.SLOT)
        binding.time.lengthHour.isEnabled = draft.start in viewModel.starts(minutes = 2 * Schedule.SLOT)
        binding.time.groupLength.check(if (hour) R.id.length_hour else R.id.length_half)
    }

    private fun showTell() {
        val again = viewModel.moved && viewModel.draft.guests.isNotEmpty()
        binding.what.textTell.setText(if (again) R.string.tell_guests_again else R.string.tell_guests)
    }

    private fun showDetails() = with(binding.what) {
        buttonDetails.isVisible = !viewModel.detailsOpen
        partDetails.isVisible = viewModel.detailsOpen
    }

    private fun showPeople(me: String) = with(binding.what) {
        val names = viewModel.faces.keys - me
        textNoGuests.isVisible = names.isEmpty()
        textTell.isVisible = names.isNotEmpty()
        groupGuests.isVisible = names.isNotEmpty()
        if (names.isNotEmpty()) groupGuests.doOnLayout { it.post { groupGuests.fillRows() } }
        names.forEach { name ->
            val person = ItemPersonBinding.inflate(layoutInflater, groupGuests, true)
            person.show(name, characterOf(name, viewModel.faces))
            person.root.contentDescription = name
            person.root.isCheckable = true
            fun showInvited() {
                person.root.isChecked = viewModel.draft.guests.any { it.name == name }
                // TalkBack says nothing about the check mark of a card.
                ViewCompat.setStateDescription(person.root, getString(if (person.root.isChecked) R.string.invited else R.string.not_invited))
            }
            showInvited()
            person.root.setOnClickListener {
                viewModel.toggleGuest(name)
                showInvited()
                showTell()
            }
        }
    }

    private fun addAgendaField(): View {
        val list = binding.what.listAgenda
        val index = list.childCount
        val field = ItemAgendaFieldBinding.inflate(layoutInflater, list, true)
        field.root.hint = getString(R.string.topic_number, index + 1)
        if (index >= viewModel.draft.agenda.size) viewModel.draft = viewModel.draft.run { copy(agenda = agenda + AgendaItem("")) }
        field.editItem.setText(viewModel.draft.agenda[index].text)
        field.editItem.doAfterTextChanged { text ->
            change { copy(agenda = agenda.mapIndexed { i, item -> if (i == index) item.copy(text = text.toString()) else item }) }
        }
        return field.editItem
    }

    private fun attach(uri: Uri) {
        val resolver = requireContext().contentResolver
        // Without this the file can be opened only until the app restarts.
        resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
        change { copy(files = files + MeetingFile(name ?: uri.lastPathSegment.orEmpty(), uri.toString())) }
        if (_binding != null) showFiles()
    }

    private fun showFiles() {
        val list = binding.what.listFiles
        list.removeAllViews()
        viewModel.draft.files.forEach { file ->
            val link = ItemFileBinding.inflate(layoutInflater, list, true).root
            link.text = getString(R.string.remove_file, file.name)
            link.setIconResource(R.drawable.ic_close)
            link.setOnClickListener {
                change { copy(files = files - file) }
                showFiles()
                binding.what.buttonAttach.moveTalkBackHere()
            }
        }
    }

    /** Widens the cards, so that those in a full row share its width. */
    private fun ChipGroup.fillRows() {
        val gap = chipSpacingHorizontal
        val columns = maxOf(1, (width + gap) / (children.first().width + gap))
        children.forEach { card -> card.updateLayoutParams { width = (this@fillRows.width + gap) / columns - gap } }
    }

    companion object {
        private const val DAY = "day"
        private const val START = "start"
        private const val EDIT = "edit"
        private const val NOON = 12 * 60

        fun arguments(day: String, start: Int, edit: Boolean = false) = bundleOf(DAY to day, START to start, EDIT to edit)
    }
}
