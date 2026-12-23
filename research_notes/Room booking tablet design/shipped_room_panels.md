# Shipped meeting-room panels: status, schedule and legibility

Researched 2026-12-22. "(excerpt)" marks a claim read only in a search-result excerpt or summary, because the page refused or did not return its text to an automated fetch. Treat those as weaker. Everything else was read on the cited page or in the cited image.

## What do panels show at a glance, in what hierarchy and with which colors, and what do they do for color-blind users?

### Takeaway
Shipped panels put one status word or meeting title, a time range, the room name and one Reserve button first, and the schedule second. Green for free and red for busy is the common default, with purple as Microsoft's busy color. Only Robin and GoBright were found documenting a color-blind measure: Robin leaves the free state without a colored background, and GoBright adds an icon per state.

### Cited Findings

**Microsoft Teams panels** (closest match: the documented screenshots are 1280x800 landscape)
- Home screen has four parts: (1) time, day, date and room name; (2) availability and meeting details; (3) upcoming calendar, from the current hour through midnight of the following day; (4) settings icon. — [Microsoft Learn, use Teams panels](https://learn.microsoft.com/en-us/microsoftteams/devices/use-teams-panels)
- In the screenshot, time and room name sit on the left in large bold white text. One dark card on the right holds the current status on top and a compact list of coming slots below it. The settings gear is small, bottom right. — [Microsoft Learn screenshot](https://learn.microsoft.com/en-us/microsoftteams/media/panels-home-screen-explanation.png)
- Free state: the word "Available" in prominent text, the free time range ("9:00 AM - 10:00 AM") and a green filled "Reserve" button. In the screenshot, status color is a thin vertical bar at the card's left edge, not a fully colored card. — [Microsoft Learn screenshot](https://learn.microsoft.com/en-us/microsoftteams/media/panels-right-tile-available-status.png)
- Busy state: scheduled meetings show the title in prominent text, start and end times, and the organizer. Walk-up bookings show "Reserved" and the times. Private meetings show "Private meeting" instead of the title. — [Microsoft Learn, use Teams panels](https://learn.microsoft.com/en-us/microsoftteams/devices/use-teams-panels)
- Green means available. Red or purple means reserved. Admins can change the busy color and the wallpaper. "High contrast text" is listed as an accessibility feature. — [Microsoft Learn, plan for Teams panels](https://learn.microsoft.com/en-us/microsoftteams/devices/teams-panels)
- The busy LED can be red or purple; the free LED is always green and cannot be changed. (excerpt) — [Microsoft Learn, use Teams panels](https://learn.microsoft.com/en-us/microsoftteams/devices/use-teams-panels)
- Walk-up booking offers end times in 15-minute steps. The Reserve button is hidden when the next meeting starts within 15 minutes. — [Microsoft Learn, use Teams panels](https://learn.microsoft.com/en-us/microsoftteams/devices/use-teams-panels)
- When booking is turned off, the panel says so in words: "Reservations cannot be made from this device". — [Microsoft Learn, use Teams panels](https://learn.microsoft.com/en-us/microsoftteams/devices/use-teams-panels)

**Zoom Rooms Scheduling Display**
- The room's calendar is at the top and the status is at the bottom of the screen, as the word "Busy" or "Available". It shows all upcoming meetings for that day and supports landscape and portrait. — [Zoom Support KB0061511](https://support.zoom.com/hc/en/article?id=zm_kb&sysparm_article=KB0061511)
- Reserve can be tapped whatever the current status. It opens a calendar of bookable times, and the user drags blue lines to set start and end. — [Zoom Support KB0058393](https://support.zoom.com/hc/en/article?id=zm_kb&sysparm_article=KB0058393)
- LED enclosures in scheduling mode: green for available, red for busy, off for offline. — [Zoom developer docs](https://gozdm-developer.zoom.us/docs/VendorOsZRC/ZRCBroadcastForLed.html)

**Logitech Tap Scheduler**
- 10.1-inch, 1280 x 800, 400 nits, 1000:1 contrast, 85° viewing angle in each direction. — [Logitech specifications](https://hub.sync.logitech.com/tapscheduler/post/specifications---tap-scheduler-obZPS60iIOLeVtQ)
- Distance reading is given to side lights, not to screen text: "Quickly find an open room through colored LED lights that show availability at a distance." The page heading is "Green means go". — [Logitech product page](https://www.logitech.com/en-us/products/video-conferencing/room-solutions/tap-scheduler.html)
- The on-screen interface comes from the platform it runs, such as Teams or Zoom Rooms. — [Logitech product page](https://www.logitech.com/en-us/products/video-conferencing/room-solutions/tap-scheduler.html)

**Robin**
- Defaults: red = in use, yellow = booked but not confirmed, green = available. Admins can change them. (excerpt) — [Robin support, custom colors](https://support.robinpowered.com/hc/en-us/articles/360000358703-Set-up-custom-colors-for-the-room-display)
- Color-blind measure: "We've left the available state without any background color, making it easy for our colorblind friends" to tell when a space is free. The screen turns red in use and yellow when booked, so states can be seen "from across the office or down the hall". The post dates from August 2015. — [Robin blog](https://robinpowered.com/blog/portrait-mode-update-rooms-display-app)
- The full schedule is hidden until the user taps the bottom bar. Walk-up bookings start at 30 minutes, and time can be added. — [Robin blog](https://robinpowered.com/blog/portrait-mode-update-rooms-display-app)
- The display shows how long the space is free until the next meeting, and lets people book a later open slot from the schedule. (excerpt) — [Robin support, booking with the display](https://support.robinpowered.com/hc/en-us/articles/22601664933261-Booking-rooms-with-the-room-display)

**Skedda**
- Shows current time, availability status and upcoming bookings for one day and one space, plus a QR code. The display turns red when the space is booked now, and also gives the next available time. — [Skedda support](https://support.skedda.com/en/articles/6816007-tablet-displays)
- Booking details are hidden by default. If allowed, the panel shows first name, last initial and booking title. — [Skedda support](https://support.skedda.com/en/articles/6816007-tablet-displays)
- "Book now" appears only when the room is free, and the start rounds down to the slot (10:47 becomes 10:30 on a 30-minute grid). The tablet can dim outside opening hours. — [Skedda support](https://support.skedda.com/en/articles/6816007-tablet-displays)

**Evoko (Biamp)**
- Liso LED ring: green = free for more than 10 minutes; amber = a meeting starts in under 10 minutes or check-in is needed; red = busy. — [Biamp, Liso user guide](https://support.biamp.com/Evoko/Liso/Using_Liso/Evoko_Liso_User_Guide)
- Liso has two layers. The idle screen shows a clock face, availability and room name. The active screen, with details and booking controls, appears when the proximity sensor detects someone. The clock face marks booked hours with red dots and arcs, and free hours with green dots. — [Biamp, Liso user guide](https://support.biamp.com/Evoko/Liso/Using_Liso/Evoko_Liso_User_Guide)

**Crestron**
- The optional light bar is green if the room is available and red when reserved, visible through 180°, with custom color mixing. — [Crestron TSW-770 features](https://docs.crestron.com/en-us/8550/Content/Topics/Overview/Features/Features-TSW-770.htm)

**Joan**
- Joan sells e-paper panels as "glare-free" and "clear and legible without a blaring backlight" (vendor claim). — [Joan glossary](https://getjoan.com/workplace-glossary/conference-room-display/)
- The Joan 6 Pro is a 6-inch, 1024 x 758 grayscale panel, so a shipped product conveys room status without any hue. (excerpt) — [B&H listing](https://www.bhphotovideo.com/c/product/1802954-REG/visionect_joan6pro_gray_joan_6_pro_gray.html)

**Others with useful state design**
- GoBright added an icon to each state because "Most people with colour vision deficiency have trouble distinguishing between shades of red, yellow, and green": tick = available, cross = occupied, pause = soon occupied, stop sign = not bookable. It uses the same cross for "do not disturb", which weakens the set. — [GoBright](https://gobright.com/new-features-and-innovation/accessibility-improvement-desk-room-status-icons/)
- Offision pairs a word with each color and adds the duration: "Available for 5 minutes", "Available for 2+ hours", "Available for today". Two of its states share the word "Available" and differ only by color. — [Offision help](https://offision.com/help/en/devices/what-the-panel-colours-mean/)

**Color-blindness evidence and rules**
- Red-green deficiency affects about 1 in 12 men and 1 in 200 women of Northern European ancestry. — [MedlinePlus](https://medlineplus.gov/genetics/condition/color-vision-deficiency). The US National Eye Institute also says about 1 in 12 men. — [NEI](https://www.nei.nih.gov/learn-about-eye-health/eye-conditions-and-diseases/color-blindness)
- WCAG 2.2 SC 1.4.1 (Level A): color must not be the only visual means of conveying information. A lightness difference of 3:1 or more counts as an extra visual distinction, but not where the user must recognize a specific color. — [W3C, Use of Color](https://www.w3.org/WAI/WCAG22/Understanding/use-of-color.html)
- In a 96-person mobile study, items marked with icon plus color were found about 37% faster than text alone, with 85% against 76% correct. Icon plus color was best on every metric. It tested lists on phones, not wall panels. — [Nielsen Norman Group](https://www.nngroup.com/articles/visual-indicators-differentiators/)

### Inferences
- The shared hierarchy is: state word > until when > room name and clock > one action > coming slots. A status card that says only "Available" lacks the second item, which Teams, Robin and Offision all show.
- Two states that differ strongly in lightness (light card when free, dark or saturated card when in use) plus a different word survive color blindness and grayscale. This is Robin's approach, and the app's current inverted card already does it. Hue can be added on top without being load-bearing.
- Green/red is the convention visitors will know, but this app has no LED, so the card must do the distance job that LEDs do on other products.
- An amber "starting soon" state is common (Evoko, Robin, GoBright), but its meaning differs between products. If used, it needs its own words.
- Teams places its card over a decorative gradient wallpaper. That is the look the owner wants to avoid; its layout is the useful part, not its backdrop.

### Gaps
- No vendor was found publishing on-screen text sizes, hex colors or contrast ratios.
- No independent usability test comparing room panels was found.
- Microsoft does not say why it offers purple. No source supports the claim that it is for color-blind users.
- Robin's current help pages returned HTTP 403, so its present-day screen layout was not checked. Current screenshots of Zoom, Robin, Skedda, Joan, Evoko and Crestron were not viewed.

## What text sizes and contrast are recommended for reading at 2-5 m?

### Takeaway
Guidance scales letter height with distance, and Material 3's largest default style (57sp) is too small for comfortable reading beyond about 1.5 m on a 10-inch tablet. Only the state word can realistically be sized for 2-3 m; at 5 m the whole card's lightness or color must carry the message.

### Cited Findings

**Letter height by distance**
- ADA signs, characters mounted 40-70 inches above the floor: at least 5/8 inch (15.9 mm) when viewed from under 6 feet, plus 1/8 inch per foot beyond 6 feet. Stroke 10-30% of character height, spacing 10-35%, non-glare finish, light-on-dark or dark-on-light. No contrast ratio is specified. — [US Access Board, chapter 7](https://www.access-board.gov/ada/guides/chapter-7-signs/). This is a US standard for building signs, used here only as a benchmark.
- A common sign-trade rule is 1 inch of letter height per 10 feet. Sources differ by context, and road signs use 1 inch per 25-40 feet. (excerpt; no single primary source confirmed)
- A digital-signage vendor gives the same comfortable figure (distance in feet x 0.1 inch) and half that as a minimum, with headlines at twice body size. The page contradicts itself in its point-size formulas, so use only the ratio. — [digitalsignage.com](https://digitalsignage.com/digital_signage/docs/guides/typography-viewing-distance)
- A control-room style guide sets a text minimum of 16 minutes of arc. (excerpt) — [ACORN style guide, arXiv](https://arxiv.org/pdf/2312.12579)
- Reading is fluent from about 0.2° to 2° of x-height; 0.2° is 12 minutes of arc. (excerpt) — [Legge and Bigelow 2011](https://legge.dl8.umn.edu/sites/legge.psych.umn.edu/files/2020-08/Legge%20Bigelow%202011%20Does%20size%20matter%20for%20reading%3F%20A%20review%20of%20findings%20from%20vision%20science%20and%20typography.pdf)
- For glance reading, white-on-black text in dark surroundings gave the worst legibility; dark-on-light did better, and all conditions did better in bright light. (excerpt) — [Dobres et al. 2017](https://pubmed.ncbi.nlm.nih.gov/28166901/)

**Material 3 default sizes**
- Display 57/45/36sp, headline 32/28/24sp, title 22/16/14sp, body 16/14/12sp, label 14/12/11sp. Display to body styles are Regular weight, except title medium and small, which are Medium like the labels. — [Material Components Android](https://raw.githubusercontent.com/material-components/material-components-android/master/docs/theming/Typography.md)

**Contrast**
- WCAG 2.2 AA: 4.5:1 for text, 3:1 for large text (at least 18pt, or 14pt bold; about 24px and 18.5px). — [W3C, Contrast (Minimum)](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html)
- WCAG 2.2 AA: 3:1 against adjacent colors for the visuals needed to identify controls, states and meaningful graphics. Inactive controls are exempt. — [W3C, Non-text Contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html)
- Android gives the same two ratios: 4.5:1 for small text and 3:1 for the rest. — [Android accessibility](https://developer.android.com/guide/topics/ui/accessibility/apps)

**Touch**
- Android recommends touch targets of at least 48x48dp: "Larger is even better." — [Android accessibility](https://developer.android.com/guide/topics/ui/accessibility/apps)
- WCAG 2.2: 24x24 CSS px at AA. — [W3C, 2.5.8](https://www.w3.org/WAI/WCAG22/Understanding/target-size-minimum.html). 44x44 at AAA, with larger targets advised for frequent controls and irreversible actions. — [W3C, 2.5.5](https://www.w3.org/WAI/WCAG22/Understanding/target-size-enhanced.html)
- US reach range for wall-mounted operable parts is 15-48 inches above the floor when unobstructed. (excerpt) — [US Access Board, chapter 3](https://www.access-board.gov/ada/guides/chapter-3-operable-parts/)

**Android large screens**
- Google's tablet guidance asks for responsive layouts based on window size classes, multi-pane layouts where appropriate, and bottom sheets that are not full width. — [Android adaptive quality, tier 2](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-2.md.txt)
- Content must fill the display area without overflowing and keep its state through rotation. — [Android adaptive quality, tier 3](https://developer.android.com/docs/quality-guidelines/adaptive-app-quality/tier-3.md.txt)

### Inferences
- Computed sizes, assuming a 10.1-inch 16:10 tablet at 1280x800dp (1dp = 0.170 mm), capital height 0.711 em and x-height 0.528 em. Those two are Roboto's proportions from memory, not checked against the font file. System font scale is assumed to be 1.0.

| Distance | Capitals at 16 arcmin | Capitals at 20 arcmin | x-height at 12 arcmin | Limit of normal (20/20) acuity, capitals at 5 arcmin |
|---|---|---|---|---|
| 1 m | 39sp | 48sp | 39sp | 12sp |
| 1.5 m | 58sp | 72sp | 58sp | 18sp |
| 2 m | 77sp | 96sp | 78sp | 24sp |
| 3 m | 116sp | 144sp | 117sp | 36sp |
| 4 m | 154sp | 193sp | 156sp | 48sp |
| 5 m | 193sp | 241sp | 194sp | 60sp |

- On that tablet, 57sp capitals are 6.9 mm tall and reach 16 arcmin at about 1.5 m. 24sp does so at about 0.6 m, and 14sp at about 0.4 m. The ADA sign minimum of 15.9 mm would be about 131sp.
- Workable tiers: state word 96-120sp (2-3 m); "until 14:30" and room name 40-57sp (1-1.5 m); timetable text 14-16sp or more, since it is read at arm's length. These are proposals from the table, not published values.
- "Available" at 120sp is about 500-600dp wide in a normal-width sans (estimate). That may not fit a half-width pane at 1280dp, so use a shorter word ("Free"), a condensed face or a wider pane. Measure in the chosen font.
- Aim for at least 4.5:1 on the status card even though large text only requires 3:1, because distance removes the size advantage.
- A light default theme with one dark or saturated in-use card fits the polarity finding, since offices are normally lit.

### Gaps
- No standard specific to meeting-room panels was found. ISO 9241-303 and ISO 24509 cover display legibility but are paywalled, and their numbers were not read.
- The real tablet's physical size is unknown. On a larger tablet at the same dp width, each sp is physically larger and the needed sp falls in proportion.
- Material's own type page returned no text to the fetch tool, so the sizes come from Google's component library docs.

## How do good calendar grids separate past, now, free, own booking and other bookings?

### Takeaway
Common practice is a solid hour line with a lighter or dotted half-hour line, a thin high-contrast now-line on today only, and faded past time. No standard was found for "mine" versus "others", so that needs a deliberate choice that uses more than hue.

### Cited Findings

**Now**
- Google Calendar's now marker is a horizontal line at the current time in Day and Week view (added 2007). — [Google Workspace Updates](https://workspaceupdates.googleblog.com/2007/06/google-calendar-adds-current-time-line.html?hl=en)
- FullCalendar draws a 1px solid line across the day plus a small arrow at the time axis. — [FullCalendar 6.1.15 source](https://cdn.jsdelivr.net/npm/@fullcalendar/timegrid@6.1.15/index.global.js). Its default color is red, and today's column gets a pale yellow tint. — [FullCalendar variables](https://raw.githubusercontent.com/fullcalendar/fullcalendar/v6.1.15/packages/core/src/styles/vars.css)
- Mantine shows the line only on the current day by default, with an optional time bubble. — [Mantine DayView](https://mantine.dev/schedule/day-view)
- Outlook users complained that its line ran across past appointments and obscured their text. (excerpt; forum) — [Microsoft Tech Community](https://techcommunity.microsoft.com/t5/microsoft-365/need-to-turn-off-time-line-on-365-outlook-calendar/m-p/2614047)

**Past**
- Google Calendar has a "Reduce the brightness of past events" option, which makes completed events look faded. — [Zapier](https://zapier.com/blog/google-calendar-settings-for-productivity/)
- LG's day view shaded elapsed time slots gray above the now-line. (excerpt) — [LG guide](https://www.lg.com/us/mobile-phones/VS870/Userguide/323.html)

**Hour and half-hour rules**
- FullCalendar defaults to 30-minute slots. — [FullCalendar slotDuration](https://fullcalendar.io/docs/slotDuration). The minor slots get a dotted top border. — [FullCalendar 6.1.15 source](https://cdn.jsdelivr.net/npm/@fullcalendar/timegrid@6.1.15/index.global.js). The border color is #ddd. — [FullCalendar variables](https://raw.githubusercontent.com/fullcalendar/fullcalendar/v6.1.15/packages/core/src/styles/vars.css)
- Mantine can drop sub-hour lines entirely and show one line per hour while still booking at the smaller step. — [Mantine DayView](https://mantine.dev/schedule/day-view)

**Free and closed time**
- Teams panels label free gaps as rows in their own right: "Available, 11:00 AM - 3:00 PM", with a green bar against lavender bars for meetings. In the newer version, bookable gaps also carry a chevron. — [Microsoft Learn screenshot](https://learn.microsoft.com/en-us/microsoftteams/devices/media/book-future-meetings-from-panel-device/panel-bookinfuture-01.jpg)
- To book ahead on a Teams panel, tap the chevron beside a free slot, choose start and end, then Reserve. — [Microsoft Learn, book future meetings](https://learn.microsoft.com/en-us/microsoftteams/devices/book-future-meetings-from-panel-device)
- FullCalendar shades non-business hours with a translucent light gray. — [FullCalendar variables](https://raw.githubusercontent.com/fullcalendar/fullcalendar/v6.1.15/packages/core/src/styles/vars.css). Mantine has separate backgrounds for business and non-business hours. — [Mantine DayView](https://mantine.dev/schedule/day-view)

**Booking fills**
- Outlook 2013: free is white, busy is a darker shade of the category color, tentative has hash marks on the left edge. The page was last reviewed in 2013. — [Slipstick](https://www.slipstick.com/outlook/calendar/understanding-outlooks-calendar-patchwork-colors)
- In Teams calendar, users report that solid means accepted and diagonal lines mean tentative. (excerpt; forum) — [Microsoft Tech Community](https://techcommunity.microsoft.com/discussions/microsoftteams/teams-calendar-meeting-solid-vs-shaded/2526675)

### Inferences
Suggested treatment, built from the patterns above. Each state differs in at least two ways, so it holds in grayscale:

| State | Fill | Second cue |
|---|---|---|
| Free | Plain surface | Empty; a "+" or label on touch or selection |
| Past | Faint gray surface, muted text | Not tappable; ends at the now-line |
| Now | No fill | 2dp line with a dot or time label at the axis, today's column only, never drawn over booking text |
| Someone else's booking | Mid-gray or light tint | Name and time in text |
| Own booking | Solid strong fill, inverted text | The word "You" or a thick left edge |
| Selection in progress | Outline in the accent color | Time range label |

- Avoid hatching for other people's bookings, because calendar users already read it as "tentative".
- Use a solid hour line and a lighter or dotted half-hour line. Gridlines are supporting marks, so they can stay below 3:1 if the hour labels and slot edges remain clear. That is a reading of WCAG 1.4.11, not a ruling.
- If red marks the now-line, do not also use red for "in use". One accent should have one meaning.
- Half-hour rows need at least 48dp height to meet Android's touch target. Ten hours is then 960dp, more than the 800dp landscape height, so the grid must scroll and should open at the current time.

### Gaps
- No usability study was found comparing now-line, past or ownership styling. The evidence is product convention.
- Current Google Calendar and Outlook help pages did not describe these visuals, so line weights and colors in those two products are not documented here.
- SAP Fiori's calendar guidance returned HTTP 403 and was not read.
