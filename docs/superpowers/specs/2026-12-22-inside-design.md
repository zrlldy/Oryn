# The screens after login (2026-12-22)

The owner liked the new login screen and asked for the same on the inside: more unique, easier to use, room to breathe, the spacing, borders and order of Duolingo and Airbnb, and the corner rule (outer radius = inner radius + padding). This replaces the layout, the calendar colors and the look of the form in `2026-12-22-dashboard-design.md`. The rules in that file for booking and for who sees what still hold.

## One idea: the room and you

Every screen has the same two sides, in the same places as login. A step to another screen changes what is in the panels, and the panels stay where they are.

- **The room**, on the left or on top: its state in color with the door character, and under it the schedule. In the form the same panel shows the time that you are choosing.
- **You**, on the right or below: who you are, what comes next, and one main button.

## Dashboard

- The schedule shows a day, a week or a month. Search takes its place while it is open. System Back returns to the day.
- The day is the same list as on login, now with titles, names and people's own characters. A strip above it has the 14 days that can be booked, with a bar for how full each one is.
- Your side has "Up next" (or "Now"), then "Invitations" with their two answers, then "Later".
- The main button names what it does, such as "Book 11:30 AM". It takes the first free time of the day that is shown.
- After booking, the room panel turns green and says "Booked!" for 5 seconds. The schedule shows that day, and the new meeting grows into its place.
- Other messages stay for 5 seconds at the bottom, and an answer can be undone. They close with the dashboard, because login must not show a title or a name.

## Color after login

| Color | Means | Also said by |
|---|---|---|
| Purple | You are in this meeting | "You" or "Coming" |
| Yellow | It waits for your answer | "Invited", a bell |
| Pink | Someone else's meeting | The name of who booked it |
| Green | Free | "Free", an outline |

On login the colors only take turns.

## Week and month

- The week shows as many days as fit, 3 to 7, from today. Free half hours are pale green and a tap books one. The times in it are the hours that the room is open.
- The month keeps the full grid of the owner's picture. Weeks that cannot be booked are one line high, so the two or three weeks that matter get the height. With a large font they are left out.
- A day of the month shows the meetings that are still to come. Where a title does not fit, a line in its color takes its place.

## Booking form

- On the left: the length, the day, and a button for each half hour. Only times that are free can be tapped, so there is no error to run into. The end follows from the start and the length.
- On the right: the subject, people as characters to tap, and topics, notes and files, which stay folded until someone asks for them. Only the time is required.
- "Booking as" says whose meeting it is, because the tablet is shared.
- The form says that Oryn sends no messages: guests see an invitation when they log in here.
- When the chosen time is lost while the form is open, the panel turns yellow, names the lost time and offers the nearest free one. A full day gives way to the next.

## Details of a meeting

A dialog with the day, the time and everyone's answer. People in the meeting also see notes, topics and files. The owner can edit or cancel, and the question about cancelling takes the place of the details. A guest who answered can still give the other answer.

## Sizes

| Window | Dashboard | Form |
|---|---|---|
| From 840dp wide and 480dp high | Side by side | Side by side |
| Portrait from 600 by 900dp | Room on top, you below | One column |
| Smaller | One page that scrolls | One column |

In the week and the month the room panel is one line high. On tablets below 640dp it is that in the day too, and gone in the week and the month.

## What went away, and why

- Tiles with hours, employees and trends: nobody at the door acts on them.
- The mail and bell buttons: their lists are now always in sight.
- The switch that cancelled a meeting: it looked like a setting. The details have a button.
- Filters: your meetings and invitations have their own lists, and search finds the rest.
- The account menu: Settings and Log out are two buttons.
- The small month beside the day: the strip of 14 days does its work, and the month is one tap away.

The state before this is in `backup/oryn-before-inside.zip`.

## Not checked

A physical tablet, and Android versions below 16.
