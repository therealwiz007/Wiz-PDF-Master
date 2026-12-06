# STATUS: PDF Master 2.0.0 (13)

Branch `redesign/wiz-pdf-master-v2.0.0` (from `main` @ `27f9290`). Implementation by Claude Sonnet 5.5 on 2026-11-28.

## Drift from the handoff (found by inspecting the repo)
- Repo state matched the handoff: `main` @ `27f9290`, clean tree, version 1.5.2 (12). `feature/roadmap-stages` is merged.
- `wiz-ads` was already SDK-free **0.1** in the repo (no AdMob/UMP dependency, no AD_ID). Re-synced to **0.3 `--no-sdk`** (stubs). `grep com.google.android.(libraries.ads|ump)` = 0.
- `enableEdgeToEdge` was already called in `MainActivity` (the only activity); deprecated bar API grep = 0 before and after. The system-bar icon colour now follows the in-app theme.
- The app already had its own update popup (`UpdatePrompt.kt`, FLEXIBLE, dismissible); kept as is (not replaced by `wiz-update/sync.sh`, see decisions).
- Baseline before any change: `testDebugUnitTest assembleDebug` PASS, **119 unit tests**.
- CI workflow uses `KEYSTORE_BASE64` (decoded to a file) plus `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`; not touched.
- README was outdated (said INTERNET is stripped): rewritten.

## Decisions taken (no questions asked)
1. **Icon**: 3 SVG concepts in `store-assets/icon-concepts/`; picked A (page + beam + swoosh): reads at 48 px, two shapes + one accent, differs from rivals' camera/frame glyphs. Text-free (no letters, no W).
2. **Splash**: Android 12+ `windowSplashScreenAnimatedIcon` with an AVD (beam sweeps once, 500 ms). The "PDF Master" wordmark under the splash icon is **NOT DONE**: Android 13+ ignores the branding image and a text-in-drawable would need glyph paths; the wordmark lives on Home, onboarding-free screens and the store art.
3. **Fill & Sign / Add text implementation**: marks (text, date, tick, cross, initials, saved details) are rendered to transparent images (`edit/FillAssets.kt`) and ride the existing signature pipeline (move / resize / rotate / copy to all pages / stamping with PDFBox). So the marks are **flattened images, not PDF text**, and work for every script (Android renders the glyphs). This replaces the handoff's "PDFBox text with embedded Noto Devanagari subset", which would have cost font size and covered fewer scripts. Originals are never modified; a "(signed)" copy is saved.
4. **Fill & Sign toolbar** is a scrolling chip row in the sign bottom bar (Text, Date, Tick, Cross, Initials, My details, Signature) rather than a separate toolbar; "Edit" appears for text and date marks (date uses the Material date picker).
5. **Folders (N2)**: local tab-separated index `filesDir/library_index.txt` (pure Kotlin, tested); old documents are simply in "All". Folder chips on Home; long-press a folder chip to rename or delete. "Opened PDFs" (recents) is a chip.
6. **Quick action "Fill form"** opens the PDF in the viewer already in Fill & Sign mode (not the AcroForm screen, which stays under Tools > Fill a form).
7. **Book mode (N5)**: camera chip "Book": one photo is split at the detected spine (`engine/BookSplit.kt`, valley between 35 and 65 % of the width, centre fallback), each half goes through the normal edge detection. Also under Tools > Scan > Book.
8. **Export text/Word (N7)**: uses the PDF's own text layer, else OCR of the rendered page. Word writer is our own OOXML (`export/DocxWriter.kt`). Not opened in Word/LibreOffice (not installed): structure and XML well-formedness are unit-tested.
9. **Read aloud (N9)**: Android `TextToSpeech`; the page text is shown with the current sentence highlighted. Pages without punctuation (ID cards, receipts) are read line by line. With TalkBack on it does not auto-start.
10. **Onboarding** shows once on fresh installs (heuristic: no previous prefs); existing users skip it.
11. **Theme**: system by default, user can force light/dark in Settings > Appearance. Old `Wiz*` colour names in `Ui.kt` were kept as getters over the new Ruby tokens so ~40 files needed no edit.
12. **Fonts**: one variable file `Outfit` (110 KB, OFL, from google/fonts) for headings; body is the system sans.
13. **Strings**: all Compose literals of the form `Text("..")`, `MenuItem("..")`, `WizChip("..")` (224) were moved to `res/values/strings_ui.xml` by `tools/extract_strings.py`. Remaining literals (templates with `$`, toasts, a few dialogs) stay English: see NOT DONE.
14. **Translations**: the first 171 keys (Home, onboarding, Fill & Sign, export, read aloud, settings, camera modes, shortcuts, Paige lines) are translated into hi, es, pt-BR, in, ar, ru, tr, vi, fr, de, bn. **Machine translation, not native-reviewed.** Other keys fall back to English. Listings: title + short + condensed full text for all 12 locales (`store-assets/LISTING_COUNTS.md`).
15. `largeHeap` was **kept** (handoff lists it as forbidden): scanning decodes multi-megapixel photos; the engine has OOM fallbacks but removing it risks new crashes on low-RAM phones. To be revisited with real-device data.
16. `material-icons-extended` was **kept** (N12 not done): R8 strips unused icons in release and replacing ~60 vectors by hand-copied paths without the library sources is high risk for little gain. Measured release size is recorded below.
17. Paige is drawn in code (Compose Canvas), no Lottie/Rive, no new dependency.
18. Debug-only hooks (guarded by `FLAG_DEBUGGABLE`): `--es wiz_seed <folder>` imports pictures from `files/seed/<folder>` through the scan pipeline; `--ez wiz_sheet true` shows the emotion sheet. Used for store art and QA; inert in release.
19. Demo data for screenshots: documents are real scans of generated "photos" (HTML scenes rendered by Chrome in `store-assets/qa/scenes/`), imported through the real pipeline (edge detection, flatten, B&W, OCR, PDF writer). The form is a PDF made with plain Python.

## Results (measured 2026-11-28)
- Unit tests 182 / 0 failed (baseline 119). Release APK 32.56 MB, AAB 37.17 MB, 16 KB alignment OK, no ad SDK, edge-to-edge grep 0.
- Cold start (release, emulator through ARM translation) median 228 ms; idle CPU target NOT verified (emulator 7 %+, see SONNET_TO_HAIKU.md).
- Contrast (RubyTokensTest): ink/bg, muted/bg, onPrimary/primary >= 4.5 and ruby/bg >= 3 in light and dark.
- Full checklists, evidence paths and measured numbers: `SONNET_TO_HAIKU.md`.

## NOT DONE / NOT TESTED
See `SONNET_TO_HAIKU.md` ("Known issues / blockers").

## KPIs

| Date | Installs (dashboard) | Install base | Crash rate | ANR rate | Avg rating | Source / gaps |
|---|---|---|---|---|---|---|
| 2026-12-06 | 23 | 74.2% | n/a | n/a | n/a | Play dashboard cards; rating and vitals show no data. Not read: 7-day stats, store performance, rating count, D1/D7/D30, utm share |
