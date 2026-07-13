# Virgin Active Write-Up

README has the run instructions. This is me explaining how I built it, what the API threw at me, and what I'd change if I had a few more hours. Brief said 4. Honestly I went about 6.

I didn't try to wire every button on the home screen. I went deep on auth, the manifest, booking, and keeping booked/waitlisted status consistent when you move between screens. That felt like the real work in the brief.

---

## HTTP API integration

Most of my time went here.

### Auth and tokens

Login saves access and refresh tokens in memory (`AuthState`). Ktor's Auth plugin puts the bearer token on requests and refreshes on 401 via `POST /auth/refresh`.

Early on I hit a nasty bug: login and refresh were going out with an old bearer token still attached. Ktor doesn't skip those paths for you. I had to set `sendWithoutRequest` so anything with `auth` in the path goes out clean. Without that you get weird refresh loops.

If refresh fails (expired token, or you restarted the mock API and sessions are gone), tokens clear, the booking store clears, and you're back on login.

### Errors and retries

Everything in the repository goes through `apiCall`, which wraps results in `ApiResult`:

- `Success` when it worked
- `Error` with HTTP status and a message from the API body when I can parse it
- `Exception` for network or parse failures

Screens show a retry state instead of crashing or dumping a status code on the user.

For 5xx I retry up to 3 times with a short backoff. The mock API randomly throws server errors and I didn't want one bad response to make the whole app look broken. I don't retry 4xx. Those are real failures (class full, already booked, that kind of thing).

### Defensive parsing

The API isn't always clean. I treated parsing as part of the job:

- `ignoreUnknownKeys` and `isLenient` on JSON everywhere
- Enum fields (`classType`, `status`, `userBookingStatus`, `membershipTier`) fall back to safe defaults instead of crashing. I'd rather show a generic class than a white screen
- Manifest blocks come in as raw `JsonElement`. I map them into a sealed `ManifestBlock` hierarchy. Unknown types become `ManifestBlock.Unknown` and the UI skips them
- Empty bodies get a clear error instead of a deserialization stack trace

Main files: `ApiClient.kt`, `HttpResponseExt.kt`, `Repositories.kt`, `Mappers.kt`.

---

## Server-driven client structure

The home screen comes entirely from `GET /home/manifest`. You get a `blocks` array and every item is a different shape depending on `type`: greeting, hero, myClub, classCarousel, myRewards, myGoals, promotion, plus an `experimental` block for some users.

I mapped those to sealed `ManifestBlock` types in the domain layer and render each one in `HomeScreen`. If production adds a new block type, you'd add a subclass, a mapper branch, and a composable. The rest of the screen stays the same.

**What I actually wired:**

| Area | What I did |
|---|---|
| Login + auth | Full flow |
| Home manifest | Renders all block types. Only booking stuff navigates anywhere |
| Class carousel → class detail | Wired |
| Timetable → book / waitlist | Wired |
| Class detail → book / cancel | Wired |
| Booking confirmation | Wired |
| Rewards, goals, promotions | Display only. Tapping does nothing |

I chose that on purpose. Getting booking and manifest parsing right seemed more useful than faking five more nav targets.

Timetable is API-driven too (`GET /clubs/{id}/classes/timetable`). I filter to the next 7 days on the client because that's all the UI shows. The API sends a rolling week but past dates just clutter the list.

### Keeping booking status in sync

When you book or cancel, the timetable row, class detail, and home carousel badge should update without refetching everything. I added a `BookingStatusStore`, basically a `StateFlow` map keyed by club + class id.

ViewModels keep the data they got from the API and overlay whatever's in the store. Book succeeds → `recordBooking()` before going to confirmation. Cancel → set status to `none` (404 counts as already gone). Store clears on logout and auth failure.

That's in-app only. No polling, no WebSockets. Good enough for this mock and I didn't want to overclaim.

---

## What I noticed about the API

Stuff that actually changed how I built things.

**Venue time, not phone time.** Docs say show class times in the club's timezone. Don't convert to the user's device time. I pull HH:mm straight from the ISO string with regex instead of converting through Instant. Get this wrong and everything looks an hour off.

**Badge text is all over the place.** Carousel badges come back as plain strings: "Booked", "Waitlisted", "On waitlist". No enum. When I overlay status after a local book/cancel I just grep for keywords. Ugly but it works.

**The experimental block.** Shows up for `avid.runner`. No schema, no UI spec. I skip it. App shouldn't die when the server ships something new.

**Restart the mock API and everything's gone.** Sessions, bookings, all in memory. Client handles it: refresh fails, clear state, back to login. I didn't bother with persistent tokens for a take-home but the failure path is there.

**Random 5xx and slow responses.** Mock does that on purpose. Retries in the repo, retry button on screens.

**12-hour cancel warning.** Docs say that's a client concern. API won't stop you. I show a dialog when the class is within 12 hours.

**Full class means waitlist.** `status == full` → "Join Waitlist" on the button, waitlist position on confirmation.

**No image files bundled.** `imageRef` maps to Material Icons in `Cards.kt`. Good enough for a functional UI.

**Timetable date filter.** I only show today through today+7.

---

## How the code is laid out

Kotlin Multiplatform, Compose Multiplatform. Roughly 95% shared between Android and iOS.

```
shared/
├── data/           ApiClient, DTOs, mappers, repository
├── domain/         ManifestBlock, ClassInstance, Booking. No Android/iOS imports
├── presentation/   ViewModels, BookingStatusStore
├── ui/             Compose screens and components
├── util/           DateTimeUtils, calendar/reminder helpers (expect/actual)
└── di/             AppContainer. Manual wiring, no Koin
```

ViewModels expose `StateFlow`. Composables just render state. `BookingRepository` and `HomeRepository` are interfaces so tests can use fakes without mocking Ktor.

Navigation is a simple enum in `App.kt`, five screens. There's a `sessionNonce` that bumps on logout so ViewModels actually reset. Without it your old bookings stick around after you sign back in. I'd use a proper nav library in production but this is easy to follow for now.

Calendar and reminders split on platform: Android intents, iOS EventKit. Base URL is `10.0.2.2` on the emulator, `localhost` on the iOS simulator.

I kept the boring layers boring. The interesting bit is talking to the API and rendering whatever it sends back.

---

## Trade-offs

| Choice | Reason |
|---|---|
| Deep on booking + manifest, not every home tile | Brief cares about integration and judgement, not ticking every screen |
| Compose Multiplatform | Share as much as possible on a take-home |
| Manual DI | Less to read, fewer deps |
| BookingStatusStore overlay vs refetch | Feels instant, less API noise. Downside: won't see changes made elsewhere until you reload |
| Enum fallbacks | Crash on a weird enum during a demo helps nobody |
| Tokens in memory only | Fine for the mock. Real app needs Keychain / encrypted prefs |
| Material Icons | No PNGs in the package. Icons are fine for now |

---

## Tests

Not going for 100%. I tested what I actually cared about:

- Mapper behaviour for `userBookingStatus` (booked, waitlisted, garbage → none)
- `BookingStatusStore` (record, update, clear, keys don't clash)
- ViewModels picking up store changes on timetable, class detail, and home carousel

```bash
./gradlew :shared:testAndroidHostTest
```

21 tests. Covers the booking sync work, not a coverage target.

---

## On using AI

You asked for honesty here so here it is.

I used Deepseek quite a bit on the **UI**: Compose screens, cards, spacing, making things look less like a default Material demo. Brief was 4 hours, I probably did 6, and it still wasn't long. The assessment says functional UI is fine. I still wired all the navigation, state, and API calls myself and fixed plenty that looked wrong when I actually ran it against the mock.

I wrote the **backend-facing stuff** myself: repository, auth/refresh, manifest parsing, BookingStatusStore, ViewModels, date handling, errors, tests.

I also bounced ideas off it for Ktor auth setup and the sealed-class manifest approach. But I checked everything against the real API, not just whatever it suggested.

Things I said no to: a custom navigation framework, pulling in Koin for three screens, converting times to device timezone (docs say not to).

Happy to walk through auth, manifest mapping, or booking sync in an interview.

---

## What I'd do next

Even 6 hours wasn't enough for all of this. If I had another few on top of that, in order:

1. **Pull-to-refresh** on home and timetable. Biggest gap right now. External changes only show up if you reload.
2. **A few smoke tests** hitting the live mock on localhost. My tests use fakes.
3. **Persist tokens.** Keychain on iOS, encrypted prefs on Android. Failure handling is there, storage isn't.
4. **Actual images** from the `images/` folder instead of icon guesses.

Longer term (not a few-hours job): proper navigation library, offline cache, the rest.

---

## Running locally

Need JDK 17+, mock API on 8080, Android Studio or Xcode.

```bash
# parent folder
./start.command

# build
cd "Virgin Active"
./gradlew :androidApp:assembleDebug

# tests
./gradlew :shared:testAndroidHostTest
```

| Email | Password |
|---|---|
| `avid.runner@virginactive.mock` | `password123` |
| `competitive.swimmer@virginactive.mock` | `password123` |

Android emulator: `http://10.0.2.2:8080`. iOS simulator: `http://localhost:8080`.
