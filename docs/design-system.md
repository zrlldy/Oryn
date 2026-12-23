# Design system

Changed on 2026-12-22: the owner chose reference pictures, and they replace the stock Material 3 look (`superpowers/specs/2026-12-22-material3-design.md`). What the screens after login do is in `superpowers/specs/2026-12-22-inside-design.md`, and login is in `2026-12-22-login-design.md` beside it.

Components are still Material 3 (`Theme.Material3Expressive.Light.NoActionBar`) in our own palette. Light only, like the references.

## Rules

- Use the Material component, or a style from `res/values/themes.xml`. Draw a custom part only when neither fits, and list it below.
- Colors come from `res/values/colors.xml` or a theme attribute. Do not write a color code in a layout.
- Text is Roboto, the system font. Times read as "9:30 AM" (`formatTime`), and a range as "9:00 to 9:30 AM" (`timeRange`).
- Times in a column need `android:fontFeatureSettings="tnum"`, so the digits line up.
- Each state differs in words, an icon or lines, not only in color.
- Screens are white panels on lavender, with `panel_gap` around and between them. The room is on the left or on top, and the person is on the right or below. Keep them there on a new screen, so that only the content changes.
- A screen calls `padForBars` (`ui/Insets.kt`) for its own padding. All but the settings hide the status bar and have their own clock.
- A list inside a panel scrolls in `FadingScrollView`, which fades where there is more.

## Corners and spacing

Where one rounded shape holds another: **outer radius = inner radius + the padding between them**. The values are in `res/values/dimens.xml`. Use them, not numbers.

| Shape | Radius | Holds | Sum |
|---|---|---|---|
| Panel, dialog, `radius_panel` | 40dp (36dp on a phone) | Cards, or controls | 24 + 16 (24 + 12), or 16 + 24 (16 + 20) |
| Card, `radius_card` | 24dp | Icon tiles | 12 + 12 |
| Field, button, meeting on your side, day of the month, `radius_control` | 16dp | A date, or segments and meetings | 8 + 8, or 12 + 4 |
| Icon tile, segment, half hour in the week, `radius_tile` | 12dp | | |
| Date, `radius_tag` | 8dp | | |

- In a panel, shapes start at `form_padding`. The title on top starts 8dp further in, in line with the words in the shapes under it. A grid whose cells have 4dp of their own starts at `grid_padding`.
- Space comes in steps of 4dp: 8dp between a heading and its list, 12dp between cards, 16dp between fields, 20dp between panels, 24 to 32dp between groups. When a screen gets crowded, show less instead of using less space.
- Fields and outlines are 2dp thick. What can be tapped is at least 48dp high.
- One main action per screen, with `Widget.Oryn.MainButton`: it has a thick edge and sinks when pressed. It says what it does, such as "Book 11:30 AM".

## Palette

| Color | Use |
|---|---|
| `purple` #4E477E | Primary: buttons, what is chosen, room in use, your meetings in the week and the month |
| `purple_deep` | The edge of the main button |
| `purple_mid` #7369B5 | Marks on the rail, "+2" |
| `lavender` #F3F1FF | The ground, times that are taken, a chosen guest |
| `green` #49C481, `green_pale` | Free |
| `green_dark` | Check marks |
| `orange` #FEAD44 | The door, and invitations in the legend |
| `meeting_purple`, `meeting_yellow`, `meeting_pink` | Meetings. After login: you are in it, it waits for your answer, someone else's. On login they take turns and mean nothing. `_strip` and `_passed` are for the strip under them. |
| `ink`, `ink_soft`, `hint`, `line` | Text and outlines. `hint` is only for what cannot be tapped, because it is below the 4.5:1 contrast that small text needs. |

## Styles

| Style | For |
|---|---|
| `Widget.Oryn.Panel` | White panel that holds cards or controls |
| `Widget.Oryn.PanelTitle`, `Heading` | The title of a panel, and of a group in it |
| `Widget.Oryn.MainButton`, `SecondButton` | The main action of a screen or dialog, and the other one beside it |
| `Widget.Oryn.CardButton` | An action in a meeting's card |
| `Widget.Oryn.Choice` | One of several answers: a day, a time |
| `Widget.Oryn.Segments`, `Segment` | Day, Week and Month, and the length |
| `Widget.Oryn.Add`, `IconButton` | A link that adds a line, and a button with only an icon |
| `Widget.Oryn.Legend` | What a color means |

## Custom parts

| File | Why |
|---|---|
| `ui/DayTimeline.kt` | A day's hours as a list on a rail: a filled card for each meeting and an outlined one for each stretch that can still be booked. Meetings that ended fold into one row until closing time. On login it shows times and a cartoon character for each person, and never names or initials. |
| `ui/booking/DayButton.kt` | `ChoiceButton` is Material's button that TalkBack calls a radio button. `DayButton` adds a bar for how full the day is. Material's date picker cannot show bookings. |
| `ui/booking/TimetableCell.kt` | Cells of one booking must join into one block. |
| `ui/FadingScrollView.kt` | Android's own fade leaves a dark line along a panel's corners. |
| `drawable/door_free.xml`, `door_busy.xml`, `door_closed.xml` | The door of the room, our own character: it waves, asks for quiet, or sleeps. Always beside the state in words. |
| `drawable/person_1.xml` to `person_8.xml` | People. After login everyone keeps their own character (`Employee.face`). On login the characters are dealt anew each day (`strangerOf`), so they do not tell who someone is. |
| `drawable/logo.xml` | Our own drawing. The photos in the references are not ours to use. |

## Layout

Tablets are the primary target. Phones must keep working. Reference screen: 2560×1600px at 320dpi, which is 1280×800dp in landscape and 800×1280dp in portrait. The layouts for each window are listed in `CLAUDE.md`.

- Side by side, the room takes 60% of the width.
- In the day list all meetings share one left and right edge.
- Where a panel is narrower than 560dp, the segments go under its title and share the width.
- Lay out in `dp`, size text in `sp`. Decide what fits from the width for the font size (`leftPanelWidth`), not from the screen. Check at font size 2.0 too.
- While someone types, the logo and the account buttons give their height to the rest (`hideWhileTyping`).

## TalkBack

- When a tap removes the view that was tapped, call `moveTalkBackHere` on what comes next.
- Do not rebuild a list on the every-minute refresh when nothing in it changed. TalkBack would lose its place.
- A message or a state that changes by itself is a live region, such as "Booked!".

Known limits: on a phone the logo and clock are left out. At font size 2.0 the day list leaves out icons and the people of a meeting on a phone.

Not checked yet: a physical tablet.
