# Skincare Tracker

A local-only Android app for tracking your skincare routine and daily skin condition. Built with
Kotlin, Jetpack Compose (Material 3), and Room. No backend, no account, no sync — everything stays
on the device.

## Features

- **Timeline** — reverse-chronological list of daily check-ins, with irritation/breakout levels
  and an optional photo thumbnail for each day.
- **Daily check-in** — log today's irritation and breakout severity (0–5 sliders), notes, and an
  optional photo. Saving again on the same day updates that day's entry (one log per day).
- **Products** — list of skincare products with brand, category, active-ingredient tags, and an
  active/inactive toggle.
- **Add/edit product** — name (required), brand, category, ingredient tags, notes, active toggle.

Photos are selected via the Android Photo Picker and copied into app-private storage
(`filesDir/photos/`).

## Building

From the repo root:

```bash
./gradlew assembleDebug
```

This produces `app/build/outputs/apk/debug/app-debug.apk`. Requires a `local.properties` file
(gitignored) pointing `sdk.dir` at your Android SDK — see the root `AGENTS.md` for details.

## Sideloading the APK

1. Enable "Install unknown apps" for your file manager / browser on the Android device.
2. Copy `app/build/outputs/apk/debug/app-debug.apk` to the device.
3. Open the file on the device and follow the install prompts.

Or, with a device connected over ADB:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Running tests

```bash
./gradlew testDebugUnitTest
```
