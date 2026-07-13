# Virgin Active take-home

Hi. I built this for the Virgin Active engineering assessment. Kotlin Multiplatform app, shared Compose UI on Android and iOS, talks to the bundled mock API.

Brief said 4 hours. I went probably 6 in total, not a weekend. Most of that went on API docs, Ktor auth refresh, and one stretch where the timetable showed zero classes because I'd messed up the date filter. If the UI looks decent it's because I kept fixing it until it didn't annoy me.

## Quick note on ChatGPT / Copilot

I used it heavily on the **UI** (screens, cards, layout) because time was tight. Brief was 4 hours, I probably did 6. I still wired navigation, state, booking flows, and error handling myself. I wanted to spend the time on the API layer and making booking actually work, not hand-crafting every composable.

Repository, ViewModels, auth, manifest parsing, booking sync: mine. More detail in [WRITEUP.md](./WRITEUP.md).

## Quick start

1. Start the mock API from the parent folder:

```bash
cd ..
./start.command
```

2. Build and run:

```bash
# Android
./gradlew :androidApp:assembleDebug

# iOS: open iosApp/iosApp.xcodeproj in Xcode, or link the framework first
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

3. Sign in: `avid.runner@virginactive.mock` / `password123`

Android emulator hits `10.0.2.2:8080`. iOS simulator uses `localhost:8080`.

## What's in here

| Module | What it does |
|---|---|
| `shared/` | Almost everything. API, models, ViewModels, Compose UI |
| `androidApp/` | Thin Android shell (`MainActivity`) |
| `iosApp/` | SwiftUI wrapper around the shared framework |

## What I focused on

- Login with bearer tokens and automatic refresh
- Server-driven home screen (greeting, hero, club, class carousel, rewards, goals)
- Weekly timetable with booked / waitlisted shown inline
- Book and join waitlist, confirmation screen
- Booking status stays in sync across home, timetable, and class detail after book/cancel
- 12-hour cancellation warning
- Add to calendar / set reminder (platform-specific)

## Tests

```bash
./gradlew :shared:testAndroidHostTest
```

21 tests. Mapping, booking-status store, ViewModel behaviour around book/cancel.

## Read more

**[WRITEUP.md](./WRITEUP.md)** for how I integrated the API, what I noticed, trade-offs, and what I'd do next.
