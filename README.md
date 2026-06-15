# Skincare Routine Tracker

**Day 20 of #1000DaysOfBuilding** — a local-only **Android** app for tracking your skincare
routine, daily skin condition, and progress over time. Built with **Kotlin + Jetpack Compose
(Material 3) + Room**. No backend, no account, no sync — everything stays on the device.

This project's twist: it was built *using* [AgentDevKit](https://github.com/marvingarcia25/day19-AgentDevKit)
(day 19) — the clone-and-go agentic-AI dev environment — as a real-world test of that workflow. See
[How it was built](#how-it-was-built).

---

## Features

A four-tab app (bottom navigation) with a rose/blush + cream Material 3 theme:

- **Routine** — Morning/Evening tabs of your products. Each card shows type, brand + name, a
  sun/moon time-of-day icon, and a per-day check-off. Add/edit products (name, brand, type, time of
  day, optional photo).
- **Skin Log** — day navigator + week strip, daily **active-ingredient chips**, irritation &
  breakout sliders (0–5, green-to-red gradient) with severity labels ("Mild (2/5)"), and notes.
  One entry per day.
- **Progress Photos** — a month-grouped photo grid with a 1M/3M/6M/1Y range filter; "+" adds a
  photo via the Android Photo Picker.
- **More** — app info and version.

Ships with **sample data** on first launch (5 real products, a sample skin log, placeholder
progress photos) so it looks populated out of the box.

See [`app/README.md`](app/README.md) for the full screen-by-screen breakdown.

---

## Tech stack

| Area | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose (Material 3) |
| Persistence | Room (local SQLite), `RoutineCompletion` / `DailyLog` / `ProgressPhoto` |
| Architecture | Single-Activity, MVVM (ViewModel + StateFlow), manual DI |
| Images | Android Photo Picker → copy to app-private storage, Coil for display |
| Build | Gradle (wrapper), AGP 8.9.x, compileSdk/targetSdk 36, minSdk 26, JDK 17 |

---

## Build & run

```bash
./gradlew assembleDebug      # → app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest  # JVM unit tests (31, no emulator needed)
```

Requires a `local.properties` (gitignored) with `sdk.dir` pointing at your Android SDK — details in
[`AGENTS.md`](AGENTS.md).

**Sideload the APK:** copy `app-debug.apk` to your phone and open it (enable "install unknown
apps"), or with a device on ADB:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## How it was built

This app was built end-to-end through the **AgentDevKit** workflow, as a dogfooding exercise:

1. **`/plan`** scoped the app and forced the real decisions up front (Android vs. web, MVP vs. full
   feature set, what "done" means with no emulator).
2. **Delegation** — implementation was handed to specialist sub-agents on a cheaper model to save
   tokens; they scaffolded Gradle, wired Room + Compose, wrote tests, and iterated to green.
3. **Verify, don't assert** — every "tests pass" claim was re-checked by actually running
   `assembleDebug` + `testDebugUnitTest`.
4. **Guardrails** — permissions/hooks and confirmation gates caught a wrong push target and an
   unintended public-visibility assumption before anything left the machine.

The conventions the agents followed live in [`AGENTS.md`](AGENTS.md); the dev environment itself is
[AgentDevKit](https://github.com/marvingarcia25/day19-AgentDevKit).

---

## License

MIT.
