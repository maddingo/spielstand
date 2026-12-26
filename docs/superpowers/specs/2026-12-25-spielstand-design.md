# Spielstand v1 design

**Why:** Martin wants his own version of Score Counter (Szabolcs Árvai): a scorepad for round-based games on Android, possibly iPhone later.

**Goals**
- Add, rename, reorder and remove players at any time, no fixed limit. Late joiners have blank earlier rounds. Removing someone with scores asks first.
- Scoreboard: players across, one row per round. Names and totals stay visible while scrolling. Follows the phone's light/dark theme.
- "Add round" opens a number pad that steps through the players, with a +/− key. A skipped player stays blank and counts as 0. Tap a score to change it; long-press a round to delete it.
- One current game, saved after every change. "New game" keeps the players and clears the scores, after asking.

**Added in 1.1.0**
- Graph of the running totals, one line per player, instead of the table (issue #1). Touching it shows the totals after that round. Drawn with Compose, no chart library.
- Landscape layout, and columns that grow with large text.

**Non-goals (v1):** win rules, templates, saved past games, charts, timers, dice.
**Anti-goals:** accounts, ads, internet access, copying the original's name, look or code.

**Constraints:** Kotlin + Compose Multiplatform; screens and logic in common code. JSON file storage; each game has its own ID. Android 8.0+ (API 26). Text in resource files: English (default), German, Norwegian, following the phone's language. App ID `no.maddin.spielstand`.

**Approaches:** Compose Multiplatform (picked: close to Java/Gradle, carries over to iPhone); Flutter (new language); native Android only (iPhone screens would need rewriting).

**Builder's calls**
- Scores are limited to 6 digits. A round with no scores at all is not added.
- Closing the number pad keeps what was typed; "Add round" resumes it.
- An unreadable save file is set aside, never overwritten.
- Phone cloud backup is off, so scores stay on the phone.
