package com.example.oryn.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.oryn.MainActivity
import com.example.oryn.R
import com.example.oryn.data.Schedule
import com.example.oryn.databinding.FragmentLoginBinding
import com.example.oryn.ui.SessionViewModel
import com.example.oryn.ui.announce
import com.example.oryn.ui.booking.BookingViewModel
import com.example.oryn.ui.booking.MeetingFragment
import com.example.oryn.ui.booking.RoomState
import com.example.oryn.ui.booking.currentMinute
import com.example.oryn.ui.fade
import com.example.oryn.ui.formatTime
import com.example.oryn.ui.onDone
import com.example.oryn.ui.padForBars
import com.example.oryn.ui.refreshEveryMinute
import com.example.oryn.ui.show
import com.example.oryn.ui.startTyping

/** The room's state, and username and PIN before anything else can be seen. */
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private lateinit var viewModel: LoginViewModel
    private lateinit var room: BookingViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this).get(LoginViewModel::class.java)
        _binding = FragmentLoginBinding.inflate(inflater, container, false)

        binding.root.padForBars(top = true, bottom = true)

        // On a phone the hours need the height of the logo and clock. Above the keyboard the form does.
        val stacked = binding.root.orientation == LinearLayout.VERTICAL
        val phone = stacked && resources.configuration.screenWidthDp < 600
        ViewCompat.setOnApplyWindowInsetsListener(binding.form.root) { _, insets ->
            val typing = insets.isVisible(WindowInsetsCompat.Type.ime())
            _binding?.run {
                form.loginHeader.root.isVisible = !phone && !typing
                // Too little is left of the hours on a phone.
                status.root.isVisible = !(phone && typing)
                // The keyboard takes half of the hours. The chosen one stays in sight.
                if (typing) status.scrollTimeline.post {
                    viewModel.chosen?.let(status.timeline::rowAt)?.let { status.scrollTimeline.smoothScrollTo(0, it.top) }
                }
            }
            insets
        }
        // With a very large font the form would take the whole screen. Half is for the hours, and the form scrolls.
        if (stacked && resources.configuration.run { screenWidthDp / fontScale } < 300) {
            binding.form.root.updateLayoutParams<LinearLayout.LayoutParams> { height = 0; weight = 1f }
            binding.status.textSummary.isVisible = false
            binding.status.state.imageDoor.isVisible = false
        }

        // Only the room's state is used here. A free time can be chosen, and is booked after login.
        room = ViewModelProvider(this).get(BookingViewModel::class.java)
        room.state.observe(viewLifecycleOwner) {
            if (viewModel.chosen != null && !canBook(it)) viewModel.chosen = null
            showChosen()
            binding.status.show(it)
        }
        refreshEveryMinute(room::refresh)
        binding.status.timeline.onBook = { start ->
            viewModel.chosen = start
            room.refresh()
            binding.form.editUsername.startTyping(requireActivity().window)
        }
        binding.form.textNoEmployees.isVisible = !viewModel.hasEmployees
        binding.form.buttonLogIn.setOnClickListener { logIn() }
        binding.form.editPin.onDone { logIn() }
        binding.form.buttonSettings.setOnClickListener { (activity as? MainActivity)?.openSettings() }
        return binding.root
    }

    // Not in onCreateView: restoring saved text is not a touch.
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        // Typing on the on-screen keyboard does not reach onUserInteraction.
        listOf(binding.form.editUsername, binding.form.editPin).forEach { field ->
            field.doAfterTextChanged { activity?.onUserInteraction() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun canBook(state: RoomState) =
        viewModel.chosen in Schedule.starts(state.bookings, state.today, state.today, currentMinute())

    private fun showChosen() {
        val start = viewModel.chosen
        binding.status.timeline.chosen = start
        binding.form.textIntro.announce(
            if (start == null) getString(R.string.log_in_to_book) else getString(R.string.log_in_to_book_at, formatTime(start))
        )
    }

    private fun logIn() {
        // The message about it is already on screen, and this is not a wrong try.
        if (!viewModel.hasEmployees) return
        val pin = binding.form.editPin.text.toString()
        val (employee, error) = if (pin.length < 4) null to getString(R.string.error_pin_length)
        else viewModel.logIn(binding.form.editUsername.text.toString(), pin)
        binding.form.inputPin.error = error
        binding.form.editPin.text = null
        if (employee == null) return
        // Cleared so that coming back here does not restore it.
        binding.form.editUsername.text = null
        WindowCompat.getInsetsController(requireActivity().window, binding.root).hide(WindowInsetsCompat.Type.ime())
        ViewModelProvider(requireActivity()).get(SessionViewModel::class.java).employee = employee.name
        val state = room.state.value
        val start = if (state != null && canBook(state)) viewModel.chosen else null
        // The next person starts without it.
        viewModel.chosen = null
        val fade = navOptions { fade() }
        findNavController().navigate(R.id.nav_booking, null, fade)
        if (state != null && start != null) {
            findNavController().navigate(R.id.nav_meeting, MeetingFragment.arguments(state.today, start), fade)
        }
    }
}
