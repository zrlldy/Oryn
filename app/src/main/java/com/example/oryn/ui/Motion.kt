package com.example.oryn.ui

import androidx.navigation.NavOptionsBuilder
import com.example.oryn.R

/** The new screen fades in over the old one. What both have in the same place, such as the room panel, seems to stay. */
fun NavOptionsBuilder.fade() = anim {
    enter = R.animator.fade_in
    exit = R.animator.hold
    popEnter = R.animator.hold
    popExit = R.animator.fade_out
}
