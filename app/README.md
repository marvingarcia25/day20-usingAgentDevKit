# Skincare Tracker

A local-only Android app for tracking your skincare routine, daily skin condition, and progress
photos. Built with Kotlin, Jetpack Compose (Material 3), and Room. No backend, no account, no
sync — everything stays on the device.

## Screens (bottom navigation)

- **Routine** ("My Routine") — Morning/Evening segmented tabs of your routine products. Each
  product card shows its type, brand + name, a sun/moon icon for the time-of-day context, and a
  circular check-off for today. "+ Add Product" opens the Add/Edit Product screen (name, brand,
  type, time of day, optional photo via the Photo Picker).
- **Skin Log** — date navigator with a week strip, active-ingredient chips for the selected day,
  irritation/breakout severity sliders (0–5, with a green-to-red gradient track), and notes. Edits
  upsert that day's `DailyLog`.
- **Progress** ("Progress Photos") — a 3-column grid of photos grouped by month, with a
  1M/3M/6M/1Y time-range filter. The "+" action picks a photo via the Photo Picker, copies it into
  app-private storage, and logs it for today.
- **More** — app name, short description, and version.

## Seed data

On first launch the database is pre-populated with:

- 5 routine products (CeraVe Hydrating Cleanser, The Ordinary Niacinamide 10% + Zinc 1%, Belif The
  True Cream Aqua Bomb, Beauty of Joseon Relief Sun SPF 50+ PA++++, Paula's Choice 1% Retinol
  Treatment).
- Today's `DailyLog` with sample active ingredients, irritation/breakout levels, and notes.
- 9 progress photo placeholders dated across the last ~3 months.

Photos (product photos and progress photos) are selected via the Android Photo Picker and copied
into app-private storage (`filesDir/photos/`).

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
