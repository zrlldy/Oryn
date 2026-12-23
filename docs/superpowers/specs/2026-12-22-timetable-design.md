# Timetable and advance booking (2026-12-22)

After login, employees book on an interactive timetable instead of a list of times, for today or a later day. This replaces the slot list and the 30 or 60 minute pop-up in `2026-12-22-login-design.md` and `2026-12-22-room-booking-design.md`.

## Approaches

- **Week grid and one day, with a switch (chosen by the owner):** compare days in the week view, or use larger cells in the day view.
- **Week grid only:** smaller to build, but cells are small on narrow screens.
- **One day only:** the largest cells, but days cannot be compared.

## Behavior

- A Week / Day switch sits above the timetable. It opens on Week.
- Week shows seven days starting today, with arrows to the next seven. Windows narrower than 600dp show three days at a time.
- Day shows a row of dates to choose from and one wide column.
- Rows are 30 minutes, from 8:00 AM to 6:00 PM. Every day of the week can be booked.
- Book: tap a free cell to select 30 minutes, and tap the cell directly below to make it 60. Tap a selected cell to clear the selection. A bar shows the day and time with a Book button.
- Employees can book today and up to 13 days ahead. The limit is 60 minutes, with no overlaps and no finished times. The half hour in progress can still be booked.
- "Book now" shows today and selects the current half hour.
- Cancel: tap your own booking on any day and confirm. Another person's booking only shows who can cancel it. Your own bookings look different from other people's, and the difference is not color alone.
- The room status always describes the room now, whichever day is shown.

## Constraints

- Each booking stores its date. Bookings saved by the current version are converted, not lost. Past days are deleted at the next write.
- Dates work on Android 7 (API 24) without a new dependency, so `java.time` is not available.
- Cells are at least 48dp high and readable by TalkBack: day, time and state.

## Not included

Repeating bookings, dragging, and choosing which days the room is open.
