# Timetable Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Employees book today or up to 13 days ahead on a timetable with a week view and a day view.

**Architecture:** Each `Booking` carries its day. Booking and selection rules stay in plain Kotlin in `Schedule`. One RecyclerView grid draws both views: the day view is the same grid with one day column.

**Tech Stack:** Kotlin, XML views, ViewBinding, RecyclerView, Material 3, JUnit 4. No new dependencies.

**Spec:** `docs/superpowers/specs/2026-12-22-timetable-design.md`. It continues `docs/superpowers/plans/2026-12-22-login.md` and replaces Tasks 3 and 4 there, so numbering starts at 3.

## Global Constraints

- Hours 08:00 to 18:00, 30-minute rows, 60 minutes at most, today plus 13 days.
- Days are `yyyy-MM-dd` strings with `Locale.ROOT` digits. minSdk is 24: no `java.time`.
- Layouts use theme attributes and `@dimen/spacing_*`. Cells are at least 48dp high. State is never shown by color alone.
- Set `JAVA_HOME` as in `CLAUDE.md`. The project is not a git repository, so there are no commit steps.
- Do not run `connectedDebugAndroidTest` or clear app data: either can erase the employees on the emulator.

## Review Focus

- The app is updated with bookings already saved today: they stay (Task 3).
- Midnight passes while the timetable is open: the days move on and a selection in the past is cleared (Task 4).
- Another booking or the clock makes the selection invalid before Book is tapped: nothing is booked and a message says why (Task 4).
- An employee is removed: their future bookings go too (Task 3).
- The selection crosses closing time or an existing booking: it stays at 30 minutes (Task 3).

---

### Task 3: Bookings with dates

**Files:** Modify `data/Schedule.kt`, `data/Store.kt`, and `ui/booking/*` only as far as needed to compile and still show today; test `app/src/test/java/com/example/oryn/data/ScheduleTest.kt`. Source paths are under `app/src/main/java/com/example/oryn/`.

**Interfaces:** Produces
- `data class Booking(val day: String, val start: Int, val end: Int, val employee: String)`
- `data class Selection(val day: String, val start: Int, val minutes: Int)`
- In `Schedule`: `const val DAYS_AHEAD = 13`; `fun addDays(day: String, days: Int): String`; `fun legacyDay(saved: String): String` (the old format is year-dayOfYear); `fun slots(bookings, day: String, today: String, now: Int): List<Slot>`; `fun bookingAt(bookings, day: String, minute: Int): Booking?`; `fun canBook(bookings, day: String, start: Int, minutes: Int, today: String, now: Int): Boolean`; `fun freeUntil(bookings, day: String, now: Int): Int`; `fun select(current: Selection?, bookings, day: String, start: Int, today: String, now: Int): Selection?`
- `Store.today(): String`

- [ ] **Step 1: Write the failing tests**, and adapt the existing ones to the new signatures

```kotlin
assertEquals("2027-01-01", Schedule.addDays("2026-12-31", 1))
assertEquals("2026-12-22", Schedule.legacyDay("2026-356"))
// today = "2026-12-22", now = 10:00, no bookings
assertTrue(canBook(day = "2027-01-04", start = 8 * 60, minutes = 30))   // 13 days ahead
assertFalse(canBook(day = "2027-01-05", start = 8 * 60, minutes = 30))  // 14 days ahead
assertFalse(canBook(day = "2026-12-21", start = 17 * 60, minutes = 30)) // yesterday
assertFalse(canBook(day = "2026-12-22", start = 9 * 60, minutes = 30))  // finished today
assertTrue(canBook(day = "2026-12-23", start = 9 * 60, minutes = 30))   // same time tomorrow
```

Also: a booking on one day does not block another day. For `select`: a free cell gives 30 minutes; the cell directly below gives 60; a selected cell gives null; a third cell starts a new 30-minute selection; the cell below on another day starts a new one; a booked or finished cell leaves the selection unchanged.

- [ ] **Step 2:** Run `./gradlew :app:testDebugUnitTest --tests "com.example.oryn.data.ScheduleTest"`. Expected: fails to compile.
- [ ] **Step 3:** Implement. `Store.bookings` reads a saved booking without a day by using the old `"day"` preference through `legacyDay`. Reads return today and later; writes save the same, so past days go away.
- [ ] **Step 4:** Run `./gradlew :app:testDebugUnitTest :app:assembleDebug`. Expected: BUILD SUCCESSFUL.

### Task 4: Week and day timetable

**Files:** Modify `ui/booking/BookingFragment.kt`, `ui/booking/BookingViewModel.kt`, `ui/PinDialog.kt`, `res/layout/fragment_booking.xml`, `res/layout-w840dp/fragment_booking.xml`, `res/layout/dialog_pin.xml`, `res/values/strings.xml`; create a shared `res/layout/view_timetable.xml` and a cell layout; delete `item_slot.xml` and its resources if unused.

**Interfaces:**
- Consumes: Task 3, and `SessionViewModel.employee` from the login plan.
- Produces: `BookingViewModel.book(employee: String): String?` (books the selection, returns the error to show) and `cancel(booking: Booking)`; `fun AlertDialog.showWhile(owner: LifecycleOwner)` in `PinDialog.kt`, taken from the close-with-owner code there.

- [ ] **Step 1:** Lay out the timetable: Week / Day toggle and arrows, a header with the days ("Tue 22", today marked), the scrolling grid with a time column, and the selection bar ("Wed 23 Dec, 09:00 to 10:00", Book). Below 840dp the status is above it; from 840dp the status is a narrower pane beside it, about one quarter of the width.
- [ ] **Step 2:** Draw both views with one grid adapter. Week has 7 day columns, or 3 below 600dp. Day has 1 column and a scrollable row of the 14 dates. No page goes past day 13. Keep the view, page and selection in the view model so that rotation keeps them.
- [ ] **Step 3:** Cells show free, past, selected, your booking and another person's booking, each with a TalkBack description of day, time and state. A 60-minute booking reads as one booking.
- [ ] **Step 4:** Connect tapping to `Schedule.select`, Book to `book`, and "Book now" to today's current half hour. Drop an invalid selection on each refresh. An error shows in a snackbar.
- [ ] **Step 5:** Tapping your own booking asks for confirmation, with the existing cancel title and action plus the day, through `showWhile(viewLifecycleOwner)`. Another person's shows "Only %1$s can cancel this booking".
- [ ] **Step 6:** Delete the length buttons and booking parameters from the PIN dialog, which now serves only the admin PIN, and any code left unused.
- [ ] **Step 7:** Run `./gradlew :app:testDebugUnitTest :app:lintDebug :app:assembleDebug`. Expected: BUILD SUCCESSFUL, no new lint errors.

### Task 5: Check on the tablet emulator and update the docs

**Files:** Modify `CLAUDE.md`, `docs/superpowers/specs/2026-12-22-room-booking-design.md` and `docs/design-system.md` where they describe PIN booking, the slot list, the start screen or keeping only today's bookings.

- [ ] **Step 1:** Install with `./gradlew :app:installDebug`, which keeps app data. In both orientations check login, logout, both views, booking today and next week, cancelling, and another person's booking.
- [ ] **Step 2:** Check the Review Focus lines of this plan and the login plan.
- [ ] **Step 3:** Update the three documents.
