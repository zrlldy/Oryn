# Material 3 as the standard (2026-12-22)

The owner asked for no design from scratch: use Material 3 components, and when one does not fit, change that component instead of drawing a new one. This replaces the "door sign" look.

## Approaches

- **Full Material default (chosen by the owner):** stock Material 3 Expressive theme, palette, Roboto, shapes and sizes.
- **Material 3 with the old ink palette and Barlow:** closer to the previous look, but still our own design.

## Rules

1. Use the stock component and its stock style or size variant.
2. If none fits, extend the Material class and take colors, shapes and type from theme attributes.
3. Never draw a component from scratch. Every custom part is listed in `docs/design-system.md`.

## What changes

- Library `com.google.android.material` 1.14.0, theme `Theme.Material3Expressive.DayNight.NoActionBar`.
- Our palette, Barlow, type sizes, corner sizes and button style are removed.
- Only the room state keeps its own colors: free is green, in use is red. Material 3 has no role for them.
- Week / Day is a connected button group. Employees are list items. The Book bar is a docked toolbar. The room status is a filled card.
- Two custom parts, because Material 3 has neither: the timetable cell extends `MaterialButton`, and the day chart is built from `MaterialCardView` and `MaterialDivider`.

## Constraints

- Booking, login and PIN rules do not change. Neither do the strings.
- TalkBack reads the same sentences as before. Cells stay at least 48dp high.
- Every state still differs in words or lines, not only in color.
- The login screen never shows who booked the room.
- Minimum Android version stays API 24.
