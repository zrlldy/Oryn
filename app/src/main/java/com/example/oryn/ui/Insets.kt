package com.example.oryn.ui

import android.view.View
import android.view.Window
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding

/** Adds room for the system bars to this view's own padding, so that its background runs behind them. */
fun View.padForBars(top: Boolean = false, bottom: Boolean = false) {
    val ownTop = paddingTop
    val ownBottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        // MainActivity makes room for the keyboard, which covers the bottom bar.
        val below = maxOf(0, bars.bottom - insets.getInsets(WindowInsetsCompat.Type.ime()).bottom)
        view.updatePadding(top = ownTop + if (top) bars.top else 0, bottom = ownBottom + if (bottom) below else 0)
        insets
    }
}

/** Leaves its height to the rest of the screen for as long as the keyboard is open. */
fun View.hideWhileTyping() = ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
    view.isVisible = !insets.isVisible(WindowInsetsCompat.Type.ime())
    insets
}

/** Puts the cursor in this field and opens the keyboard. */
fun View.startTyping(window: Window) {
    requestFocus()
    WindowCompat.getInsetsController(window, this).show(WindowInsetsCompat.Type.ime())
}
