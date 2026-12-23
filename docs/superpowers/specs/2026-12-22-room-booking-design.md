# Room booking MVP (2026-12-22)

> Changed later the same day: `2026-12-22-login-design.md` replaces booking by PIN only, and `2026-12-22-timetable-design.md` replaces the slot list and adds booking on other days.

A tablet mounted beside a conference room shows whether the room is free. Employees book it there with their own PIN. The aim is to stop people walking in on meetings or guessing whether a room is free.

## Approaches

- **Each tablet shows only its own room (chosen):** bookings stay on the tablet, so no server is needed.
- **Every tablet shows all rooms:** needs a shared server, or two tablets can book the same slot.

## Behavior

- Main screen: "Available", "In use" or "Closed", beside today's 30-minute slots from 8:00 AM to 6:00 PM.
- Book: tap a free slot (or Book now), pick 30 or 60 minutes, enter a 4-digit PIN. The PIN identifies the employee.
- Cancel: tap a booking and enter the PIN of the employee who made it.
- No overlapping bookings and no finished slots. The slot in progress can still be booked.
- Five wrong PINs in a row lock PIN entry for 30 seconds. Booking and admin PINs are counted separately.
- Settings: room name and employees, behind an admin PIN that is chosen the first time Settings opens.
- Removing an employee also removes their bookings, because nobody else could cancel them.
- From 840dp wide, status and slots sit side by side. Below that they stack.

## Not in the MVP

Other days, calendar sync, booking from phones, locking the tablet to this app, changing the admin PIN (clear the app's data to reset it).
