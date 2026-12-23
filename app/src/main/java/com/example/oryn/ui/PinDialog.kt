package com.example.oryn.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.oryn.R
import com.example.oryn.databinding.DialogPinBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Locale

/** Such as "9:30 AM". The no-break space keeps AM or PM on the same line as its time. */
fun formatTime(minutes: Int): String = String.format(
    Locale.ROOT, "%d:%02d%c%s",
    (minutes / 60 + 11) % 12 + 1, minutes % 60, Typography.nbsp, if (minutes < 12 * 60) "AM" else "PM",
)

/** Written with at most one decimal: 2 or 2.5. */
fun Context.hoursText(minutes: Int) = getString(
    R.string.hours, if (minutes % 60 == 0) (minutes / 60).toString() else String.format(Locale.getDefault(), "%.1f", minutes / 60f),
)

/** Runs [submit] for the keyboard's Done key. A physical Enter key reports press and release, and must submit once. */
fun TextView.onDone(submit: () -> Unit) = setOnEditorActionListener { _, id, event ->
    (id == EditorInfo.IME_ACTION_DONE).also { if (it && event?.action != KeyEvent.ACTION_UP) submit() }
}

/** Sets a text that TalkBack reads when it changes. Setting the same text again would read it again. */
fun TextView.announce(new: CharSequence) {
    if (text.toString() != new.toString()) text = new
}

/** Moves TalkBack to this view, after the one it was on is gone. */
fun View.moveTalkBackHere() {
    // The input focus went to the first view on the screen, and TalkBack would follow it there.
    if (!isInTouchMode) requestFocus()
    performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null)
}

/** TalkBack's gestures do not reach onUserInteraction. The events they cause in this window do. */
class ReportTalkBack(private val activity: Activity) : View.AccessibilityDelegate() {
    override fun onRequestSendAccessibilityEvent(host: ViewGroup, child: View, event: AccessibilityEvent): Boolean {
        if (event.eventType == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED ||
            event.eventType == AccessibilityEvent.TYPE_VIEW_CLICKED
        ) activity.onUserInteraction()
        return super.onRequestSendAccessibilityEvent(host, child, event)
    }
}

/** Shows the dialog and closes it with [owner], so logging out leaves nothing open. Touching it counts as using the app. */
fun AlertDialog.showWhile(owner: LifecycleOwner) {
    val closeWithOwner = object : DefaultLifecycleObserver {
        override fun onDestroy(owner: LifecycleOwner) = dismiss()
    }
    owner.lifecycle.addObserver(closeWithOwner)
    setOnDismissListener { owner.lifecycle.removeObserver(closeWithOwner) }
    show()
    // A dialog has its own window, so its touches do not reach the activity.
    val activity = generateSequence(context) { (it as? ContextWrapper)?.baseContext }.firstNotNullOfOrNull { it as? Activity }
    val window = window
    if (activity == null || window == null) return
    window.decorView.accessibilityDelegate = ReportTalkBack(activity)
    val callback = window.callback
    window.callback = object : Window.Callback by callback {
        override fun dispatchTouchEvent(event: MotionEvent): Boolean {
            activity.onUserInteraction()
            return callback.dispatchTouchEvent(event)
        }
    }
}

/** Asks for a PIN and stays open until [onSubmit] returns null; any other result is shown as the error. */
fun showPinDialog(
    context: Context,
    owner: LifecycleOwner,
    title: String,
    action: Int,
    onSubmit: (pin: String) -> String?,
) {
    val binding = DialogPinBinding.inflate(LayoutInflater.from(context))
    val dialog = MaterialAlertDialogBuilder(context)
        .setTitle(title)
        .setView(binding.root)
        .setNegativeButton(R.string.action_back, null)
        .setPositiveButton(action, null)
        .create()

    // A listener passed to setPositiveButton would close the dialog even when the PIN is wrong.
    dialog.setOnShowListener {
        val submit = {
            val pin = binding.editPin.text.toString()
            val error = if (pin.length < 4) context.getString(R.string.error_pin_length)
            else onSubmit(pin)
            if (error == null) dialog.dismiss() else {
                binding.editPin.text = null
                binding.inputPin.error = error
            }
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { submit() }
        binding.editPin.onDone { submit() }
        // Typing in a dialog does not reach the activity's onUserInteraction.
        binding.editPin.doAfterTextChanged { (context as? Activity)?.onUserInteraction() }
        binding.editPin.requestFocus()
    }
    dialog.showWhile(owner)
}
