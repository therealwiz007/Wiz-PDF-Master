# SONNET_TO_HAIKU: Wiz PDF Master 2.1.0 (15)

Branch `feat/pdf-master-2.1.0` (from main 421b5aa), pushed; use the branch tip. Build: `testDebugUnitTest assembleRelease bundleRelease` green, **241 tests, 0 failed** (baseline 182). Local release APK/AAB are **debug-signed: never upload them**; the signed AAB comes from CI.

## What is in 2.1.0
Edge-to-edge helper (no deprecated bar APIs) · Paige idle settle (0.0 % idle CPU) · async library load + skeleton · sampled decodes + render cap · `largeHeap` removed · OpenCV loaded from the APK (`useLegacyPackaging=false`) · wiz-update 1.3 card + Play in-app review gate · Rate + Send feedback rows · Paige sound pack + haptics (Sounds / Vibration / Show mascot switches) · compress to target size (1/2/5 MB chips, <=6 passes) · back up / restore ZIP (no permission) · share line + referrer link (switch, ON) · More Wiz apps rows · 231 strings x 11 locales · changelogs/15.txt (12 locales) · privacy policy updated.
Permissions unchanged: CAMERA, VIBRATE, INTERNET, ACCESS_NETWORK_STATE. Ads stub OFF, no ad SDK.

## Numbers (emulator API 35, release; `store-assets/evidence/measurements-2.1.0.md`)
- Edge-to-edge dex callers: 6 -> 0 (setStatusBarColor, setNavigationBarColor, cutout). Left: setDecorFitsSystemWindows x1 (ours, via WindowCompat), setSystemUiVisibility x6 (androidx.core, ML Kit barcode, Play core).
- Idle CPU 5.3 % -> 0.0 %. Cold start median of 5: 562 -> 552 ms. Download arm64 20.36 -> 20.53 MB. Install ~56.6 -> ~42.4 MB. AAB 37.17 -> 37.46 MB (>10 MB: split upload).
- largeHeap removed after: 34-page import + save with OCR, 50-page save with OCR, compress, 133-page merge, all without OOM on a 192 MB heap.

## Known issues / NOT DONE / NOT TESTED
- NOT TESTED on a phone: sounds audible, haptic feel, camera long sessions on low-RAM phones, API < 35 bar icons, API 36 shots, TalkBack, tablet, review prompt (FakeReviewManager), dark update card, restart bar.
- NOT DONE: AGP 9.1.1 experiment (optional), measured baseline profile, material-icons-extended replacement, pdfbox CMap removal (kept for CJK), emotion sheet + 10 s recording, premium-bar rows (not picked).
- Update card string "Smoother and faster" comes from the shared wiz-update master: Opus to reword.
- Many Compose literals outside `strings_ui.xml` are still English (e.g. several Settings headers).
- Play edge-to-edge findings can only be read after upload (Haiku step 8b of the old prompt, see HAIKU_COPY_PASTE_PROMPT.md).
- The debug-seed hook race: starting the seed import twice deletes pages of the first run (debug only, not in release).

## Evidence
`store-assets/evidence/*`, `store-assets/qa/2026-12-12/` (0.5 scale shots: Home light/dark, gesture + 3-button nav, keyboard, Settings, backup + restore pickers, compress target chip/progress/result/unreachable, update card, hi, ar RTL, font 2.0, mascot off), `store-assets/POLICY_CHECK.md`, `store-assets/PRE_PUBLISH_CHECK.md`.
