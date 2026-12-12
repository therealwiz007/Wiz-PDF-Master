# Measurements 2.1.0 (15) vs main 421b5aa (2.0.1 / 14)
Emulator wiz35 (API 35, x86_64 host running the arm64 app through translation), release builds, same method before and after. Not a real phone.

| Metric | Before (14) | After (15) | Notes |
|---|---|---|---|
| Idle CPU on Home (>=40 s, `top` 15 s window) | 5.3 % | 0.0 % | Paige settles to a still frame after 20 s; wakes on touch/events. Measured twice after (0.0 / 0.0). |
| Cold start `am start -W` median of 5 | 562 ms (521 562 554 565 584) | 552 ms (621 564 552 512 539) | Within noise. Library load + Library init moved off the main thread. |
| Download per device, arm64 (re-deflated) | 20.36 MB | 20.53 MB | +0.17 MB: 18 sounds (92 KB), wiz-update/review, new strings, new code. |
| Download per device, armeabi-v7a | 18.29 MB (stored) | 18.00 MB (re-deflated) | different measure, see size.py |
| Install size, arm64 | ~56.6 MB (libs extracted) | ~42.4 MB (libs mmapped from the APK) | `useLegacyPackaging=false`; OpenCV loads from `base.apk!/lib/arm64-v8a` (logcat), `lib/` dir empty. Local universal APK grows to 66.3 MB (stored libs); AAB 37.17 -> 37.46 MB. |
| Unit tests | 182 | 241 (0 failed) | new: Sampling, WizLinks, FeelPolicy, TargetSearch, Backup, update (Java) |

## Edge-to-edge (release dex, `e2e.py`)
Callers of `setStatusBarColor`, `setNavigationBarColor`, `layoutInDisplayCutoutMode`: 2 + 2 + 2 before -> **0** after; no `androidx.activity.EdgeToEdge*` class. Remaining, all non-deprecated-colour or library-internal: `setDecorFitsSystemWindows` x1 (our `WizEdgeToEdge`, the call the plan allows via WindowCompat), `setSystemUiVisibility` x6 (androidx.core insets controller, ML Kit barcode `Z2.j5`, Play core `PlayCoreDialogWrapperActivity`). See `edge-to-edge.md`. Play's own edge-to-edge findings: NOT READ (needs a Play upload).

## R8 / AGP
AGP 8.9.1 ignores `android.r8.optimizedResourceShrinking` (size unchanged). Removed the two redundant ML Kit text keep rules (consumer rules cover them): release OCR smoke PASS (file named from OCR text "Invoice", text search 39 hits). AGP 9.1.1 + Gradle 9.3.1 + Kotlin 2.2.10 experiment: NOT DONE (optional, time). Plan for 2.2.0: try it on a branch (WizMockGPS and WizWatcher already build with it).

## largeHeap (removed)
Emulator heap limit 192 MB (576 MB with largeHeap). Without `largeHeap`, debug build: 34-page import (12 MP JPEGs) -> save with OCR (PASS, no OOM, Java heap peak 31 MB), 50-page import + save with OCR (PASS, heap 34 MB), compress 50 pages with target (PASS), merge of 3 PDFs = 133 pages (PASS, heap 45 MB). Release: compress of the 133-page PDF to 5 MB PASS. Decision: **removed**. Not tested: real camera capture of a long session on a 2-3 GB phone.

## Size items
- OpenCV is 9.1 MB of the arm64 download, ML Kit OCR 4.3 MB lib + 1.5 MB models: the bulk. 2.2.0 plan: unbundle ML Kit OCR via Play services model download, trim OpenCV modules.
- pdfbox CMaps (1.18 MB compressed) kept: needed to extract text from CJK PDFs. NOT DONE: removal.
- material-icons-extended replacement (79 icons): NOT DONE; R8 already strips unused icon classes in release, so the gain is not measurable (dex 3.20 -> 3.22 MB).
- Baseline profile: `baseline-prof.txt` keeps the wildcard rules (all app classes hot/startup) and now includes `com.wizlabs.update.**`; a measured profile needs Macrobenchmark on a device: NOT DONE.
