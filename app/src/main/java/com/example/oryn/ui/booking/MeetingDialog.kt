package com.example.oryn.ui.booking

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.example.oryn.R
import com.example.oryn.data.Booking
import com.example.oryn.data.Schedule
import com.example.oryn.databinding.DialogMeetingBinding
import com.example.oryn.databinding.ItemAgendaCheckBinding
import com.example.oryn.databinding.ItemFileBinding
import com.example.oryn.databinding.ItemPersonBinding
import com.example.oryn.ui.moveTalkBackHere
import com.example.oryn.ui.showWhile
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

/** Of the details dialog, in dp. */
private const val WIDTH = 582

/** Shows what a meeting is about. Only the people in it see more than who and when. */
fun Fragment.showMeeting(
    booking: Booking, me: String, faces: Map<String, Int>, replace: (old: Booking, new: Booking) -> Unit,
    answer: (Booking, accepted: Boolean) -> Unit, edit: (Booking) -> Unit, cancel: (Booking) -> Unit,
) {
    val binding = DialogMeetingBinding.inflate(layoutInflater)
    val context = requireContext()
    val dp = resources.displayMetrics.density
    val edge = (24 * dp).toInt()
    val dialog = MaterialAlertDialogBuilder(context).setView(binding.root)
        .setBackgroundInsetTop(edge).setBackgroundInsetBottom(edge).setBackgroundInsetStart(edge).setBackgroundInsetEnd(edge)
        .create()
    // Ticking the topics saves a new version of the booking.
    var saved = booking
    val mine = booking.employee == me
    val guest = booking.guests.find { it.name == me }
    val inside = mine || guest != null

    with(binding) {
        cardWhen.setCardBackgroundColor(context.getColor(booking.colorFor(me).fill))
        textDay.text = Schedule.label(booking.day, "EEE")
        textDate.text = Schedule.label(booking.day, "d")
        textTitle.text = context.titleOf(booking, me)
        textWhen.text = Schedule.label(booking.day, "EEEE d MMMM") + "\n" + context.timeRange(booking.start, booking.end)
        buttonClose.setOnClickListener { dialog.dismiss() }

        fun addPerson(name: String, answer: Int) {
            val person = ItemPersonBinding.inflate(layoutInflater, listPeople, true)
            // The card is for people who can be tapped. Without it they start in line with the texts below, and a short name needs no second line.
            person.root.strokeWidth = 0
            person.column.gravity = Gravity.START
            // The picture has 3dp of its own around the face.
            person.imageFace.translationX = -3 * dp
            listOf(person.textName, person.textAnswer).forEach { it.gravity = Gravity.START }
            person.textName.minLines = 1
            person.show(context.nameOf(name, me), characterOf(name, faces))
            person.textAnswer.setText(answer)
            person.textAnswer.isVisible = true
            person.root.contentDescription = "${person.textName.text}, ${person.textAnswer.text}"
        }
        addPerson(booking.employee, R.string.booked_it)
        booking.guests.forEach {
            addPerson(it.name, if (it.accepted == null) R.string.no_answer else if (it.accepted) R.string.coming else R.string.not_coming)
        }

        val notes = inside && booking.description.isNotEmpty()
        headingNotes.isVisible = notes
        textDescription.isVisible = notes
        textDescription.text = booking.description
        headingAgenda.isVisible = inside && booking.agenda.isNotEmpty()
        if (inside) booking.agenda.forEachIndexed { index, item ->
            val box = ItemAgendaCheckBinding.inflate(layoutInflater, listAgenda, true).root
            box.text = item.text
            box.isChecked = item.done
            box.setOnCheckedChangeListener { _, done ->
                val new = saved.copy(agenda = saved.agenda.mapIndexed { i, old -> if (i == index) old.copy(done = done) else old })
                replace(saved, new)
                saved = new
            }
        }
        headingFiles.isVisible = inside && booking.files.isNotEmpty()
        if (inside) booking.files.forEach { file ->
            val link = ItemFileBinding.inflate(layoutInflater, listFiles, true).root
            link.text = file.name
            link.setOnClickListener { openFile(file.uri.toUri()) }
        }

        fun choose(action: () -> Unit) {
            dialog.dismiss()
            action()
        }

        fun askToCancel() {
            partDetails.isVisible = false
            partCancel.isVisible = true
            textTell.isVisible = booking.people.size > 1
            buttonSecond.setText(R.string.keep_meeting)
            buttonSecond.setOnClickListener { dialog.dismiss() }
            buttonFirst.setText(R.string.cancel_meeting)
            buttonFirst.setOnClickListener { choose { cancel(saved) } }
            // TalkBack goes on at the question.
            textAsk.moveTalkBackHere()
        }
        rowButtons.isVisible = inside
        // A guest who answered can still give the other answer.
        buttonFirst.isVisible = mine || guest?.accepted != true
        buttonFirst.setText(if (mine) R.string.edit else R.string.accept)
        buttonFirst.setOnClickListener { choose { if (mine) edit(saved) else answer(saved, true) } }
        buttonSecond.isVisible = mine || guest?.accepted != false
        buttonSecond.setText(if (mine) R.string.cancel_meeting else R.string.not_coming)
        buttonSecond.setOnClickListener { if (mine) askToCancel() else choose { answer(saved, false) } }
    }
    // TalkBack reads it when the dialog opens.
    dialog.window?.setTitle(context.describe(booking, me))
    dialog.showWhile(viewLifecycleOwner)
    val width = (WIDTH * dp).toInt() + 2 * edge
    dialog.window?.setLayout(minOf(width, resources.displayMetrics.widthPixels), ViewGroup.LayoutParams.WRAP_CONTENT)
}

private fun Fragment.openFile(uri: Uri) = try {
    startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
} catch (_: ActivityNotFoundException) {
    Snackbar.make(requireView(), R.string.cannot_open_file, Snackbar.LENGTH_LONG).show()
} catch (_: SecurityException) {
    // The file was deleted, or its app took back the permission.
    Snackbar.make(requireView(), R.string.cannot_open_file, Snackbar.LENGTH_LONG).show()
}
