# Haiku release report: Wiz PDF Master 2.1.0 (15), 2026-12-12

## Result
- Merged `feat/pdf-master-2.1.0` (tip 642d86b) into main with --no-ff: **4f589ff**, pushed.
- CI "Wiz PDF Master - Production APK and AAB" run 48988329791: success.
- Play Console: release **15 (2.1.0)** created on Production, staged roll-out **20 %**, all targeted countries. Saved, then sent for review once. Publishing overview shows "Changes in review: 15 (2.1.0) | Start staged rollout at 20%". Status: in review (not live).
- Store contact email changed to valvetecho77@gmail.com (saved and published 2026-12-12).

## Tests and build
- `gradle --offline :app:testDebugUnitTest`: 241 tests, 0 failures, 0 errors.
- `gradle --offline :app:assembleRelease`: BUILD SUCCESSFUL (local build is debug-signed; not uploaded).
- Release dex (local build): setStatusBarColor, setNavigationBarColor, SYSTEM_UI_FLAG_, FLAG_TRANSLUCENT_, cutout short edges, EdgeToEdge = 0. setDecorFitsSystemWindows = 1 (our WindowCompat call in WizEdgeToEdge.kt; accepted by Opus).

## Signer and AAB
- CI AAB `Wiz PDF Master (2.1.0).aab`: 37,462,089 bytes, SHA-256 905dfc476cf198ee9bd87c688318e7a76ec4d5d22e506608a21470ad32f168a8.
- jarsigner: X.509 CN=Wiz Labs, jar verified. CI APK (same run): versionCode 15, versionName 2.1.0, minSdk 26, targetSdk 36.
- Upload: split into 5 parts (4 x 9,000,000 bytes + 1,462,089), uploaded one per call, joined in page; joined SHA-256 matched.
- Play parsed the bundle: version 15 (2.1.0), target SDK 36, API 26+.

## Recommendations for release 15 (verbatim, Release dashboard, after send)
- "1 action recommended": "Improve your app's memory and performance with R8 optimization"
- Body: "Your R8 configuration could be causing higher memory usage and lower performance. Address the following to improve your app's optimization:" / "Upgrade your Android Gradle plugin to version 9.0 or higher"
- Edge-to-edge items: **none shown** at this point. Pilot result: no edge-to-edge recommendation for release 15 so far. Re-check after review.
- Release warning (Preview step, verbatim): "This App Bundle contains native code, and you've not uploaded debug symbols. We recommend you upload a symbol file to make your crashes and ANRs easier to analyze and debug."

## Release notes
- Release name: 15 (2.1.0). Notes for 12 locales from fastlane changelogs/15.txt: en-US, de-DE, es-419, fr-FR, id, pt-BR, tr-TR, vi, ar, bn-BD, hi-IN, ru-RU.

## Open items
- Production stays at 20 % until review passes. Move to 100 % only after 3 clean days with no new crash/ANR spike (PLAN 13.1).
- R8 / AGP 9.0 recommendation and debug symbols warning go to the 2.2.0 backlog (accepted debt in OPUS_REVIEW.md).
- Edge-to-edge pilot: no item shown yet; re-check after review.
- `blazewizofficial` still appears in docs HAIKU_COPY_PASTE_PROMPT.md and store-assets/PRE_PUBLISH_CHECK.md (not in app code or privacy policy).
