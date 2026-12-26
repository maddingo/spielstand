# Spielstand v1 Implementation Plan

**Goal:** A round-based scorepad for Android with shared code ready for iPhone.
**Architecture:** `shared` holds an immutable `Game`, a `GameStore` that saves each change, and all screens. `androidApp` supplies file storage and the activity.
**Tech stack:** Kotlin 2.4.10, Compose Multiplatform 1.11.1, AGP 9.1.1, Gradle 9.6.1 (the set in JetBrains' KMP-App-Template), kotlinx.serialization.
**Spec:** `docs/superpowers/specs/2026-12-25-spielstand-design.md`

## Global constraints
- minSdk 26, app ID `no.maddin.spielstand`, no INTERNET permission, `allowBackup=false`
- All visible text in `composeResources/values/strings.xml`

## Review focus
1. App killed mid-round: typed scores come back
2. Player removed or added while a round is half entered
3. Damaged save file: kept aside, app still opens
4. Failed save: the user is told
5. Large and negative scores: totals don't overflow

## Tasks
- [x] 1. `Game.kt` + `GameTest`: `total`, `addPlayer`, `renamePlayer`, `movePlayer`, `removePlayer`, `hasScores`, `addRound`, `setScore`, `deleteRound`, `restarted`
- [x] 2. `ScoreInput.kt`, `RoundDraft.kt` + `EntryTest`: digits, backspace, sign, stepping, `withPlayers`
- [x] 3. `GameStore.kt` + `GameStoreTest`: `GameStorage` interface, load, `update`, damaged file, failed save
- [x] 4. Screens: `App`, `Scoreboard`, `NumberPad`, `PlayersSheet`, `Dialogs`, `Theme`
- [x] 5. `androidApp`: `FileGameStorage`, activity, manifest, icon
- [ ] 6. Run `./gradlew :shared:jvmTest :androidApp:assembleDebug`
