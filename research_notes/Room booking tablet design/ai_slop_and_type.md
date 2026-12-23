# AI-generated look: tells, alternatives, and open typefaces for a wall panel

Researched 2026-12-22. "Measured" means font files were downloaded from the linked repository and read with fontTools on that date; the numbers are not published by the foundry. Most "tells" sources are opinion pieces, vendor blogs or prompt files. They show what people say looks generated, not a tested detection method.

## Which tells do designers name most often in 2025-2026?

### Takeaway
There are two waves. First: purple/indigo gradients, Inter, identical rounded shadowed cards, glow and glass. Second, seen when the first set is banned: cream with a high-contrast serif and terracotta or sage, near-black with one acid accent, and hairline "newspaper" layouts. The common thread is unexamined defaults and decoration that carries no information, so swapping one palette for another does not fix it.

### Cited Findings

**First wave**
- Purple/blue/indigo gradients are named as particularly common — [Supercharge Design, 18 Dec 2026](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design); one studio calls the indigo-to-purple gradient "the loudest AI tell in 2026" — [925Studios](https://www.925studios.co/blog/ai-slop-design-tells); also named by [Canatselis, 23 Jul 2026](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c)
- Inter, or Inter with only a system fallback — [Canatselis](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c); "Inter, Roboto or the system stack for every word" — [Capital & Compute, 25 Sep 2026](https://capitalandcompute.net/blog/fix-ai-slop-design/)
- Other fonts named: Instrument Sans — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design); Roboto, Arial/Helvetica, Open Sans and Space Grotesk — [AI Skill Market, 7 Jun 2026](https://aiskill.market/blog/banning-inter-the-font-tell)
- One radius and one padding on everything ("the same 16px radius and 24px padding, the page goes flat") — [Canatselis](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c)
- Cards inside cards; cards with identical radii, borders and shadows — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design); every piece of content wrapped in a rounded bordered card — [yage.ai, 12 Dec 2026](https://yage.ai/share/llm-ui-smells-two-step-audit-en-20261212.md)
- Colored line on the left edge of a rounded panel — [Canatselis](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c); [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design)
- Glassmorphism, blurred backgrounds, neon accents, glow, blinking green dots, bouncing buttons — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design); a pulsing green dot beside static content — [yage.ai](https://yage.ai/share/llm-ui-smells-two-step-audit-en-20261212.md)
- Sparkle icons, heavy use of Lucide icons, emoji used as icons, arrows on nearly every button, pill badges and chips — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design)
- Light gray text on white; oversized headlines in very thin weights — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design)
- Everything fades in with the same timing, or nothing moves; empty, loading and error states are missing — [Canatselis](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c)

**Second wave**
- Cream background (near #F4F1EA), high-contrast serif display, terracotta accent (near #D97757) — [Anthropic frontend-design skill](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md); oatmeal-cream with serif headings, monospace subtext and terracotta or sage — [yage.ai](https://yage.ai/share/llm-ui-smells-two-step-audit-en-20261212.md); cream backgrounds "increasingly noticeable" — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design)
- Near-black background with one acid-green or vermilion accent; tinted near-black (#0B0B0B, #111) standing in for black — [Anthropic frontend-design skill](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md)
- Broadsheet look: hairline rules, zero radius, dense columns — [Anthropic frontend-design skill](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md)
- Tracked all-caps label above every heading, monospace for small labels, "A · B · C" strings, 01/02/03 markers on things that are not a sequence, one accented word in a headline — [Anthropic frontend-design skill](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md)
- Large italic serif headlines, monospace for ordinary interface elements — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design)

**Neutral minimalism is also a default**
- Nielsen Norman Group found that screens without a specified style "appear flat and interchangeable" and lack "visual identity and emotion"; it links this to training data and to defaults such as Shadcn and Tailwind — [NN/g, Wang & Brown, 24 Oct 2025](https://nngroup.com/articles/ai-prototyping/)
- Large progress rings or single-number boxes can dominate a page with little useful content — [NN/g, Wang, 5 Dec 2025](https://nngroup.com/articles/vague-prototyping/)

### Inferences
- The current plain black/white/gray with the system font avoids purple but matches the "neutral default" NN/g describes. Removing color is not enough.
- A redesign should avoid all three second-wave recipes, including the hairline, zero-radius one, which is the easiest to fall into from a monochrome start.
- For this app the riskiest tells are: status card with a colored left edge, a pulsing "free" dot, a pill badge repeating the status, every timetable slot as its own rounded card, and an all-caps label above each section.

### Gaps
- No source measured how often each tell occurs. "Most often" here means it recurs across the sources read.
- Several listed sources share ancestry: Capital & Compute says its list draws on Anthropic's skill, so those two are not independent.
- Two UX Collective articles and one UX Planet article returned HTTP 403 and were not read.
- Nearly all sources discuss websites. None covers wall panels or Android.

## What do they recommend instead for color, type, shape and layout?

### Takeaway
Choose deliberately and give each choice a job: a small named palette with roles, one or two typefaces, radius and elevation that follow hierarchy, tables where content is tabular, and motion only to show a change.

### Cited Findings

**Color**
- 4 to 6 named colors with roles, derived from the product's own materials — [Capital & Compute](https://capitalandcompute.net/blog/fix-ai-slop-design/)
- Name colors by function (primary action, warning, success), not decoration — [Canatselis](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c)

**Type**
- One or two families, clearly distinct if two — [Anthropic frontend-design skill](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md)
- Change the font first and apply it consistently — [Canatselis](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c)

**Shape and elevation**
- Vary radius and elevation by hierarchy — [Capital & Compute](https://capitalandcompute.net/blog/fix-ai-slop-design/)
- Remove containers without a purpose; group with spacing and type — [Supercharge Design](https://supercharge.design/blog/60-signs-of-ai-slop-in-ui-design)
- Material Components 1.10 sets corners through theme attributes `shapeAppearanceCornerSmall`, `shapeAppearanceCornerMedium` and `shapeAppearanceCornerLarge` (defaults 8, 12, 16dp), each pointing to a style with `cornerFamily` and `cornerSize` — [Material Components Android 1.10.0 Shape docs](https://github.com/material-components/material-components-android/blob/1.10.0/docs/theming/Shape.md)

**Layout and content**
- Use rows or tables where content is tabular — [Capital & Compute](https://capitalandcompute.net/blog/fix-ai-slop-design/)
- Make the primary element larger, closer and heavier, and let the rest recede — [Canatselis](https://world.hey.com/kostac/spot-the-slop-a-ui-designer-s-guide-to-fixing-ai-defaults-4c448c9c)
- Spend boldness in one place; borders, dividers and labels should encode information — [Anthropic frontend-design skill](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md)
- Reserve status badges for exceptions such as disconnected or error — [yage.ai](https://yage.ai/share/llm-ui-smells-two-step-audit-en-20261212.md)
- Name a recognizable style and work from visual references, not "clean" or "modern" — [NN/g](https://nngroup.com/articles/vague-prototyping/)
- Plain verbs, sentence case; errors say what happened and how to fix it — [Anthropic frontend-design skill](https://raw.githubusercontent.com/anthropics/skills/main/skills/frontend-design/SKILL.md)

### Inferences
Suggested translation for this app (design judgement, not sourced rules):

| Area | Do | Avoid |
|---|---|---|
| Color | Flat fills. One neutral family plus two status colors that appear only for room state, always with a word ("Free", "In use"). Error stays a separate role | Gradient, tinted glow, status color reused as decoration |
| Source of color | The physical room: door sign, wall, office signage | A trend palette, cream + terracotta, black + acid green |
| Status | Fill the whole status pane; put the state word and the "until" time at the largest size | Card with colored edge, pulsing dot, pill repeating the state |
| Timetable | One continuous grid: time column, thin lines on the hour, booked time as solid blocks spanning their slots | One rounded card per slot |
| Shape | Three steps by role, e.g. 2-4dp for blocks in the grid, 8dp for buttons and fields, 0dp for full-bleed panes | One radius everywhere; all corners 0 |
| Elevation | None on resting surfaces; only dialogs lift | The same soft shadow everywhere |
| Type | One family, 3 weights, large jumps in size, tabular figures for times | All-caps tracked labels, monospace labels, thin display weights |
| Icons | Only where they save reading (settings, back, delete) | Sparkles, icon in a tinted circle, arrow on each button |
| Motion | State change and press feedback | Entrance animation on each section |

### Gaps
- No source gives tested values for a wall-mounted panel; the dp values above are starting points to check on the device.
- Contrast and viewing-distance rules were not researched here.

## Which OFL typefaces suit a wall panel?

### Takeaway
IBM Plex Sans is the lowest-risk choice: digits have equal width by default, I/l/1 are clearly different, static files exist, and accented Latin coverage is full. Overpass has the best subject link (road signs) but sits high in its line box. Take Barlow only from Google Fonts: the Medium file in the author's repository has uneven "tabular" figures.

### Cited Findings

**Comparison.** License and file lists are from the linked repositories. Figures, coverage and shapes were measured in the static Medium file (B612: Regular) from those repositories.

| Typeface | Weights (static TTF) | Variable font | Equal-width digits | Accented Latin test* | I / l / 1 | Repository |
|---|---|---|---|---|---|---|
| IBM Plex Sans | 7 + "Text", with italics | Yes (wght, wdth) | By default; no feature needed. `zero` available | All present | Distinct | [IBM/plex](https://github.com/IBM/plex) |
| Overpass | 9, with italics | Yes (wght) | With `tnum`. `zero` available | All present | I and l similar | [RedHatOfficial/Overpass](https://github.com/RedHatOfficial/Overpass) |
| Public Sans | 9, with italics | Yes (wght) | With `tnum` | All present | l has a tail; distinct | [uswds/public-sans](https://github.com/uswds/public-sans) |
| Atkinson Hyperlegible Next | 7, with italics | Yes (wght) | With `tnum` | Missing ễ ạ ươ ế ō | Distinct; zero slashed by default | [googlefonts/atkinson-hyperlegible-next](https://github.com/googlefonts/atkinson-hyperlegible-next) (archived) |
| Source Sans 3 | 7, with italics | Yes (wght) | By default; no feature needed. `zero` available | All present | Distinct | [adobe-fonts/source-sans](https://github.com/adobe-fonts/source-sans) |
| Barlow | 9, with italics; also Semi Condensed, Condensed | Not in Google Fonts | With `tnum`; see defect below | All present | I and l nearly identical | [jpt/barlow](https://github.com/jpt/barlow) |
| B612 (rejected) | 2, with italics | Not in Google Fonts | By default | Missing ł ř ž ğ ı ő ă ș ț đ ō ā and Vietnamese | Distinct | [polarsys/b612](https://github.com/polarsys/b612) |

*Test string: é è ñ Ñ ü ö ç å ø ß ł ř š ž ğ ı ő ă ș ț ễ ạ ư ơ đ ế ō ā.

- All seven are listed under the OFL in Google Fonts metadata, e.g. [IBM Plex Sans](https://github.com/google/fonts/blob/main/ofl/ibmplexsans/METADATA.pb), [Overpass](https://github.com/google/fonts/blob/main/ofl/overpass/METADATA.pb), [Public Sans](https://github.com/google/fonts/blob/main/ofl/publicsans/METADATA.pb), [Atkinson Hyperlegible Next](https://github.com/google/fonts/blob/main/ofl/atkinsonhyperlegiblenext/METADATA.pb), [Source Sans 3](https://github.com/google/fonts/blob/main/ofl/sourcesans3/METADATA.pb), [Barlow](https://github.com/google/fonts/blob/main/ofl/barlow/METADATA.pb), [B612](https://github.com/google/fonts/blob/main/ofl/b612/METADATA.pb)
- **Barlow defect (measured):** in the author's repository, Barlow-Medium's `tnum` digits range from 509 to 540 units wide, so times would not align — [jpt/barlow file](https://github.com/jpt/barlow/blob/main/fonts/ttf/Barlow-Medium.ttf). In the Google Fonts copy all ten are 533 units — [google/fonts file](https://github.com/google/fonts/blob/main/ofl/barlow/Barlow-Medium.ttf)
- **Overpass vertical position (measured):** 0.183em above capitals, 0.383em below the baseline, so text sits high in buttons. IBM Plex Sans is 0.327/0.275 and Public Sans 0.227/0.225 — [Overpass file](https://github.com/RedHatOfficial/Overpass/blob/master/fonts/ttf/Overpass-Medium.ttf), [Plex file](https://github.com/IBM/plex/blob/master/packages/plex-sans/fonts/complete/ttf/IBMPlexSans-Medium.ttf), [Public Sans file](https://github.com/uswds/public-sans/blob/develop/fonts/ttf/PublicSans-Medium.ttf)
- **Static Medium file sizes (measured):** Public Sans 82 KB, Overpass 210 KB, IBM Plex Sans 204 KB, Source Sans 3 414 KB (same files as above; [Source Sans 3 file](https://github.com/adobe-fonts/source-sans/blob/release/TTF/SourceSans3-Medium.ttf))

**Design origin**
- Overpass interprets the U.S. "Highway Gothic" road-sign letterforms and is offered for UI and wayfinding signage — [Google Fonts description](https://github.com/google/fonts/blob/main/ofl/overpass/DESCRIPTION.en_us.html)
- Barlow draws on California car plates, highway signs, buses and trains — [Google Fonts description](https://github.com/google/fonts/blob/main/ofl/barlow/DESCRIPTION.en_us.html)
- Source Sans is intended to work well in user interfaces — [Google Fonts description](https://github.com/google/fonts/blob/main/ofl/sourcesans3/DESCRIPTION.en_us.html)
- B612 was designed and tested for aircraft cockpit screens — [Google Fonts description](https://github.com/google/fonts/blob/main/ofl/b612/DESCRIPTION.en_us.html)
- Public Sans adds tabular figures and a tailed l to Libre Franklin, but its README says it is "not currently being actively developed or maintained" — [Public Sans README](https://raw.githubusercontent.com/uswds/public-sans/develop/README.md)
- Atkinson Hyperlegible Next: seven weights, over 150 languages, from the Braille Institute — [Braille Institute](https://www.brailleinstitute.org/freefont/)

**Overuse**
- Barlow and IBM Plex Sans are recommended as "industrial/DIN-adjacent" departures from Inter — [Font Alternatives, 27 Jan 2026](https://fontalternatives.com/blog/neo-grotesk-fatigue-2026/). IBM Plex Sans is also suggested as an Inter replacement in an AI-prompting blog — [AI Skill Market](https://aiskill.market/blog/banning-inter-the-font-tell)
- Atkinson Hyperlegible Next is no. 2 in Creative Boom's fonts for 2027 — [Creative Boom, 7 Dec 2026](https://creativeboom.com/inspiration/top-50-fonts-in-2027)

**Android**
- Fonts in XML arrived in Android 8.0 (API 26); the support library brings `res/font` and font families to API 16+, using `app:` attributes in the family file — [Android: Fonts in XML](https://developer.android.com/develop/ui/views/text-and-emoji/fonts-in-xml)
- `TextView.setFontVariationSettings` was added in API 26 — [Android API 26 diff](https://developer.android.com/sdk/api_diff/26/changes/android.widget.TextView)
- `android:fontFeatureSettings="tnum"` selects tabular figures and needs API 21 — [Stack Overflow answer (mirror; seen as a search summary only)](https://kiwix.lema.org/stackoverflow.com_en_all_2023-11/a/41143337)

**License duties**
- When bundling an OFL font in a mobile app, include the copyright statement, license notice and license text; only the font files used are needed — [OFL FAQ 1.20](https://openfontlicense.org/ofl-faq/)
- Removing parts of a font counts as modification and normally cannot keep a Reserved Font Name — [OFL FAQ 2.6](https://openfontlicense.org/ofl-faq/). "Plex" is reserved — [Plex OFL.txt](https://github.com/google/fonts/blob/main/ofl/ibmplexsans/OFL.txt); so is "Source" — [Source Sans OFL.txt](https://github.com/google/fonts/blob/main/ofl/sourcesans3/OFL.txt)

### Inferences
- **Order of preference:** (1) IBM Plex Sans; (2) Overpass if a road-sign character is wanted and button text is checked for vertical centering; (3) Public Sans, neutral and small but unmaintained; (4) Source Sans 3. Barlow only from Google Fonts. Atkinson only if Vietnamese names are not expected.
- Plex is becoming a common Inter substitute. The typeface alone will not make the screen distinctive; scale, status treatment and timetable form matter more.
- Because minSdk is 24, bundle static Regular, Medium and Bold (or SemiBold) files in `res/font` with one family XML, and set it in the theme's text appearances. Three Plex files should be about 0.6 MB before compression, judging by the Medium file.
- Do not subset Plex or Source Sans files without renaming them. Ship `OFL.txt` in the app.
- With Plex or Source Sans, times align without `fontFeatureSettings`. The others need `tnum` on each time label or in its text appearance.

### Gaps
- Glance-legibility studies (Dobres et al., [PMC5213401](https://pmc.ncbi.nlm.nih.gov/articles/PMC5213401)) could not be opened. Search summaries say humanist type beat a square grotesque and dark-on-light beat light-on-dark, but this was not checked against the paper, and none of the fonts above is known to have been tested in it.
- No source compares these typefaces at wall-panel distance.
- Only Medium (B612: Regular) was measured, so other weights may differ. I/l/1 was judged by eye from one rendered sample.
- b612-font.com now serves betting content; do not link to it. Use the repository.
- tribby.com's Barlow page was unavailable; its details come from Google Fonts.
