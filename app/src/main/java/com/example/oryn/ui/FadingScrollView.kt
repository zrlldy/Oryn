package com.example.oryn.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.util.AttributeSet
import androidx.core.widget.NestedScrollView

/**
 * A scroll view on a white panel, or on the color of its own background. Its ends fade to that color, which shows that
 * there is more. Without the color Android fades with a layer, which leaves a dark line along the panel's corners.
 * Padding goes on the content, or the fade stops above the edge.
 */
class FadingScrollView(context: Context, attrs: AttributeSet?) : NestedScrollView(context, attrs) {

    init {
        isVerticalFadingEdgeEnabled = true
        setFadingEdgeLength((32 * resources.displayMetrics.density).toInt())
    }

    override fun getSolidColor() = (background as? ColorDrawable)?.color ?: Color.WHITE
}
