package com.example.oryn.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.oryn.MainActivity
import com.example.oryn.R
import com.example.oryn.data.Employee
import com.example.oryn.databinding.FragmentSettingsBinding
import com.example.oryn.databinding.ItemEmployeeBinding
import com.example.oryn.ui.SessionViewModel
import com.example.oryn.ui.booking.characterOf
import com.example.oryn.ui.onDone
import com.example.oryn.ui.padForBars
import com.example.oryn.ui.showWhile
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/** Room name and employees. MainActivity asks for the admin PIN before opening it. */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private lateinit var viewModel: SettingsViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(this).get(SettingsViewModel::class.java)
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)

        binding.page.padForBars(bottom = true)
        binding.editRoom.setText(viewModel.roomName)
        binding.buttonSaveRoom.setOnClickListener {
            val name = binding.editRoom.text.toString().trim()
            binding.inputRoom.error = if (name.isEmpty()) getString(R.string.error_name_empty) else null
            if (name.isNotEmpty()) {
                viewModel.roomName = name
                Snackbar.make(binding.root, R.string.saved, Snackbar.LENGTH_SHORT).show()
            }
        }
        binding.buttonAdd.setOnClickListener { addEmployee() }
        // The keyboard can cover the button, so its Done key adds too.
        binding.editPin.onDone { addEmployee() }
        viewModel.employees.observe(viewLifecycleOwner) { employees ->
            binding.textNoEmployees.isVisible = employees.isEmpty()
            binding.listEmployees.removeAllViews()
            employees.forEach { employee ->
                val row = ItemEmployeeBinding.inflate(inflater, binding.listEmployees, true)
                row.imageFace.setImageResource(characterOf(employee.face))
                row.textName.text = employee.name
                row.buttonRemove.contentDescription = getString(R.string.remove_employee, employee.name)
                row.buttonRemove.setOnClickListener { confirmRemove(employee) }
            }
        }
        return binding.root
    }

    // Not in onCreateView: restoring saved text is not a touch.
    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        // Typing on the on-screen keyboard does not reach onUserInteraction.
        listOf(binding.editRoom, binding.editName, binding.editPin).forEach { field ->
            field.doAfterTextChanged { activity?.onUserInteraction() }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun addEmployee() {
        val name = binding.editName.text.toString().trim()
        val pin = binding.editPin.text.toString()
        val nameError = viewModel.nameError(name)
        val pinError = viewModel.pinError(pin)
        binding.inputName.error = nameError?.let(::getString)
        binding.inputPin.error = pinError?.let(::getString)
        if (nameError != null || pinError != null) return
        viewModel.add(Employee(name, pin))
        binding.editName.text = null
        binding.editPin.text = null
        binding.editName.requestFocus()
    }

    private fun confirmRemove(employee: Employee) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.remove_employee, employee.name))
            .setMessage(R.string.remove_message)
            .setNegativeButton(R.string.action_back, null)
            .setPositiveButton(R.string.action_remove) { _, _ -> remove(employee) }
            .create()
            .showWhile(viewLifecycleOwner)
    }

    private fun remove(employee: Employee) {
        activity?.onUserInteraction()
        viewModel.remove(employee)
        val session = ViewModelProvider(requireActivity()).get(SessionViewModel::class.java)
        if (employee.name == session.employee) (requireActivity() as MainActivity).logOut()
    }
}
