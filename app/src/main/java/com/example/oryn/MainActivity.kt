package com.example.oryn

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import com.example.oryn.data.Login
import com.example.oryn.data.Store
import com.example.oryn.databinding.ActivityMainBinding
import com.example.oryn.ui.ReportTalkBack
import com.example.oryn.ui.SessionViewModel
import com.example.oryn.ui.fade
import com.example.oryn.ui.padForBars
import com.example.oryn.ui.showPinDialog

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var navController: NavController
    private lateinit var navHost: NavHostFragment
    private lateinit var session: SessionViewModel

    private val handler = Handler(Looper.getMainLooper())
    private val idle = Runnable { logOut() }

    /** Touches that begin before this uptime do nothing. */
    private var deafUntil = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 15 and later always do this. Older versions must be asked.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        // Each screen draws behind the bars and pads itself. Only the keyboard and the sides are handled here.
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { root, insets ->
            val sides = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            root.setPadding(sides.left, 0, sides.right, insets.getInsets(WindowInsetsCompat.Type.ime()).bottom)
            insets
        }
        binding.toolbar.padForBars(top = true)

        session = ViewModelProvider(this).get(SessionViewModel::class.java)
        navHost = binding.navHostFragment.getFragment()
        navController = navHost.navController
        appBarConfiguration = AppBarConfiguration(setOf(R.id.nav_login, R.id.nav_booking))
        setupActionBarWithNavController(navController, appBarConfiguration)
        navController.addOnDestinationChangedListener { _, destination, _ ->
            if (destination.id == R.id.nav_login) session.employee = null
            ignoreDoubleTap()
            // The other screens have their own controls.
            binding.toolbar.isVisible = destination.id == R.id.nav_settings
            // The panels have the height of the bar, and their own clock.
            val bars = WindowCompat.getInsetsController(window, binding.root)
            bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (destination.id == R.id.nav_settings) bars.show(WindowInsetsCompat.Type.statusBars())
            else bars.hide(WindowInsetsCompat.Type.statusBars())
        }
        if (!session.started) {
            // A new process: nobody is logged in, whatever screen Android restored or the launch intent asked for.
            session.started = true
            session.lastTouch = SystemClock.elapsedRealtime()
            if (navController.currentDestination?.id != R.id.nav_login) logOut()
        }
        binding.root.accessibilityDelegate = ReportTalkBack(this)
    }

    // The timer stops with the activity, because navigation is ignored then.
    override fun onStart() {
        super.onStart()
        startIdleTimer()
    }

    override fun onStop() {
        super.onStop()
        handler.removeCallbacks(idle)
    }

    /** Call it when something else comes in the place of what was tapped. The second tap of a double tap must not hit that. */
    fun ignoreDoubleTap() {
        deafUntil = SystemClock.uptimeMillis() + 500
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean =
        event.downTime < deafUntil || super.dispatchTouchEvent(event)

    override fun onUserInteraction() {
        super.onUserInteraction()
        session.lastTouch = SystemClock.elapsedRealtime()
        startIdleTimer()
    }

    private fun startIdleTimer() {
        handler.removeCallbacks(idle)
        handler.postDelayed(idle, Login.idleLeft(session.lastTouch, SystemClock.elapsedRealtime()))
    }

    /** Back to a new login screen, so nothing typed or opened before stays. */
    fun logOut() {
        navController.navigate(R.id.nav_login, null, navOptions {
            popUpTo(R.id.mobile_navigation) { inclusive = true }
            fade()
        })
    }

    override fun onSupportNavigateUp(): Boolean =
        navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()

    /** The first person to open Settings chooses the admin PIN. */
    fun openSettings() {
        val store = Store(this)
        val adminPin = store.adminPin
        // Owned by the screen under it, so logging out closes it.
        val screen = navHost.childFragmentManager.primaryNavigationFragment?.viewLifecycleOwner ?: return
        showPinDialog(
            this, screen,
            title = getString(if (adminPin == null) R.string.create_admin_pin else R.string.enter_admin_pin),
            action = R.string.action_continue,
        ) { pin ->
            val error = if (adminPin == null) null else store.checkPin("admin") { pin == adminPin }
            if (error == null) {
                if (adminPin == null) store.adminPin = pin
                // Touches in the dialog do not reach onUserInteraction.
                onUserInteraction()
                navController.navigate(R.id.nav_settings, null, navOptions { fade() })
            }
            error
        }
    }
}
