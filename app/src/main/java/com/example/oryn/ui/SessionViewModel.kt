package com.example.oryn.ui

import androidx.lifecycle.ViewModel
import com.example.oryn.data.Booking

/** Who is logged in. Held in memory only, so restarting the app logs out. */
class SessionViewModel : ViewModel() {

    /** False until MainActivity has run once in this process. */
    var started = false
    var employee: String? = null

    /** The meeting that the form just saved, and what to say about it. The dashboard shows it once. */
    var saved: Pair<Booking, String>? = null

    /** Elapsed realtime of the last touch. */
    var lastTouch = 0L
}
