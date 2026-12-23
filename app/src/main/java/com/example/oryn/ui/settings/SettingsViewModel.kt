package com.example.oryn.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.oryn.R
import com.example.oryn.data.Employee
import com.example.oryn.data.Store

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)
    private val _employees = MutableLiveData(store.employees)
    val employees: LiveData<List<Employee>> = _employees

    var roomName by store::roomName

    /** The string resource of the problem, or null. */
    fun nameError(name: String): Int? = when {
        name.isEmpty() -> R.string.error_name_empty
        store.employees.any { it.name.equals(name, ignoreCase = true) } -> R.string.error_name_taken
        else -> null
    }

    fun pinError(pin: String): Int? = if (pin.length != 4) R.string.error_pin_length else null

    fun add(employee: Employee) {
        store.addEmployee(employee)
        _employees.value = store.employees
    }

    fun remove(employee: Employee) {
        store.removeEmployee(employee)
        _employees.value = store.employees
    }
}
