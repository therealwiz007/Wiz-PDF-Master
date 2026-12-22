# Measurements 2.2.0 (16) vs 2.1.0 (15) (same tree, release builds, AGP 8.9.1 offline)

| Metric | 2.1.0 (15) | 2.2.0 (16) | Notes |
|---|---|---|---|
| AAB | 37,462,968 B (35.7 MiB, 37.5 MB) | 28,266,447 B (26.96 MiB, 28.3 MB) | target <= 28 MB: PASS (-9.2 MB) |
| Download arm64 (re-deflated APK minus other ABI, same method as 2.1.0) | 20.53 MB | **15.31 MB** | target <= 16 MB: PASS (estimate; exact figure in Play Console after upload) |
| Download armeabi-v7a | 18.00 MB | 13.67 MB | |
| Universal release APK (libs stored) | 66.3 MB | 47.0 MB | |
| Unit tests | 241 | 241 (0 failed) | no engine changed |
| Cold start `am start -W` x5 (emulator, fresh install, no baseline profile compiled yet) | median 552 ms | 758 667 683 1016 702 (median 702) | fresh-install dexopt noise; not a regression claim, re-measure on phone |
| Debug symbols in AAB | n/a | none produced | `debugSymbolLevel=FULL` is set, but all native libs (OpenCV, ML Kit, c++_shared) are already stripped prebuilts, so there is nothing to upload |

## What was done
1. ML Kit Latin text recognition: `com.google.mlkit:text-recognition:16.0.1` (bundled: libmlkit_google_ocr_pipeline.so 11.1 MB arm64 / 6.8 MB v7a + models) -> `play-services-mlkit-text-recognition:19.0.1` (Google Play services; model fetched once by Play). Manifest `com.google.mlkit.vision.DEPENDENCIES = ocr` asks Play to fetch it right after install. API unchanged (`TextRecognizerOptions.DEFAULT_OPTIONS`), `Ocr.kt` only has comment edits.
2. OpenCV: already limited to arm64-v8a + armeabi-v7a in release (x86_64 debug only). The aar is the full prebuilt `libopencv_java4.so` (23 MB arm64): module trimming needs a custom OpenCV build, **not possible offline** -> NOT DONE (listed as debt).
3. Splits: AAB language/density/ABI splits are the AGP defaults (enabled); `resourceConfigurations` already lists the 12 locales; LocaleConfig generated. Dead assets/fonts: none found (one font `outfit.ttf`; pdfbox CMaps kept for CJK text extraction, see 2.1.0).

## Risk found (read this)
On the API 35 emulator the Play-services Latin model does **not** download (Play services there answers "Waiting for the text optional module to be downloaded"), so OCR success with the new artifact is **NOT TESTED**; only the failure path is proven: `Ocr.recognize` throws, every caller wraps it in `runCatching` (PdfBuilder, ExportOps, ViewerScreen), the scan is still saved as a PDF without the invisible text layer. Needs one check on a real phone with Play services before Production goes beyond 20 % (scan a page, search a word). One-line rollback: swap the gradle line back to `com.google.mlkit:text-recognition:16.0.1`.
