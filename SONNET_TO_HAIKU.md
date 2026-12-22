# SONNET_TO_HAIKU: Wiz PDF Master 2.2.0 (16)

Branch `feat/pdfmaster-2.2.0` (base `aso/keyword-round-2026-12-20` @ ea79641, which is `main` 4f589ff + fastlane en-US/hi-IN ASO text only). Use the pushed tip (`git rev-parse origin/feat/pdfmaster-2.2.0`). Merge `--no-ff` into main (brings the ASO text too).

## Changes
- Latin OCR: bundled ML Kit -> `play-services-mlkit-text-recognition:19.0.1` (+ manifest `DEPENDENCIES=ocr`). AAB 37.46 -> 28.27 MB, arm64 download ~20.5 -> ~15.3 MB (estimate).
- Compress > Exact size: chips 100 / 200 / 500 KB and 1 / 2 / 5 MB.
- `reportFullyDrawn()` on Home once the library is loaded; baseline-prof.txt extended; `ndk.debugSymbolLevel=FULL` (AAB contains no symbols: nothing to upload).
- Debug-only scan golden set (`app/src/debug`), changelogs/16.txt x12, README, STATUS, LISTING_COUNTS, evidence in `store-assets/evidence/*-2.2.0.md`.
- Not changed: screenshots, icon, feature graphic, permissions (CAMERA, VIBRATE, INTERNET, ACCESS_NETWORK_STATE), privacy policy, Data safety.

## Facts
applicationId com.wizlabs.pdfmaster · 2.2.0 (16) · minSdk 26 / target 36 / compile 36 · signing: CI secrets KEYSTORE_BASE64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD (local release is debug-signed, never upload it; verify CI AAB signer CN=Wiz Labs, versionCode 16).
Build: `gradle --offline --no-daemon :app:testDebugUnitTest :app:assembleDebug :app:bundleRelease :app:assembleRelease` PASS. Tests 241/241. AAB 28,266,447 B (>10 MB: split/join upload). Release APK 47.0 MB.
Emulator (API 35): versions logged each install; golden set 5/5 PASS; release cold start 5x no crash.

## Known issues / NOT TESTED / NOT DONE
- **OCR with the Play-services Latin model not proven**: the emulator's Play services would not download it ("Waiting for the text optional module"). Callers swallow the failure (scan saved without text layer). Before >20 % rollout someone with a real phone must scan a page and search a word. Rollback: gradle line back to `com.google.mlkit:text-recognition:16.0.1`.
- NOT TESTED: chip rows visually, API 26, tablet, font 2.0, RTL, real-phone cold start (emulator fresh-install 667-1016 ms vs 552 ms in 2.1.0, dexopt noise).
- NOT DONE: OpenCV module trimming (custom build impossible offline), AGP 9/R8 upgrade, native symbols (none exist), translated What's new.
- Listing says "works offline": still true except the OCR text layer needs the Play model once (fetched after install). Opus may soften wording.

## Release instructions
Production: new release `16 (2.2.0)`, staged 20 % then 100 % after 3 clean days (15 is live). Notes: changelogs/16.txt per locale. Listing text: push en-US + hi-IN fastlane text from this branch only if not already live; no graphic changes. Declarations unchanged. Decisions: STATUS.md.
