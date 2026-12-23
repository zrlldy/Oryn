# Login before booking (2026-12-22)

> Changed later the same day: `2026-12-22-timetable-design.md` replaces the 30 or 60 minute pop-up. The owner also decided to show the room state on the login screen, without names.

The tablet opens on a login screen. An employee enters a username and then a PIN before seeing the timetable or booking the room, so each booking belongs to a named person.

This replaces the PIN-only booking and cancelling described in `2026-12-22-room-booking-design.md`.

## Approaches

- **Login before everything (chosen by the owner):** one login covers the timetable, booking and cancelling. Trade-off: the app needs a logout. People walking past still see the room state, because the login screen shows it.
- **Login when booking:** the room status stays public and no logout is needed. Not chosen.

## Behavior

- The login screen shows the room name, today's day and date, the state (Available, In use or Closed) and until when, plus a list of today's hours. The list has a card for each meeting (Booked, In progress or Ended) and for each stretch that can still be booked (Free). Meetings that ended fold into one row until closing time. It updates every minute. A meeting shows a cartoon character for the person who booked and for each guest who did not reject: three, or two and how many more. It never shows names, initials or what the meeting is about.
- Tapping a free time asks for the login, and then opens the booking form with that time filled in. The card says Chosen until then. The choice is dropped when the time is no longer free, or after 60 seconds without a touch.
- It also shows Username, 4-digit PIN, a Log in button and a Settings button under it. There is no top bar. Settings can be opened from here, because the first employee must be added before anyone can log in.
- Two employees may have the same PIN, because the username tells them apart.
- The username is the employee name from Settings. Capital letters and spaces at either end are ignored.
- A wrong username and a wrong PIN show the same message: "Wrong username or PIN". Five wrong logins in a row lock login for 30 seconds. The admin PIN is still counted separately.
- With no employees, the login screen says to add employees in Settings first.
- After login, the main screen shows the status and slots as it does now, plus a Log out button.
- Book: tap a free slot (or Book now), pick 30 or 60 minutes, tap Book. The PIN is not asked again.
- Cancel: tap your own booking and confirm. Other people's bookings cannot be cancelled.
- After 60 seconds without a touch, the app logs out and returns to the login screen, also from Settings.
- Restarting the app logs out. Rotating the tablet does not.
- Removing the logged-in employee in Settings logs them out.
- Settings keeps its admin PIN.

## Constraints

- No server. Employees and bookings stay on the tablet, and existing data keeps working.
- The login state is kept in memory only and is never saved.
- The login screen follows `docs/design-system.md` and keeps the display on.

## Not included

Self sign-up, PIN reset, and separate usernames.

## Left to the builder

Screen layout, and how the login state is shared between screens. Login matching and the logout rules need unit tests where they are plain Kotlin.
