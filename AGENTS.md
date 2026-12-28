# AGENTS.md — atrium

Native Android app (Kotlin + Jetpack Compose): an Android tablet (e.g. Pixel Tablet in its dock)
becomes a smart-home display + native screensaver (DreamsService). Direct
Immich v3/v4 API via API key — no WebView, no middleware, no Docker.

## Language & communication

- Answers and docs in **English**, code/APIs/terms in English.
- Conventional Commits (`feat:`, `fix:`, `chore:`, `perf:`, `ci:`, …).
- Commit and push after every finished task — no uncommitted work left behind.
- Structure code **by domain**, not by technology.
- Comments only when not self-explanatory — no code narration.
- Questions/decisions via the `question` tool, never as prose.

## Tech stack (pinned, see `gradle/libs.versions.toml`)

Kotlin 2.4.21 · AGP 9.5.3 (built-in Kotlin, no kotlin-android plugin; compileSdk 37.2/targetSdk 36,
minSdk 28, JVM 17) · Compose BOM 2026.11.01 (Material 3 **1.5 = Expressive**, responsive UI via
WindowSizeClass) · Hilt 2.60.1 (KSP 2.3.14) · Ktor 3.6.2 + kotlinx.serialization 1.13.0 ·
Coil 3.6.3 · Media3 1.11.1 · CameraX 1.7.0 + ML Kit Barcode + ZXing · DataStore 1.3.0 +
EncryptedSharedPreferences (Keystore) · LeakCanary (debug) · Open-Meteo (weather, keyless).
Gradle 9.9.3 (wrapper).

## Architecture

Clean Architecture + UDF. Dependency rule: `feature/*` depends only on `domain` +
`core/*` (exception: media factories in `core:media`).

```
app/            AtriumApp (Hilt), MainActivity (config gate, deep link atrium://setup)
core/common     Dispatchers, Logger, DeepLinkBus
core/model      ServerConfig, MediaAsset, FaceBox, Album/Person, AppSettings, …
core/network    Ktor/OkHttp base, LAN discovery (port 2283, GET /api/server/version), ServerProbe (validateToken)
core/datastore  SecureStore (EncryptedSharedPreferences), SettingsStore (DataStore)
core/designsystem  M3 theme
core/ui         SmartCrop (pure geometry + tests)
core/input      DisplayInput (touch now, D-Pad/Android TV later)
core/media      ImmichMediaFactory: Coil ImageLoader + Media3 DataSource with x-api-key (Immich host only), caches capped for 24/7
domain          Repository interfaces (SecureConfigRepository, AppSettingsRepository, ImmichRepository)
data/immich     generated API client (src/generated, from official spec) + ImmichRepositoryImpl + Mapper
data/weather    Open-Meteo client (device location, keyless)
data/calendar   Android calendar provider behind READ_CALENDAR: Google, local and CalDAV (sync adapter)
data/settings   Repository implementations
data/immich/codegen  own Gradle 9 build: Immich spec → Kotlin/Ktor client (see codegen/README.md)
feature/settings  Setup (LAN scan, fields, QR scan, deep link, validateToken) + Settings (M3 Expressive, rail on tablets)
feature/player  PlayerViewModel (UDF), AssetFeed, PlayerScreen, Overlays, gestures via DisplayInput
feature/dream   DreamsService host (same player as app mode)
```

## Established decisions

- HTTP: **Ktor 3** everywhere. DI: **Hilt**.
- Immich client: **codegen from the official OpenAPI spec** (Litote plugin, Gradle 9 in `codegen/`),
  pinned to Immich **v4.0.0** (commit `codegen/SPEC_PIN.txt`), slim `allowedPaths`,
  **v3.x and v4.x compatible**. Regenerate with `codegen/generate.sh`: it clears the generated
  tree, runs the generator and gives `AlbumResponseDto.isPinned` a `false` default (v3.x servers
  omit it; v4 dropped `albums`/`facets` from search responses, which v3.x extras are ignored
  via `ignoreUnknownKeys`). See `codegen/README.md`.
- **Android TV later** (after stable tablet); `core:input` + size classes stay TV-compatible.
- Immich **v3+ is enforced at setup** (v3.x and v4.x are supported): `ServerProbe` parses `/api/server/version` (v3 major/minor/patch
  or the legacy v2 string) and fails with `AppError.UnsupportedServer` before token validation.
- Backup/restore: `atrium_secure.xml` is excluded from cloud backup and device transfer (both backup
  APIs). `SecureStore` catches an unreadable file/key, deletes prefs and the Keystore alias, and
  starts unconfigured instead of crashing; config writes commit synchronously.
- App mode adds `FLAG_KEEP_SCREEN_ON` while the activity is foreground. The dream keeps its own
  night/screen-off behavior. A video whose ExoPlayer position does not advance for 45 s is skipped
  by `VideoStallWatchdog` (paused while night mode), so one stream cannot hang a 24/7 run.
- Video: **play to end, then next asset** (muted), auto-loop only configurable.
- Slideshow pool: `AppSettings.poolMix` defaults to `RANDOM` (random only); the settings UI exposes
  two values: *Prefer recent photos* on = `BALANCED` (1/3 recent + 2/3 random per page), off =
  `RANDOM`. `RECENT` stays in the enum for the engine but is not reachable; stored `RECENT` reads as
  `BALANCED`, absent key as `RANDOM`. Sampling uses Immich `/search/random` (`asset.read`, v3.2+)
  with the endpoint max of 1000 (`RANDOM_BATCH_SIZE`) once per deck, locally shuffled and filtered
  against `seen`/history; if it fails, the feed falls back to the recent pool. Pages of ~100 images
  are loaded on demand 20 slides before the end. The recent share is fetched as shuffled blocks of
  `RECENT_BUFFER_SIZE` (300), so a burst of new photos spreads over several pages instead of
  filling the first one.
- Show history: the last `SHOW_HISTORY_SIZE` (5000, ~42 h at 30 s) shown asset ids live in
  `ShowHistoryRepository` (SharedPreferences) and are skipped by every new session, so a session
  resumes behind what was already on screen instead of restarting at the newest photos. When the
  window covers the whole visible pool (timeline exhausted or random batch complete), the feed
  re-scans once without history (otherwise a small library would starve). Sessions also shuffle the
  memory pool and skip remembered memories. Random pages that only return seen assets end the
  session (`randomExhausted`) instead of letting the deck circle forever. The player keeps the deck
  at `MAX_ASSETS` as a sliding window (old slides drop from the front), so a large library is walked
  through, not truncated at the newest 2000.
- Mix model: `VideoMix` (off, 1-in-100/50/20/10/4, only) replaces the old boolean+percent, and
  `MemoryCadence` (off, 30/60/120/240 min) replaces the memory percent. Defaults for fresh
  installs: 30 s photos, `ONE_IN_50`, `EVERY_60`, `RANDOM`. The video planner carries the fractional rate
  across pages and inserts one video per random gap, so >50 % no longer breaks and no two videos
  are adjacent. Memories arrive as contiguous blocks of `MEMORY_BLOCK_SIZE` (3), starting after
  the first slide; the slide cadence is derived from the display interval, so the wall-clock gap
  is approximate once videos stretch the timeline. The deck is finite per session.
- Setup: LAN auto-discovery → manual fields → QR (`atrium://setup?server=…&key=…` or JSON);
  key goes into EncryptedSharedPreferences right after `validateToken`, never logged.
- API key scopes: `asset.read`, `asset.view`, `asset.download`, `album.read`, `person.read`, `memory.read` (+ optional `tag.read`, `asset.statistics`).
- Face boxes: `/faces` → `AssetFaceResponseDto`, normalized to 0..1 (smart crop).
- Memories: `searchMemories(type = ON_THIS_DAY)`, badge "N years ago"; shown as blocks, see above.
- Features individually toggleable in Settings: Ken Burns, crossfade, clock, photo info
  (place & date, people, camera, description, each independent), memory badge, recent badge
  (default off), weather, calendar card, burn-in.
- Presets `Calm / Balanced / Lively` set only interval, video mix and memory cadence; sources,
  exclusions and night stay untouched.
- Settings IA: six cards (`What plays`, `Timing & motion`, `Screensaver & night`, `Overlays`,
  `Appearance`, `Server`); phone order as listed, tablet splits into those two columns. Sub-pages are
  `Source`, `Exclusions`, `Mix`, `Calendar` (single level, `SettingsStep`). Shared picker UI lives in
  `PickerComponents.kt`, cards in `SettingsSections.kt`. The Mix card detail is a cadence sentence
  ("Photos 30 s · video ≈ every 25 min · memories ≈ hourly"), never percentages.
- Pool exclusions live on one page: year cutoff, minimum rating, excluded albums/people/tags.
  Include source and exclusions are independent (query ANDs them); `collapseSources()` applies to
  includes only. `MediaExclusions`/`AppSettings.exclusions` is the single read view; exclusion
  toggles never touch include fields. `sourceFullyExcluded()` drives the warning, it is never
  auto-fixed. Exclusions map to Immich `IdsFilter(any, none)` + `NumberFilterNullable(gte)`;
  memories have no album/tag/person membership, so only rating is filtered client-side (unrated
  counts as hidden once a minimum is set).
- Library stats are optional: `/assets/statistics` (total/images/videos, timeline, not trashed) plus
  `/search/statistics` with the current `MediaFilter` for the pool count. Both need
  `asset.statistics`; a missing scope hides the numbers silently, it is never an error state.
  Album/person/tag counts come from the already-loaded settings catalogs, so they need no extra scope.
- Photo detail overlays request data only when needed: `withExif` for place/date, camera,
  description and rating; `withPeople` only for the people line. Compact surfaces (phone, duo cells)
  show location, date and at most one extra line. `PhotoInfo` keeps every detail line
  independently switchable; place & date is the minimal useful stage.
- Sleep window: `isSleepMinute` (start inclusive, end exclusive, overnight wraps).
  `sleepWindowActive` is false when the toggle is on but start == end; the settings UI shows the
  duration and an inline warning instead of silently correcting it. The player ticks it every 15 s;
  while sleeping it renders black + `NightClock`, pauses images and videos, and the dream counts
  sleeping as night. The window always shows the clock; ambient light only scales the clock
  brightness (`nightBrightness`, 0.02–0.25 panel level, log ramp with smoothing). Outside the window
  the "Dim when dark" toggle still needs confirmed darkness (≤5 lux for 30 s). Both the dream and
  the app player override the window brightness; the app restores it on leave. Tap wakes for 30 s
  via `sleepOverridden` (media resumes), then back to the clock. `NightClock` is sized from the
  window width (~1/3, 48–210 dp, font scale ignored). The dream passes `sleepOverlay = false` and
  draws its own clock. Burn-in (`burnInDrift`) is compositor-only on the overlay clusters and the
  sleep/dream clock — never on the media stage.
- Screen off at night (`screenOffWhenDark`, default off): in the dream the night state (darkness or
  the sleep window) fades to black instantly and then calls `DreamService.finish()`; DreamManager
  then lets the device sleep, so the panel really switches off. The system starts the dream again at
  the next idle timeout, and a tap wakes to the lock screen instead of the 30 s wake. The app player
  is unaffected — no public API turns the panel off from an Activity.
- Media scope: one source group at a time — `Whole library`, `Favorites`, any number of albums, people or
  tags. Groups are exclusive (picking an album drops people/tags/favorites), entries within a group are
  OR-ed. The picker shows the group as a single-choice list and only the active group's checkbox entries. Plus an optional year cutoff, all narrowing the same query. Legacy cross-group selections collapse
  to one group on read (`AppSettings.collapseSources`). Memories and videos are mixed into the pool
  by the mix model above; defaults live in `AppSettings`.
- Album mode is transient and lives only in `PlayerViewModel` — no settings key. The album icon beside
  the settings icon opens a full-screen grid filled from `albums()` (cover from `albumThumbnailAssetId`,
  newest album first via `Album.latestAssetAt` from Immich `endDate`). Picking an album plays every
  asset of it oldest first (`AssetQuery.order = OLDEST_FIRST`, `AssetFeed.albumSession`): no video mix,
  no memory blocks, no show history and no source/year/rating filter. When the album reaches its
  end it hands back to the parked main feed instead of looping. Back restores the parked main
  feed position from the in-memory snapshot; the sleep window closes the grid.
- Weather always uses the **device location** (`ACCESS_FINE_LOCATION`/`ACCESS_COARSE_LOCATION` in
  `data:location` manifest). Runtime permission is requested when the Weather toggle is switched on
  (rationale on repeat denial, app-settings link on "don't ask again") — never at app start.
- Calendar events come **only from the Android calendar provider** (`READ_CALENDAR`, requested when the
  toggle is switched on, same rationale flow). That covers Google, local and CalDAV calendars (DAVx5)
  in one path — no OAuth, no ICS, no own RRULE engine, and the provider expands recurrences. Cancelled
  and self-declined instances are filtered in the query; `Instances` needs a begin/end path, so the
  player asks for a 24 h window every 15 min (like weather) and the card re-derives its stack from a
  local 30 s tick. Empty `calendarIds` means all visible calendars; a missing permission yields an
  empty list, never an error. The card is a light translucent photo overlay with dark type (the
  white/black photo-overlay exception, still outside the color scheme) in the top right, hidden in
  duo cells and absent when nothing is upcoming.
  It shows one open card at a time with date, time and title; up to 5 events (`calendarMaxEvents`
  1..5) from the next 24 hours sit behind it as stylized stacked cards peeking above, and a vertical
  swipe moves through the stack in a wrap-around cycle, so all selected cards stay stacked
  behind the open one. The stack auto-advances once per hour. Running timed events or ones
  starting within 6 hours lead the stack and are the only rows that rotate automatically
  until they end; all-day and later rows stay in the stack and remain swipeable. Swiping the
  whole stack to the right dismisses it for 2 hours (`CALENDAR_HIDE_MS`) before it returns.
  Multi-day all-day events show their remaining end day
  ("Until Thu") or a future range instead of a past start day. On Compact it drops below the
  top badge row to avoid overlap.
- UI: Material 3 Expressive. One `TopAppBar` (back + logo + title) on every width, no navigation rail —
  settings has no sibling destinations, back is an action, not a destination.
  Tablet (expanded): section cards in two columns (max 1200 dp); phone: single column (max 840 dp).
- 24/7: Coil memory cache 10 % heap, disk 512 MB, one ExoPlayer instance, state holds only IDs/URLs;
  video stall watchdog; `scripts/soak.sh` runs up to 8 h on a device sampling PSS, frames and fatals.
- Settings keys added with the exclusions/night work: `excluded_album_ids`, `excluded_person_ids`,
  `excluded_tag_ids`, `min_rating` (absent = off, 1..5), `sleep_window_enabled`, `sleep_start_minute`
  (1320), `sleep_end_minute` (420), `screen_off_when_dark` (false), `burn_in_protection` (true). Mix work adds `video_mix`,
  `memory_cadence_minutes`, `photo_place_date`, `photo_people`, `photo_camera`,
  `photo_description`; the old `show_videos`, `video_share_percent`, `memory_share_percent`,
  `show_exif`, `show_people`, `show_camera`, `show_description` keys are read-only migration input,
  same as the short-lived `photo_info` enum key. Calendar work adds `calendar_enabled`, `calendar_ids`,
  `calendar_max_events`, `calendar_hide_titles`. Additive only, unknown keys ignored.

## Design system (M3 Expressive)

Material 3 **Expressive** is the default, not an option: `MaterialExpressiveTheme` with
`MotionScheme.expressive()` and the increased shape scale (extraLarge **32 dp**).
These rules are binding for new UI.

- **Theme entry point.** Only `AtriumTheme(darkTheme, dynamicColor)` from `core:designsystem`.
  No screen constructs a theme. `themeMode` (SYSTEM/DARK/LIGHT) is the single day/night switch
  and is applied in `MainActivity`; the dream service forces dark.
- **Color.** Brand palette (slate/cream/amber) is the default. Dynamic color is **opt-in**
  (`AppSettings.dynamicColor`, default off, Android 12+) and must fall back to the brand scheme.
  No `Color(0x…)` outside `AtriumTheme.kt`. No `surfaceVariant` — use `surfaceContainer*`.
  Photo overlays are the exception: white/black plus shadow is required for contrast on
  arbitrary images and must stay outside the color scheme.
- **Window background & first frame.** `values/colors.xml` and `values-night/colors.xml` are the
  system-based fallback for the splash. On top of that, `AppearanceHint` (`core:datastore`) mirrors
  `themeMode` into a synchronously readable SharedPreferences, so `MainActivity` can set the window
  background and seed the initial `AppSettings` *before* the first frame — otherwise a forced
  LIGHT/DARK choice flashes the system variant. `SettingsStore.update` is the only writer of that
  hint; `AtriumWindowBackground` must stay in sync with the two XML colors.
- **Window size class.** `LocalWindowWidthSizeClass` (`core:designsystem`, provided once by the host —
  `MainActivity` and `AtriumDream`) is the only breakpoint source; `widthSizeClassOf(configuration)`
  maps it. Never compare `screenWidthDp` yourself. `material3-adaptive` is deliberately not a
  dependency. Orientation/aspect decisions (portrait vs landscape window in the player) stay explicit.
- **Shapes.** No hardcoded `RoundedCornerShape`; use `MaterialTheme.shapes.*`. `MaterialShapes`
  and shape morphing are available if a screen benefits from them.
- **Typography.** Roles come from `MaterialTheme.typography`. Use the `*Emphasized` variants for
  hero and label text (wall clock, section titles, panel titles) — they carry the expressive
  weight and are what distinguishes the type from plain M3.
- **Left edges are optical.** A stack of type shares the *ink* edge, not the text box. The display
  digits of the wall clock carry a left bearing of ~4.5 % of their size; anything aligned under or
  beside them gets that bearing as a start inset (`ClockOverlay`'s `dateInset`). The EXIF block ends
  on the clock baseline via `exifBottomLift`, never on its own line box, and the weather follows the
  clock's reserved widest slot instead of the current time's width.
- **Icons beside text are centred, not baselined.** Leading icons in a metadata line use
  `Alignment.CenterVertically` in the line; no baseline padding and no measured descent. An icon is
  not type. Baseline alignment stays for text-to-text edges (clock, EXIF lift).
- **The small line above the clock follows the details, not the clock.** The date takes the EXIF
  font size (`dateSize`), so a pair layout — scenic clock, compact details — does not grow it.
- **Progress and loading.** `LoadingIndicator` for indeterminate loading, `LinearWavyProgressIndicator`
  for linear progress. Do not add a local composable named `LoadingIndicator` (it shadows M3).
- **ButtonGroup** is only for 3–5 equal-weight related actions. The M3 1.5 API builds items via
  `ButtonGroupScope.clickableItem` / `toggleableItem`, not arbitrary button composables, so an
  action pair of different weight stays a plain `Button` + `OutlinedButton` row.
- **Rows with a switch.** Whole row is the target: `toggleable(role = Role.Switch)` +
  `semantics(mergeDescendants = true)` + `heightIn(min = 48.dp)`, and the `Switch` gets
  `onCheckedChange = null`. Same rule for checkbox rows (`Role.Checkbox`).
- **Rich content is not a dialog.** QR display and QR scanner live in a `ModalBottomSheet`;
  `AlertDialog` is reserved for short critical decisions (disconnect, permission rationale).
- **Back.** `PredictiveBackHandler` inside the screen that owns the step (settings, picker pages);
  `android:enableOnBackInvokedCallback="true"` in the manifest. No second `BackHandler` in
  `MainActivity` competing with it.
- **Motion.** Task UI (setup/settings) uses the expressive motion scheme. The player keeps its
  explicit tween specs — a 24/7 wall display needs calm, compositor-only transitions.
- **Units.** Gesture thresholds and layout constants in `dp`, converted at the use site; never raw
  pixels.

## Development (NixOS)

```sh
direnv allow                  # devenv: JDK 21, Android SDK (.sdk/), patched aapt2
./gradlew :app:assembleDebug  # APK
scripts/test.sh               # unit tests
scripts/compile.sh            # fastest compile loop (~4 s)
scripts/watch.sh              # --continuous rebuild
scripts/dev.sh                # build + tests + adb install + launch app
```

- Never `--no-daemon` in the dev loop (warm daemon: ~2 s, cold ~36 s).
- `ORG_GRADLE_PROJECT_android.aapt2FromMavenOverride` is set automatically by devenv (NixOS aapt2 patch); not needed on regular Linux.
- CI: `.github/workflows/ci.yml` (JDK 21, SDK 36, `assembleDebug + testDebugUnitTest`, APK artifact).
- Release: `.github/workflows/release.yml`, started from Actions → *Release* → *Run workflow*
  (`bump` = auto/major/minor/patch, `publish` off = build only). `auto` reads the Conventional
  Commits since the last tag; the run resolves version + `versionCode`
  (`major*10000 + minor*100 + patch`), builds `assembleRelease`, commits the literals in
  `app/build.gradle.kts` and `fastlane/.../changelogs/<versionCode>.txt` as `chore(release): x.y.z`,
  keeping a hand-written changelog if that versionCode file already exists,
  tags that commit, publishes the release (`atrium-<version>.apk`) and updates the F-Droid repo.
  A pushed `v<x.y.z>` tag still works and skips the version commit.
- Versioning: SemVer `vMAJOR.MINOR.PATCH`, monotonic; the bump mapping and the commit
  format are in *Commits and versioning*. Never move or re-tag a published version.
  `versionCode` = `major*10000 + minor*100 + patch`, so minor and patch must stay ≤ two
  digits (`0..99`) and a new code must exceed every earlier one — Android and F-Droid
  refuse equal or lower codes.
- Release description: mandatory on every release. One headline sentence plus bullet points
  for the user-visible changes, in English, same style as previous releases. The workflow
  generates a summary grouped by commit type; polish it after the run, before announcing
  the release.
- Signing: both build types sign with a local keystore outside the repo
  (`~/.android/atrium-signing.keystore`, credentials in gitignored `keystore.properties` at repo root)
  so the signature stays stable across machines — required for in-place updates. Without
  `keystore.properties` both fall back to the debug key. Never commit the keystore or the properties.
  CI/release workflows write `keystore.properties` from repo secrets: `ATRIUM_KEYSTORE_BASE64`
  (keystore as base64), `ATRIUM_KEYSTORE_PASSWORD`, `ATRIUM_KEY_ALIAS`, `ATRIUM_KEY_PASSWORD`.
- Distribution: applicationId `io.github.neoscaler.atrium` (namespace stays `app.atrium`; component
  names therefore use the namespace, `adb` and intents the applicationId). The release workflow
  publishes every APK unchanged to the own F-Droid repo on the `gh-pages` branch
  (`https://neoscaler.github.io/atrium/repo`), so Obtainium, that repo and every later F-Droid
  listing share one signature. Repo index key lives in `~/.android/atrium-fdroid.keystore`
  (password in `~/.android/atrium-fdroid-credentials.txt`), CI secrets `FDIROID_KEYSTORE_BASE64`
  and `FDIROID_KEYSTORE_PASSWORD`. Never regenerate it: the repo fingerprint in the README
  depends on it. `versionCode` is derived from the tag (`0.12.0` → `1200`); the literals in
  `app/build.gradle.kts` are the fallback F-Droid reads. Builds must stay reproducible:
  `dependenciesInfo` stays off, and the release command keeps `-PversionName/-PversionCode`.
  Store metadata lives in `fastlane/metadata/android/en-US/`.
- Demo mode (debug only): `atrium://demo?interval=3&weather=1&exif=1` or button in setup —
  `FakeImmichRepository` serves sample photos from `app/src/debug/res/drawable-nodpi` as
  `android.resource://` URIs, no Immich/network. Headless screenshots (JVM, no emulator, Roborazzi):
  `./gradlew :app:recordRoborazziDebug` (PNGs in `app/src/test/screenshots/`, local only, gitignored;
  verify against locally recorded goldens with `:app:verifyRoborazziDebug`); screenshots run inside
  the normal `testDebugUnitTest`;
  emulator variant: `scripts/screenshot.sh [out-dir] [count]`.
  Player framing proof (no black bars, portrait screen never split):
  `./gradlew :app:testDebugUnitTest --tests "*PlayerFrameTest*"`
  — PNGs in `app/build/reports/player-frames/`, pixel assertions on the frame edges.

### Commits and versioning

The release workflow derives the next version and the release notes from the history,
so the commit format is a contract, not a preference:

- `<type>(<scope>): <summary>` — lowercase type and scope, imperative mood, no trailing
  period, subject ≤ 72 characters. Body separated by a blank line, wraps at 72.
- Types: `feat` (user-visible behaviour), `fix`, `perf`, `refactor`, `build`, `ci`,
  `docs`, `test`, `style`, `chore`. Anything else (or a free-form subject) lands in
  *Other* in the notes and counts as a patch.
- Version impact: `feat` → minor, `fix`/`perf`/`refactor`/`build`/`ci`/`docs`/`test`/
  `style`/`chore` → patch, breaking (`type!:` or `BREAKING CHANGE:` at the start of a
  body line) → major — also before `1.0`.
- Scope names the domain, not the layer: `player`, `dream`, `settings`, `weather`,
  `design`, `dist`, `release`, `deps`, `readme`, `codegen`, …
- Release notes group by type: *Features* (`feat`), *Fixes* (`fix`), *Performance*
  (`perf`), *Maintenance* (all other known types), *Other* (no prefix). Merges and
  `chore(release):` are filtered.
- `chore(release): x.y.z` belongs to the workflow; never write it by hand.

### Feedback loop budget

- Verify with `scripts/compile.sh`, then `scripts/test.sh`. `assembleDebug` only when an APK is needed.
- No local `assembleRelease` / `minifyReleaseWithR8` unless release packaging is the task — CI does it.
- Long builds run in the background; do not block a step on them.
- Max one CI status check per task. No `sleep` polling loops; use `gh run watch <id> --exit-status` once.
- Do not edit this file mid-session (invalidates the prompt cache); finish the task, then update it.

## Phase status

0 ✅ Foundation · 1 ✅ Setup/Security (LAN scan, QR, deep link, Keystore) · 2 ✅ Immich data layer
(codegen, repository, mapper, tests) · 3 ✅ Player UDF + Settings UI · 4 ✅ Layout polish ·
5 ✅ DreamsService · 6 ✅ Weather + QR config sharing · 7 ✅ 24/7 hardening (stall watchdog, soak script,
backup rules, v3 gate, device smoke tests) · 8 ⏳ Android TV target

## Test status

254 JVM/Robolectric unit tests green (41 test classes, includes screenshot goldens).
4 on-device smoke tests in `app/src/androidTest` (Keystore round trip + missing-key recovery,
app-mode keep-awake, calendar provider query), run in CI on an API 36 emulator.
24/7 validation: `scripts/soak.sh` (8 h demo run, PSS/frame/fatal sampling).
