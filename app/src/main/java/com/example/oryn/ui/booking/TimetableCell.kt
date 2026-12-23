package com.example.oryn.ui.booking

import android.content.Context
import android.content.res.ColorStateList
import android.util.AttributeSet
import com.example.oryn.R
import com.google.android.material.button.MaterialButton

/** A half hour in the timetable: Material's button, changed so that cells of one booking join into one block. */
class TimetableCell(context: Context, attrs: AttributeSet?) : MaterialButton(context, attrs) {

    private val gap = resources.getDimensionPixelSize(R.dimen.spacing_xs)

    /** Colors are color resources. */
    fun show(container: Int, content: Int, joinsAbove: Boolean, joinsBelow: Boolean) {
        backgroundTintList = ColorStateList.valueOf(context.getColor(container))
        setTextColor(context.getColor(content))
        // A joined side pushes its corners out of view. Two others leave as much between them as two columns do.
        insetTop = if (joinsAbove) -gap * 3 else gap / 2
        insetBottom = if (joinsBelow) -gap * 3 else gap / 2
        // Each inset also changed the padding, and cells are recycled.
        setPadding(gap * 2, 0, gap, 0)
    }
}
