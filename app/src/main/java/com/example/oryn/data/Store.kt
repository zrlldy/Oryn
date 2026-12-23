package com.example.oryn.data

import android.content.Context
import androidx.core.content.edit
import com.example.oryn.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** [face] is the number of their character. It stays the same when others are removed. */
data class Employee(val name: String, val pin: String, val face: Int = 0)

/** The first character that nobody has. */
fun freeFace(employees: List<Employee>) = (0..employees.size).first { face -> employees.none { it.face == face } }

/**
 * Everything this tablet knows, kept in app-private preferences.
 *
 * shortcut: PINs are stored as plain text (hashing 4 digits protects little), move them to a server
 * when tablets share employees.
 */
class Store(private val context: Context) {

    private val prefs = context.getSharedPreferences("oryn", Context.MODE_PRIVATE)

    var roomName: String
        get() = prefs.getString("room", null) ?: context.getString(R.string.default_room_name)
        set(value) = prefs.edit(commit = true) { putString("room", value) }

    var adminPin: String?
        get() = prefs.getString("adminPin", null)
        set(value) = prefs.edit(commit = true) { putString("adminPin", value) }

    var employees: List<Employee>
        get() = readList("employees") { Employee(it.getString("name"), it.getString("pin"), it.optInt("face", -1)) }
            // Employees saved before this had the character of their place in the list.
            .mapIndexed { place, employee -> if (employee.face < 0) employee.copy(face = place) else employee }
        private set(value) = writeList("employees", value) {
            JSONObject().put("name", it.name).put("pin", it.pin).put("face", it.face)
        }

    /** Everyone's character, by name. */
    val faces get() = employees.associate { it.name to it.face }

    /** Today's bookings and later ones. Past days are dropped at the next write. */
    var bookings: List<Booking>
        get() {
            // Bookings saved without a day are from the day in the old "day" preference.
            val oldDay = prefs.getString("day", null)?.let(Schedule::legacyDay).orEmpty()
            val today = today()
            return readList("bookings") {
                // Bookings made before the booking form have only a time and an employee.
                Booking(
                    it.optString("day", oldDay), it.getInt("start"), it.getInt("end"), it.getString("employee"),
                    subject = it.optString("subject"),
                    guests = it.optJSONArray("guests").read { guest ->
                        Guest(guest.getString("name"), if (guest.has("accepted")) guest.getBoolean("accepted") else null)
                    },
                    agenda = it.optJSONArray("agenda").read { item -> AgendaItem(item.getString("text"), item.getBoolean("done")) },
                    description = it.optString("description"),
                    files = it.optJSONArray("files").read { file -> MeetingFile(file.getString("name"), file.getString("uri")) },
                )
            }.filter { it.day >= today }
        }
        private set(value) = writeList("bookings", value) {
            JSONObject().put("day", it.day).put("start", it.start).put("end", it.end).put("employee", it.employee)
                .put("subject", it.subject)
                // put() leaves out a null, so an unanswered invitation has no "accepted".
                .put("guests", it.guests.write { guest -> JSONObject().put("name", guest.name).put("accepted", guest.accepted) })
                .put("agenda", it.agenda.write { item -> JSONObject().put("text", item.text).put("done", item.done) })
                .put("description", it.description)
                .put("files", it.files.write { file -> JSONObject().put("name", file.name).put("uri", file.uri) })
        }

    fun addEmployee(employee: Employee) {
        employees = employees + employee.copy(face = freeFace(employees))
    }

    /** Also removes their bookings, which nobody else could cancel, and their invitations. */
    fun removeEmployee(employee: Employee) {
        bookings = bookings.filter { it.employee != employee.name }
            .map { booking -> booking.copy(guests = booking.guests.filter { it.name != employee.name }) }
        employees = employees - employee
    }

    fun book(booking: Booking) {
        bookings = bookings + booking
    }

    fun cancel(booking: Booking) {
        bookings = bookings - booking
    }

    fun replace(old: Booking, new: Booking) {
        bookings = bookings.map { if (it == old) new else it }
    }

    /** Returns the error to show, or null when the PIN is accepted. [counter] keeps admin and booking tries apart. */
    fun checkPin(counter: String, wrongMessage: Int = R.string.error_wrong_pin, isCorrect: () -> Boolean): String? {
        val now = System.currentTimeMillis()
        val lock = PinLock(prefs.getInt("wrong_$counter", 0), prefs.getLong("locked_$counter", 0))
        if (lock.secondsLeft(now) > 0) return lockedMessage(lock.secondsLeft(now))
        val correct = isCorrect()
        val next = if (correct) PinLock() else lock.afterWrong(now)
        prefs.edit(commit = true) {
            putInt("wrong_$counter", next.wrong)
            putLong("locked_$counter", next.lockedUntil)
        }
        return when {
            correct -> null
            next.secondsLeft(now) > 0 -> lockedMessage(next.secondsLeft(now))
            else -> context.getString(wrongMessage)
        }
    }

    private fun lockedMessage(seconds: Int) = context.getString(R.string.error_locked, seconds)

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())

    private fun <T> readList(key: String, read: (JSONObject) -> T): List<T> =
        JSONArray(prefs.getString(key, "[]")).read(read)

    private fun <T> writeList(key: String, items: List<T>, write: (T) -> JSONObject) =
        prefs.edit(commit = true) { putString(key, items.write(write).toString()) }

    private fun <T> JSONArray?.read(read: (JSONObject) -> T): List<T> =
        if (this == null) emptyList() else List(length()) { read(getJSONObject(it)) }

    private fun <T> List<T>.write(write: (T) -> JSONObject) = JSONArray(map(write))
}
