package com.example.oryn.ui.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.oryn.R
import com.example.oryn.data.Employee
import com.example.oryn.data.Login
import com.example.oryn.data.Store

class LoginViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)

    /** The free time that was tapped, to book after login. */
    var chosen: Int? = null

    val hasEmployees get() = store.employees.isNotEmpty()

    /** Returns the employee, or the error to show. */
    fun logIn(username: String, pin: String): Pair<Employee?, String?> {
        val employee = Login.find(store.employees, username, pin)
        val error = store.checkPin("booking", R.string.error_wrong_login) { employee != null }
        return if (error == null) employee to null else null to error
    }
}
