# Validation

Baseline: upstream commit c029306 (Lumen 2.1.1).

- ROM formats: 22 targeted scanner/emulator selection tests passed. The user confirmed the second APK finds the missing N64 7z and 3DS ZCCI games on an Odin 3. Exhaustive playback across every core/format was not tested.
- Full core unit suite: 590 tests passed, no failures or errors.
- Video: 15 targeted tests passed across TrailerSurfaceTest, TrailerBackendTest, and TrailerPlayerMemoryTest. They exercise direct-video sizing, embedded WebView layout and resize, responsive embed HTML without cropping transforms, backend routing, and lifecycle cleanup. They do not execute real YouTube playback in Robolectric.
- Debug APK and Android lint: passed. Lint has warnings but no errors; see app/build/reports/lint-results-debug.html.
- The required full command was attempted: ./gradlew testDebugUnitTest :app:assembleDebug :app:lintDebug. The app suite reported 12 failures in Quick Panel/Quick Panel End across six screen sizes; the long run was stopped rather than treating it as a pass.
- One failure was reproduced independently with :app:testDebugUnitTest --tests '*ScreenSweep1080pTest.quickPanel' in an untouched git archive of upstream c029306, without ROM changes, video changes, fork branding, or new tests. Error: '1920x1080 quick-panel: not shown whole: [Do Not Disturb, Screenshot]'. This establishes a baseline failure; it does not establish that every remaining full-suite test passes.
- Signature, package, label, and version are verified for the test APK before handing it over.

Video device checks still needed: a console YouTube preview with recognizable edges, a 16:9 Steam trailer, Art Book and Spotlight's growing card, mute/unmute, and returning from a game. Letterboxing is expected when aspect ratios differ. Check that YouTube's responsive iframe remains centered and visible while the card resizes. Overlays may be visible now that the intentional zoom has been removed.

Visibility is a feature proposal only; no visibility implementation or device result is claimed.

## Platform membership optimization (fork.4)

- The 600-ROM membership test failed before the fix: expected 600 reads after warm-up and repeated queries, observed 540,900.
- With indexed membership it passes at 600 total stored-ID reads.
- GameCollectionsTest (12), AutoPlatformsTest (5), SteamCopiesTest (3), and HomeFilterFocusTest (72) passed: 92 tests, zero failures.
- Debug APK build and lint passed. The signing certificate, package, launcher label, and version are verified on the handed-over APK.
- Odin frame-time measurements and remaining tile-navigation stutter are not yet assessed. Full-suite validation was not repeated; the baseline Quick Panel failure above remains outstanding.

## Combined check before local commits

All three implementation changes were checked together: 22 core tests and 107
app tests passed (129 total), plus debug APK build and lint. The source-only
changes since the earlier checks removed unused constants from the responsive
YouTube layout. No new full-suite success is claimed; the baseline failures
above remain documented.
