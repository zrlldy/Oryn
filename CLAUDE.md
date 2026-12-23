# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Oryn is a single-module Android app (`:app`, package `com.example.oryn`), Kotlin with XML views and ViewBinding (no Compose). It runs on a tablet beside a conference room: employees log in with a username and PIN, see whether the room is free, and book it for 30 or 60 minutes, up to 13 days ahead, with guests, an agenda and files. Behavior and scope: `docs/superpowers/specs/2026-12-22-room-booking-design.md`, changed by `2026-12-22-login-design.md` and `2026-12-22-timetable-design.md` beside it. The rules for guests, files and who sees what are in `2026-12-22-dashboard-design.md`, and the screens after login in `2026-12-22-inside-design.md`. Where an older spec differs from it, the newer one is current.

## Commands

The shell has no Java runtime, so point Gradle at Android Studio's bundled JDK first:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
```

| Task | Command |
|---|---|
| Debug APK | `./gradlew :app:assembleDebug` |
| Install on device/emulator | `./gradlew :app:installDebug` |
| Lint (report in `app/build/reports/`) | `./gradlew :app:lintDebug` |
| Unit tests | `./gradlew :app:testDebugUnitTest` |
| One unit test | `./gradlew :app:testDebugUnitTest --tests "com.example.oryn.ExampleUnitTest.addition_isCorrect"` |
| Instrumented tests (needs device) | `./gradlew :app:connectedDebugAndroidTest` |
| One instrumented test class | `./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.example.oryn.ExampleInstrumentedTest` |
| Emulator screen in a browser, click to tap | `python3 tools/mirror.py` |

Dependency and plugin versions live in `gradle/libs.versions.toml`. Repositories are declared only in `settings.gradle.kts` (`FAIL_ON_PROJECT_REPOS`).

## Architecture

One activity (`MainActivity`) hosts a `NavHostFragment` driven by `res/navigation/mobile_navigation.xml`. Each destination is a package under `ui/` with a Fragment and a ViewModel that exposes `LiveData`: `login` (start), `booking` and `settings`. `booking` holds two destinations: `BookingFragment` (the dashboard) and `MeetingFragment` (the form to schedule or edit a meeting). `MainActivity` shows the toolbar only on `settings`, asks for the admin PIN before opening `settings`, and logs out after 60 seconds without a touch. `ui/SessionViewModel.kt` holds who is logged in, in memory only.

- `data/Schedule.kt`, `data/PinLock.kt`, `data/Login.kt`: booking, lockout and login rules, plain Kotlin, tested in `ScheduleTest` and `LoginTest`. Days are `yyyy-MM-dd` strings, because `java.time` needs API 26.
- `data/Store.kt`: all saved data, in app-private preferences on this tablet. There is no server. Bookings for today and later are kept; past days are dropped.
- `ui/RoomStatus.kt`: the room panel (`view_state.xml`) of all three screens, and the every-minute refresh that login and booking share. `ui/DayTimeline.kt` is the list of a day's hours on login and on the dashboard. Login must not show who booked the room: without `me` the list shows only times and an anonymous character for each person.
- `ui/booking/BookingViewModel.kt`: `RoomState`, the snapshot of the room that both login and booking observe, and what the schedule shows (`ScheduleMode`). `CalendarPanel.kt` is its week and month.
- `ui/booking/BookingLook.kt`: colors, titles, characters and spoken texts of a meeting, shared by the list, the calendar and the dialog.
- `ui/booking/MeetingDialog.kt`: a meeting's details. Only its owner and guests see the description, agenda and files.
- `ui/PinDialog.kt`: the admin PIN prompt, plus the dialog, Done-key and TalkBack helpers other screens use.

Each screen has more than one layout. `layouts.xml` aliases in the `values-*` folders pick one, under different conditions. When you change one, check the others.

| Screen | Layout | Used at | All include |
|---|---|---|---|
| Login | `fragment_login.xml` | everything else | `view_status.xml`, `view_login_form.xml` |
| | `fragment_login_wide.xml` | `land` or `w840dp` | |
| Dashboard | `fragment_booking.xml` | everything else, one page that scrolls | `view_state.xml`, `view_schedule.xml`, `view_you.xml` |
| | `fragment_booking_wide.xml` | `w840dp-h480dp` | |
| | `fragment_booking_tall.xml` | `w600dp-h900dp-port` | `view_you_tall.xml` in the place of `view_you.xml` |
| Form | `fragment_meeting.xml` | everything else | `view_state.xml`, `view_meeting_time.xml`, `view_meeting_what.xml`, `view_meeting_footer.xml` |
| | `fragment_meeting_wide.xml` | `w840dp-h480dp` | also `view_brand.xml` |

## Design system

Material 3 Expressive components in our own light-only purple and lavender palette. `res/values/themes.xml` maps `res/values/colors.xml` onto the Material color roles and holds the `Widget.Oryn.*` styles. Do not design a component from scratch. Use the Material 3 one, or extend its class when none fits, and list it in `docs/design-system.md`. Use theme attributes in layouts when a role exists; `colorFree` and `colorBusy` are our own roles for the room state.

`docs/design-system.md` has the palette, the corner and spacing rule, styles, custom parts and window sizes. Corners follow outer radius = inner radius + padding, with the `radius_*` dimens. Screens draw behind the system bars and pad themselves with `padForBars` (`ui/Insets.kt`).

## Known traps

- Touches in a dialog and typing on the on-screen keyboard do not reach `onUserInteraction`, so the 60-second logout fires while someone is busy. Call `activity?.onUserInteraction()` from new dialogs and text fields, and open dialogs with `showWhile(viewLifecycleOwner)` so that logging out closes them.
- `Store` drops anything it does not write back. A new `Booking` field needs both the read and the write in `Store.bookings`, with a default for bookings saved before it.
- `backup/` is ignored by git and holds snapshots from before the project was committed. `backup/oryn-before-redesign.zip` is the state before the dashboard, `backup/oryn-before-login-cards.zip` the state before the login day cards, `backup/oryn-before-panels.zip` the state before the panels and the corner rule, `backup/oryn-before-bigger-controls.zip` the state before the dashboard controls grew to 48dp, and `backup/oryn-before-inside.zip` the state before the screens after login got the panels and characters of login.
- A Snackbar belongs to the activity and outlives its fragment. Dismiss it in `onDestroyView`, or login shows a meeting's title after someone logs out.
- Material's buttons and cards overwrite what an `AccessibilityDelegate` sets. Override `onInitializeAccessibilityNodeInfo` in a subclass, as `ChoiceButton` does.
- After deleting resource files, a build can fail on the deleted files. Run `./gradlew :app:clean` first.
