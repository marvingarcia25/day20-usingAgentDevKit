# AGENTS.md

> This is the single source of truth for how AI coding agents work in this repository. It follows
> the open [AGENTS.md standard](https://agents.md), so Codex, Cursor, Gemini CLI, and others read it
> directly. Claude Code reads it via an `@AGENTS.md` import in `CLAUDE.md`.
>
> **Keep it short.** A long file gets ignored. Include only what the agent can't guess. Prune often.

## Project overview

This is a Kotlin + Jetpack Compose (Material 3) + Room Android app that tracks a user's skincare
routine and daily skin condition, entirely on-device (no backend, no sync). The entry point is
`app/src/main/java/com/skincare/tracker/MainActivity.kt`. Business logic and data access live in
`app/src/main/java/com/skincare/tracker/data/` (Room entities, DAOs, repository, photo storage,
validation); UI lives in `app/src/main/java/com/skincare/tracker/ui/` (ViewModels, Compose screens,
navigation). Tests live in `app/src/test/`.

## Setup commands

```bash
./gradlew assembleDebug   # builds app/build/outputs/apk/debug/app-debug.apk
```

Before the first build, create `local.properties` (gitignored) at the repo root pointing at your
Android SDK, e.g.:

```
sdk.dir=C\:\\Users\\<you>\\AppData\\Local\\Android\\Sdk
```

There is no emulator/AVD configured in this environment — verification is "compiles to a debug
APK" plus JVM unit tests, not running on a device.

## Testing

```bash
./gradlew testDebugUnitTest                                                  # run all JVM unit tests
./gradlew testDebugUnitTest --tests "com.skincare.tracker.data.ValidationTest"  # run one test class
```

- Always run `testDebugUnitTest` after a change and **before** claiming work is done.
- New behavior needs a test. Bug fixes start with a failing test that reproduces the bug.
- Room/database tests use Robolectric (`org.robolectric.RobolectricTestRunner`) so they run on the
  JVM without an emulator. ViewModel tests use `FakeSkincareRepository` + `kotlinx-coroutines-test`.

## Code style & conventions

- Android Studio default formatting is the source of truth — don't hand-format. Run
  `./gradlew lint` for static analysis; do NOT add ktlint or other formatters.
- Composition API style: functional `@Composable` screens, `ViewModel` + `StateFlow` for state,
  manual constructor injection via `ViewModelFactory` (no Hilt/Dagger).
- Naming: DAOs/repositories/ViewModels follow `<Entity>Dao`, `SkincareRepository`,
  `<Screen>ViewModel`. Room entities and TypeConverters live in `data/local/`.
- Error handling: validation (e.g. blank product names, severity clamping) lives in small pure
  functions in `data/repository/Validation.kt` so it's directly unit-testable.

## Project structure & boundaries

- `app/src/main/java/com/skincare/tracker/data/local/` — Room entities, DAOs, `AppDatabase`,
  `Converters`. Changes here may require bumping the Room schema version.
- `app/src/main/java/com/skincare/tracker/data/repository/` — `SkincareRepository` (business
  logic + validation), wraps the DAOs. UI and ViewModels should depend on this, not on DAOs
  directly.
- `app/src/main/java/com/skincare/tracker/data/photo/` — photo copy/path helpers for product and
  progress photos (stored under `filesDir/photos/`).
- `app/src/main/java/com/skincare/tracker/ui/` — `routine/` (My Routine + Add/Edit Product),
  `skinlog/` (Skin Log), `progress/` (Progress Photos), `more/` screens + ViewModels, plus `nav/`
  for the bottom navigation and Compose Navigation graph, and `theme/` for the Material 3 color
  scheme, shapes, and typography.
- Don't edit `app/build/`, `.gradle/`, or `gradle/wrapper/` — generated/managed by Gradle.
- Keep modules small and single-purpose. If a screen file is doing two jobs, split it.

## Git & PR conventions

- Branch from `main`; never commit directly to `main`.
- Branch names: `<type>/<short-desc>` (e.g. `feat/product-photos`, `fix/checkin-date-bug`).
- Commit messages: imperative mood, present tense ("Add X", not "Added X").
- One logical change per commit. Run `./gradlew testDebugUnitTest` before committing.
- Open a PR with a summary of *what* changed and *why*; link the issue.

## Working agreement (how to behave)

These mirror the principles in [docs/best-practices.md](docs/best-practices.md):

1. **Think before coding.** State assumptions. If the request is ambiguous, ask — don't guess.
2. **Simplicity first.** The minimum code that solves the problem. No speculative abstractions.
3. **Surgical changes.** Touch only what the task requires. Don't refactor adjacent code or
   "improve" formatting you weren't asked to change.
4. **Verify, don't assert.** Run the command, read the output, *then* report. "Tests pass" requires
   you to have actually run them.
5. **Plan multi-step work.** For anything non-trivial, write the plan first (use `/plan`), then
   execute against it.

## Security & safety

- Never commit secrets. Secrets come from environment variables / `.env` (git-ignored).
- Never log credentials, tokens, or PII. Check-in photos and notes stay local to the device.
- Don't add dependencies for trivial functionality you can write in a few lines.
- Treat `local.properties` and `app/build/` as read-only/generated — never commit them.

## Don't

- Don't disable tests, linters, or type checks to make something pass — fix the cause.
- Don't introduce a new framework/library without flagging the tradeoff first.
- Don't leave commented-out code or `TODO`s without an owner/issue.
