# Make the room panel a door sign

Redesign Oryn as a flat "door sign": one full-bleed status pane holding a very large word and an "until" time, beside a plain, continuous timetable. The clearest concepts on Dribbble and Pinterest share that structure, and shipped panels put the same facts first. The generic-looking ones add gradients, photos, glow and floating cards that tell the user nothing. Removing purple is not enough, because the app's current gray-and-system-font look is itself a recognized default. **The main correction to the references is lightness: use a light green pane for "Free" and a dark red pane for "In use"**, since the usual green and red pairs are nearly the same darkness and merge for color-blind people. Inside the timetable, use no status color, and mark ownership by weight and words. Set everything in IBM Plex Sans. One limit comes from the product, not the styling: Oryn returns to a login screen after 60 seconds, so passers-by will see the status only while someone is logged in. The colors and sizes below are proposals and have not been tested on the tablet.

## One huge word beats every decorative concept

The survey viewed about 20 Dribbble shots and a dozen Pinterest pins. The most common layout puts status on the left and the day's schedule on the right, as in [Envoy Rooms](https://dribbble.com/shots/7181167-Envoy-Rooms) and [Rurik Mahlberg's pin](https://www.pinterest.com/pin/453034043764257736/). **Four designs stand out without needing a photo or gradient, and each makes one bold move.** Mahlberg fills a flat green field with "Free for 56 minutes". Envoy writes the status as a sentence. Ergosign [inverts the whole screen](https://dribbble.com/shots/17570599-Battle-09-Meeting-room-display) from white "FREI" to black "BESETZT". Oboo Cheng uses [a thick colored frame and a huge clock](https://dribbble.com/shots/6802701-Meeting-Room-Booking-Ui).

Shipped products agree on content. Microsoft Teams panels lead with [availability and meeting details, the time and the room name](https://learn.microsoft.com/en-us/microsoftteams/devices/use-teams-panels), then the coming schedule. When free, they show ["Available", the free time range and one Reserve button](https://learn.microsoft.com/en-us/microsoftteams/media/panels-right-tile-available-status.png). The resulting order for Oryn is state word, "until" time, room name, one action, timetable.

Two other directions were considered. A black "instrument" screen with a glowing frame is striking, but dark backgrounds with green and red are the most repeated look in the survey. A "printed timetable" with a thin status strip suits planning, but it has the weakest status signal and sits close to a newspaper style now also seen as AI-made. The door sign gives the clearest change of state and is the smallest step from the current app.

## Banning purple only moves the cliché

Critics describe two waves of AI-looking design. The first is [purple and indigo gradients](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design), Inter, glass, glow, pulsing dots, and [the same radius and padding on everything](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c). The second appears when the first is banned: [cream with serif type and terracotta, near-black with one acid accent, or hairline broadsheet layouts with square corners](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md). Nielsen Norman Group adds that unstyled AI screens look ["flat and interchangeable"](https://nngroup.com/articles/ai-prototyping/), which describes Oryn's present theme.

The survey shows the same split within this product category. [Makan](https://dribbble.com/shots/27884899--Makan-a-meeting-room-booking-app) is the closest match to Oryn's features, with a wall tablet, login and hour list, yet its purple buttons over a mountain photo make it look generic. [Delibroom](https://dribbble.com/shots/7020612-Delibroom-Room-Display-Meeting-room-reservation) does the same with violet gradients and thin type. Purple itself is not the fault: Teams uses [red or purple to mean reserved](https://learn.microsoft.com/en-us/microsoftteams/devices/teams-panels). **The fault is decoration without a job.**

For Oryn that rules out five specific things: a status card with a colored left edge, a pulsing "free" dot, a pill repeating the status, a separate rounded card for each time slot, and an all-caps label above each section. The door sign must also avoid drifting into the broadsheet style, so it keeps solid color fields, solid booking blocks and slightly rounded controls. This evidence is mostly opinion about websites. No source measured how often these traits occur, and none covered Android or wall panels.

## Light green and dark red survive color blindness

About [1 in 12 men](https://www.nei.nih.gov/learn-about-eye-health/eye-conditions-and-diseases/color-blindness) have a color vision deficiency, most often red-green. Accessibility rules say [color must not be the only signal, and count a lightness difference of 3:1 as an additional one](https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html). Contrast calculations for this report show that attractive references miss that mark. Envoy's sampled green and red differ by 1.99:1, and Oboo Cheng's by 1.58:1. The survey's own first proposal, deep green #00703C against red #C8201A, differs by only **1.09:1**, so in grayscale the two panes would look identical.

Robin solved this in its product by [leaving the free state without a colored background](https://robinpowered.com/blog/portrait-mode-update-rooms-display-app) and turning the screen red when in use. Oryn's current inverted card already follows the same principle. The palette below keeps the familiar green and red but separates them by **4.56:1**.

| Role | Color | Text on it | Contrast |
|---|---|---|---|
| Free pane | #9FD8AE | Ink #111111 | 11.61:1 |
| In use pane | #A81B16 | White | 7.41:1 |
| Closed pane | #D9DBD8 | Ink #111111 | 13.55:1 |
| Timetable background | #FFFFFF | Ink #111111 | 18.88:1 |
| Secondary text on white | #5A5F5B | n/a | 6.52:1 |
| Someone else's booking | #E4E6E3 | Ink #111111 | 15.04:1 |
| Your booking, main button | #111111 | White | 18.88:1 |

Three rules keep these colors meaningful. Green and red appear only in the status pane, always with the word "Free", "In use" or "Closed". Both themes use the same three pane colors, so the sign never changes meaning at night. The existing error red (#BA1A1A) is close to the in-use red, so error messages belong beside the field or in a dialog and never in the status pane.

## Oversized status, arm's-length timetable

Material 3's largest default text is [57sp](https://raw.githubusercontent.com/material-components/material-components-android/master/docs/theming/Typography.md), which is also the current cap on Oryn's status word. On an assumed 10.1-inch tablet at 1280×800dp, those capitals are 6.9 mm tall and read comfortably to about 1.5 m. That estimate uses a 16-arcminute minimum taken from a [control-room style guide](https://arxiv.org/pdf/2312.12579) seen only as a search excerpt. **At 96sp the range grows to about 2.5 m.** Shipped panels hand longer distances to hardware: Logitech relies on [LED lights "that show availability at a distance"](https://www.logitech.com/en-us/products/video-conferencing/room-solutions/tap-scheduler.html). Oryn has no such light, so beyond that range the pane's lightness must carry the message.

| Element | Landscape, 1280×800dp | Portrait, 800×1280dp |
|---|---|---|
| Status pane | Left third, edge to edge, square corners, no shadow | Top third, full width |
| State word | 96sp bold | 96sp bold |
| "Until 14:30" | 45sp medium | 45sp medium |
| Room name | 28sp medium | 28sp medium |
| Timetable | Remaining two thirds; about 108dp per day in week view | Full width; about 100dp per day |
| Timetable text | 16sp for times, at least 14sp for names | Same |

A one-third pane is narrower than the 58–65% seen in the concepts, because those show one day and Oryn shows seven. Change "Available" to **"Free"**: at this size the longer word would overflow the pane, and the short one is quicker to read. Keep one filled "Book now" button in the pane, and hide it when booking is impossible.

**IBM Plex Sans is the safest typeface.** Its digits have equal widths by default, so times align. Its I, l and 1 are distinct, and it covered every accented character tested ([repository](https://github.com/IBM/plex)). It is also becoming a [common substitute for Inter](https://aiskill.market/blog/banning-inter-the-font-tell), so the scale and the color field must supply the character. Bundle the static Regular, Medium and Bold files, because Oryn supports Android 7 and [built-in XML fonts arrived in Android 8](https://developer.android.com/develop/ui/views/text-and-emoji/fonts-in-xml) with a support library covering older versions. Include the font's license text, as the [OFL requires](https://openfontlicense.org/ofl-faq/).

Corners should follow role: 0dp for the status pane, 4dp for booking blocks, and 8dp for buttons, fields and dialogs. Material Components 1.10, the version Oryn uses, exposes these as [theme shape attributes](https://github.com/material-components/material-components-android/blob/1.10.0/docs/theming/Shape.md). Check buttons and chips on screen, since this research did not confirm that every component follows those attributes. Only dialogs should cast a shadow, and only state changes and presses should move.

## Weight, not hue, marks your bookings

**No reference clearly separated the user's own bookings from other people's**, so this part is original design. Each state below differs in at least two ways and still works in grayscale.

| State | Appearance | Second cue |
|---|---|---|
| Free | Empty white space | No text |
| Past | Faint gray, muted text | Cannot be tapped |
| Someone else's | Pale gray block, ink text | Person's name |
| Yours | Solid ink block, white text | The word "You" |
| Selected | 3dp ink outline | Time range in the booking bar |
| Now | 2dp ink line, today only | Current time in the left column |

Replace the outlined box around each free slot with one continuous grid: a solid line on the hour and a lighter one on the half hour. [FullCalendar](https://cdn.jsdelivr.net/npm/@fullcalendar/timegrid@6.1.15/index.global.js) uses a similar convention, with dotted lines for the minor slots. Draw a 60-minute booking as one block instead of two cells. The pale gray blocks have only 1.26:1 contrast with white, so the name must always be visible. Avoid diagonal hatching, which Teams users [read as tentative](https://techcommunity.microsoft.com/discussions/microsoftteams/teams-calendar-meeting-solid-vs-shaded/2526675) (a forum excerpt). Keep the now line out of booking text, a problem [Outlook users reported](https://techcommunity.microsoft.com/t5/microsoft-365/need-to-turn-off-time-line-on-365-outlook-calendar/m-p/2614047) (also an excerpt).

Rows must stay at least [48dp tall](https://developer.android.com/guide/topics/ui/accessibility/apps) for touch. Oryn's 08:00–18:00 day therefore needs 960dp and must scroll in landscape, so open it at the current time. For the Week/Day switch, a single segmented control like the one in [Max Orenzuk's concept](https://dribbble.com/shots/4374797-Conference-Room-Booking) is calmer than separate chips.

The login screen should look like the same sign at rest: a large room name, a narrow form and one ink button on a plain neutral background. It should use neither status color, because it does not report status.

## Conclusion

The way to avoid an AI-made look is to give every visible element a job, not to find a rarer palette. That makes the redesign mostly subtraction plus two deliberate investments: a status pane that works in grayscale, and a timetable that shows ownership without color. Most of it lives in the theme, the color and dimension files and the status layout. The continuous grid, merged blocks and now line also need changes to how the timetable is drawn.

Two questions remain. The first is for the owner: the login-first design deliberately hides room status from passers-by, and no visual change can restore it. Showing only "Free" or "In use" on the login screen would, but it would reverse a recorded decision. The second needs the real device: view both orientations from 1, 2.5 and 5 m, once in grayscale, before fixing the sizes and the green. No vendor or designer in this research published viewing-distance tests, so that short check would provide better evidence than any reference here.
