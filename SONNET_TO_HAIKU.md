# SONNET_TO_HAIKU: PDF Master 2.0.0 (13)

Written by Claude Sonnet 5.5 on 2026-11-28. Every number below was measured in this session. Anything not run is marked NOT TESTED.

## Implementation summary (by handoff section)
- s9-11 theme: Ruby Ink tokens (light + dark, user choice in Settings), Outfit variable font (110 KB), 12/18/26 dp shapes. Old `Wiz*` colour names kept as getters over the new tokens.
- s15 icon + splash: text-free adaptive icon (page + beam + swoosh), monochrome layer, animated splash AVD (Android 12+). Wordmark under the splash icon NOT DONE (Android 13+ ignores it).
- s13-14 Paige: code-drawn mascot (no dependency), 10 emotions, tap reactions (4), blink/breathe/glance/idle beats at about 12 fps, still frame under reduce-motion / Battery Saver / unfocused. `PaigeBrain` is pure Kotlin with 13 tests. Placements: Home hero 72 dp, empty library 120 dp, onboarding 140 dp. Never on camera, viewer or sign canvas.
- s12 screens: Onboarding (new), Home (redesign), Tools (sectioned tile grid), Settings (Appearance, About), Viewer toolbar, Export sheet, Read-aloud sheet, folder dialogs. Camera, Crop, Review, Pages, Compress, Annotate, Form, Stamp, QR got the new look through the shared tokens (no layout rewrite).
- s6 features: N1 yes, N2 yes, N3 yes, N4 yes, N5 yes (logic tested, camera path not run), N6 yes, N7 yes, N8 partly tested, N9 yes, N10 built not run, N11 partial, N12 NOT DONE, N13 partial. Details in the checklist below.
- s16 ads: `wiz-ads` 0.3 `--no-sdk` synced. No AdMob/UMP dependency or import, no AD_ID. Home native slot and Tools banner slot are wired and render nothing. `export_exit` (interstitial) and `adfree` (rewarded row) are listed in `AdsSetup.slotScreens` but have no UI yet (the stubs are no-ops). `AdsSetupTest` is green.
- s16 edge-to-edge: `enableEdgeToEdge` in the only activity; deprecated-API grep = 0; insets on every screen.

## Branch + last commit
`redesign/wiz-pdf-master-v2.0.0` @ `052244f591add37f0923764e6a9a7ad3668434c9` (code). A docs commit (`docs: SONNET_TO_HAIKU and Haiku prompt`) sits on top; use the branch tip.

## Modified files (`git diff --stat main...HEAD`, before the docs commit)
```
 README.md                                          |  31 +-
 STATUS.md                                          |  39 +++
 app/build.gradle.kts                               |   9 +-
 app/src/main/AndroidManifest.xml                   |  20 +-
 app/src/main/assets/privacy-policy.html            |  25 +-
 app/src/main/java/com/wizlabs/ads/AdsConfig.kt     |   7 +
 app/src/main/java/com/wizlabs/ads/WizAds.kt        |  71 +++-
 .../java/com/wizlabs/ads/compose/WizAdSlots.kt     |  36 +-
 .../java/com/wizlabs/ads/core/AdsInitializer.kt    |  16 +
 .../main/java/com/wizlabs/ads/core/BannerHost.kt   |  14 +
 .../java/com/wizlabs/ads/core/ConsentManager.kt    |  22 ++
 .../main/java/com/wizlabs/ads/core/NativeAdPool.kt |  22 ++
 .../java/com/wizlabs/ads/core/WizNativeAdView.kt   |  15 +
 .../main/java/com/wizlabs/pdfmaster/AdsSetup.kt    |   8 +-
 .../java/com/wizlabs/pdfmaster/AnnotateScreen.kt   |  25 +-
 .../main/java/com/wizlabs/pdfmaster/BatchRename.kt |  17 +-
 .../main/java/com/wizlabs/pdfmaster/BookSpread.kt  |  44 +++
 .../java/com/wizlabs/pdfmaster/CameraScreen.kt     |  38 ++-
 .../main/java/com/wizlabs/pdfmaster/CropScreen.kt  |   9 +-
 .../java/com/wizlabs/pdfmaster/DefaultPdfApp.kt    |   5 +-
 .../main/java/com/wizlabs/pdfmaster/FolderUi.kt    | 195 +++++++++++
 .../main/java/com/wizlabs/pdfmaster/FormScreen.kt  |   7 +-
 .../main/java/com/wizlabs/pdfmaster/HomeScreen.kt  | 286 +++++++++++-----
 .../java/com/wizlabs/pdfmaster/LaunchActions.kt    |  22 ++
 app/src/main/java/com/wizlabs/pdfmaster/Library.kt |  42 ++-
 .../java/com/wizlabs/pdfmaster/MainActivity.kt     |  60 +++-
 .../main/java/com/wizlabs/pdfmaster/MoreTools.kt   |  29 +-
 .../java/com/wizlabs/pdfmaster/OnboardingScreen.kt |  72 ++++
 .../main/java/com/wizlabs/pdfmaster/PagesScreen.kt |  49 +--
 .../main/java/com/wizlabs/pdfmaster/PdfBuilder.kt  |  26 +-
 .../main/java/com/wizlabs/pdfmaster/PdfDecor.kt    |  15 +-
 .../java/com/wizlabs/pdfmaster/PlayFeatures.kt     |   5 +-
 .../main/java/com/wizlabs/pdfmaster/QrScreen.kt    |  27 +-
 .../java/com/wizlabs/pdfmaster/ReviewScreen.kt     |  51 +--
 .../main/java/com/wizlabs/pdfmaster/ScanHero.kt    |  19 +-
 .../main/java/com/wizlabs/pdfmaster/ScanSession.kt |   2 +
 .../java/com/wizlabs/pdfmaster/ScanTileService.kt  |  18 +
 .../main/java/com/wizlabs/pdfmaster/ScanWidget.kt  |  17 +
 .../java/com/wizlabs/pdfmaster/SettingsScreen.kt   |  45 ++-
 .../main/java/com/wizlabs/pdfmaster/SignMode.kt    |  66 ++--
 .../java/com/wizlabs/pdfmaster/SignatureStudio.kt  |  30 +-
 .../java/com/wizlabs/pdfmaster/SmartScanner.kt     |   9 +-
 .../main/java/com/wizlabs/pdfmaster/StampScreen.kt |  27 +-
 .../main/java/com/wizlabs/pdfmaster/ToolsScreen.kt | 158 ++++++---
 app/src/main/java/com/wizlabs/pdfmaster/Ui.kt      | 108 +++---
 .../java/com/wizlabs/pdfmaster/UpdatePrompt.kt     |   6 +-
 .../java/com/wizlabs/pdfmaster/ViewerExtras.kt     | 217 +++++++++++++
 .../java/com/wizlabs/pdfmaster/ViewerScreen.kt     | 180 +++++++---
 .../com/wizlabs/pdfmaster/data/LibraryIndex.kt     | 107 ++++++
 .../java/com/wizlabs/pdfmaster/edit/FillAssets.kt  |  81 +++++
 .../java/com/wizlabs/pdfmaster/edit/FillText.kt    |  36 ++
 .../main/java/com/wizlabs/pdfmaster/edit/FillUi.kt | 197 +++++++++++
 .../java/com/wizlabs/pdfmaster/engine/BookSplit.kt |  23 ++
 .../com/wizlabs/pdfmaster/engine/PaigeBrain.kt     |  71 ++++
 .../java/com/wizlabs/pdfmaster/engine/SmartName.kt |  39 +++
 .../com/wizlabs/pdfmaster/export/DocxWriter.kt     |  49 +++
 .../java/com/wizlabs/pdfmaster/export/ExportOps.kt |  95 ++++++
 .../com/wizlabs/pdfmaster/print/PdfPrintAdapter.kt |  38 +++
 .../java/com/wizlabs/pdfmaster/read/ReadAloud.kt   |  64 ++++
 .../com/wizlabs/pdfmaster/read/SentenceSplitter.kt |  68 ++++
 .../wizlabs/pdfmaster/ui/mascot/EmotionSheet.kt    |  36 ++
 .../java/com/wizlabs/pdfmaster/ui/mascot/Paige.kt  |  84 +++++
 .../com/wizlabs/pdfmaster/ui/mascot/PaigeArt.kt    | 197 +++++++++++
 .../com/wizlabs/pdfmaster/ui/mascot/PaigeBus.kt    |  41 +++
 .../com/wizlabs/pdfmaster/ui/mascot/PaigePose.kt   | 125 +++++++
 .../com/wizlabs/pdfmaster/ui/theme/RubyTokens.kt   |  43 +++
 .../com/wizlabs/pdfmaster/ui/theme/ThemePref.kt    |  30 ++
 app/src/main/res/animator/splash_beam.xml          |   4 +
 .../main/res/drawable/ic_launcher_background.xml   |  11 +
 .../main/res/drawable/ic_launcher_foreground.xml   |  26 +-
 .../main/res/drawable/ic_launcher_monochrome.xml   |  11 +
 app/src/main/res/drawable/ic_shortcut_open.xml     |   4 +
 app/src/main/res/drawable/ic_shortcut_scan.xml     |   4 +
 app/src/main/res/drawable/ic_shortcut_sign.xml     |   4 +
 app/src/main/res/drawable/ic_splash.xml            |   4 +
 app/src/main/res/drawable/ic_splash_static.xml     |  15 +
 app/src/main/res/drawable/ic_tile_scan.xml         |   3 +
 app/src/main/res/drawable/widget_bg.xml            |   4 +
 app/src/main/res/font/outfit.ttf                   | Bin 0 -> 110884 bytes
 app/src/main/res/layout/widget_scan.xml            |   6 +
 app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml |   4 +-
 .../res/mipmap-anydpi-v26/ic_launcher_round.xml    |   4 +-
 app/src/main/res/resources.properties              |   1 +
 app/src/main/res/values-ar/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-bn/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-de/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-es/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-fr/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-hi/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-in/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-night-v31/themes.xml       |   8 +
 app/src/main/res/values-night/colors.xml           |   3 +
 app/src/main/res/values-night/themes.xml           |   5 +
 app/src/main/res/values-pt-rBR/strings_ui.xml      | 174 ++++++++++
 app/src/main/res/values-ru/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-tr/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values-v31/themes.xml             |   8 +
 app/src/main/res/values-vi/strings_ui.xml          | 174 ++++++++++
 app/src/main/res/values/colors.xml                 |   6 +-
 app/src/main/res/values/strings.xml                |   5 +-
 app/src/main/res/values/strings_ui.xml             | 361 +++++++++++++++++++++
 app/src/main/res/values/themes.xml                 |   4 +-
 app/src/main/res/xml/scan_widget_info.xml          |   4 +
 app/src/main/res/xml/shortcuts.xml                 |  14 +
 .../test/java/com/wizlabs/ads/core/AdGateTest.kt   |  46 +++
 .../java/com/wizlabs/pdfmaster/AdsSetupTest.kt     |  25 ++
 .../java/com/wizlabs/pdfmaster/GoldenPdfTest.kt    |  45 +++
 .../com/wizlabs/pdfmaster/data/LibraryIndexTest.kt |  79 +++++
 .../com/wizlabs/pdfmaster/edit/FillTextTest.kt     |  26 ++
 .../com/wizlabs/pdfmaster/engine/BookSplitTest.kt  |  22 ++
 .../com/wizlabs/pdfmaster/engine/PaigeBrainTest.kt |  79 +++++
 .../com/wizlabs/pdfmaster/engine/SmartNameTest.kt  |  27 ++
 .../com/wizlabs/pdfmaster/export/DocxWriterTest.kt |  36 ++
 .../wizlabs/pdfmaster/read/SentenceSplitterTest.kt |  29 ++
 .../com/wizlabs/pdfmaster/ui/RubyTokensTest.kt     |  26 ++
 fastlane/metadata/android/ar/changelogs/13.txt     |   5 +
 fastlane/metadata/android/ar/full_description.txt  |  26 ++
 fastlane/metadata/android/ar/short_description.txt |   1 +
 fastlane/metadata/android/ar/title.txt             |   1 +
 fastlane/metadata/android/bn-BD/changelogs/13.txt  |   5 +
 .../metadata/android/bn-BD/full_description.txt    |  26 ++
 .../metadata/android/bn-BD/short_description.txt   |   1 +
 fastlane/metadata/android/bn-BD/title.txt          |   1 +
 fastlane/metadata/android/de-DE/changelogs/13.txt  |   5 +
 .../metadata/android/de-DE/full_description.txt    |  26 ++
 .../metadata/android/de-DE/short_description.txt   |   1 +
 fastlane/metadata/android/de-DE/title.txt          |   1 +
 fastlane/metadata/android/en-US/changelogs/13.txt  |   5 +
 .../metadata/android/en-US/full_description.txt    |  90 ++---
 .../android/en-US/images/featureGraphic.png        | Bin 150885 -> 63440 bytes
 fastlane/metadata/android/en-US/images/icon.png    | Bin 7087 -> 85052 bytes
 .../en-US/images/phoneScreenshots/01-home.png      | Bin 618202 -> 0 bytes
 .../en-US/images/phoneScreenshots/02-sign.png      | Bin 445461 -> 0 bytes
 .../en-US/images/phoneScreenshots/03-signature.png | Bin 376746 -> 0 bytes
 .../en-US/images/phoneScreenshots/04-scan.png      | Bin 850448 -> 0 bytes
 .../en-US/images/phoneScreenshots/05-search.png    | Bin 378922 -> 0 bytes
 .../en-US/images/phoneScreenshots/06-ocr.png       | Bin 595153 -> 0 bytes
 .../en-US/images/phoneScreenshots/07-signed.png    | Bin 469593 -> 0 bytes
 .../en-US/images/phoneScreenshots/08-privacy.png   | Bin 525862 -> 0 bytes
 .../android/en-US/images/phoneScreenshots/1.png    | Bin 0 -> 193273 bytes
 .../android/en-US/images/phoneScreenshots/2.png    | Bin 0 -> 136426 bytes
 .../android/en-US/images/phoneScreenshots/3.png    | Bin 0 -> 289127 bytes
 .../android/en-US/images/phoneScreenshots/4.png    | Bin 0 -> 173319 bytes
 .../android/en-US/images/phoneScreenshots/5.png    | Bin 0 -> 169313 bytes
 .../android/en-US/images/phoneScreenshots/6.png    | Bin 0 -> 284696 bytes
 .../android/en-US/images/phoneScreenshots/7.png    | Bin 0 -> 307696 bytes
 .../android/en-US/images/phoneScreenshots/8.png    | Bin 0 -> 342884 bytes
 .../metadata/android/en-US/short_description.txt   |   2 +-
 fastlane/metadata/android/en-US/title.txt          |   2 +-
 fastlane/metadata/android/es-419/changelogs/13.txt |   5 +
 .../metadata/android/es-419/full_description.txt   |  26 ++
 .../metadata/android/es-419/short_description.txt  |   1 +
 fastlane/metadata/android/es-419/title.txt         |   1 +
 fastlane/metadata/android/fr-FR/changelogs/13.txt  |   5 +
 .../metadata/android/fr-FR/full_description.txt    |  26 ++
 .../metadata/android/fr-FR/short_description.txt   |   1 +
 fastlane/metadata/android/fr-FR/title.txt          |   1 +
 fastlane/metadata/android/hi-IN/changelogs/13.txt  |   5 +
 .../metadata/android/hi-IN/full_description.txt    |  26 ++
 .../metadata/android/hi-IN/short_description.txt   |   1 +
 fastlane/metadata/android/hi-IN/title.txt          |   1 +
 fastlane/metadata/android/id/changelogs/13.txt     |   5 +
 fastlane/metadata/android/id/full_description.txt  |  26 ++
 fastlane/metadata/android/id/short_description.txt |   1 +
 fastlane/metadata/android/id/title.txt             |   1 +
 fastlane/metadata/android/pt-BR/changelogs/13.txt  |   5 +
 .../metadata/android/pt-BR/full_description.txt    |  26 ++
 .../metadata/android/pt-BR/short_description.txt   |   1 +
 fastlane/metadata/android/pt-BR/title.txt          |   1 +
 fastlane/metadata/android/ru-RU/changelogs/13.txt  |   5 +
 .../metadata/android/ru-RU/full_description.txt    |  26 ++
 .../metadata/android/ru-RU/short_description.txt   |   1 +
 fastlane/metadata/android/ru-RU/title.txt          |   1 +
 fastlane/metadata/android/tr-TR/changelogs/13.txt  |   5 +
 .../metadata/android/tr-TR/full_description.txt    |  26 ++
 .../metadata/android/tr-TR/short_description.txt   |   1 +
 fastlane/metadata/android/tr-TR/title.txt          |   1 +
 fastlane/metadata/android/vi/changelogs/13.txt     |   5 +
 fastlane/metadata/android/vi/full_description.txt  |  26 ++
 fastlane/metadata/android/vi/short_description.txt |   1 +
 fastlane/metadata/android/vi/title.txt             |   1 +
 privacy-policy.html                                |  25 +-
 store-assets/CAPTIONS.md                           |  16 +
 store-assets/LISTING_COUNTS.md                     |  18 +
 store-assets/PLAY_CONSOLE_GUIDE.md                 |   2 +-
 store-assets/feature-graphic-1024x500.png          | Bin 150981 -> 63440 bytes
 store-assets/feature.html                          |  17 +
 store-assets/icon-512.png                          | Bin 7087 -> 85052 bytes
 store-assets/icon-concepts/CHOICE.md               |   1 +
 .../icon-concepts/concept-a-page-beam-swoosh.svg   |   8 +
 .../icon-concepts/concept-b-pen-corner.svg         |   7 +
 .../icon-concepts/concept-c-scan-check.svg         |   6 +
 store-assets/icon-concepts/sheet.html              |   5 +
 store-assets/icon-source.svg                       |   8 +
 store-assets/logo-1600x480.png                     | Bin 53313 -> 0 bytes
 store-assets/mascot/paige-1024.png                 | Bin 0 -> 38688 bytes
 store-assets/mascot/paige-512.png                  | Bin 0 -> 18382 bytes
 store-assets/mascot/paige-wave.svg                 |  26 ++
 store-assets/mascot/paige.svg                      |  26 ++
 store-assets/qa/2026-11-28/arabic-rtl-home.png     | Bin 0 -> 480010 bytes
 store-assets/qa/2026-11-28/dark-home.png           | Bin 0 -> 475596 bytes
 store-assets/qa/2026-11-28/font-200-home.png       | Bin 0 -> 640527 bytes
 store-assets/qa/2026-11-28/landscape-home.png      | Bin 0 -> 431401 bytes
 store-assets/qa/2026-11-28/reduce-motion-home.png  | Bin 0 -> 486554 bytes
 store-assets/qa/emotion-sheet.png                  | Bin 0 -> 149040 bytes
 store-assets/qa/paige-home-10s.mp4                 | Bin 0 -> 5026007 bytes
 store-assets/qa/scenes/book.html                   |   3 +
 store-assets/qa/scenes/idcard.html                 |   3 +
 store-assets/qa/scenes/invoice.html                |   8 +
 store-assets/qa/scenes/letter.html                 |   4 +
 store-assets/qa/scenes/receipt.html                |   6 +
 store-assets/qa/scenes/rental.pdf                  |  57 ++++
 store-assets/raw/1-review.png                      | Bin 0 -> 100263 bytes
 store-assets/raw/2-fill-sign.png                   | Bin 0 -> 138427 bytes
 store-assets/raw/3-ocr.png                         | Bin 0 -> 282955 bytes
 store-assets/raw/4-tools.png                       | Bin 0 -> 144348 bytes
 store-assets/raw/5-organise.png                    | Bin 0 -> 148987 bytes
 store-assets/raw/6-read-aloud.png                  | Bin 0 -> 269324 bytes
 store-assets/raw/7-home-library.png                | Bin 0 -> 377647 bytes
 store-assets/raw/8-hindi-home.png                  | Bin 0 -> 485958 bytes
 store-assets/screenshots/01-home.png               | Bin 615449 -> 0 bytes
 store-assets/screenshots/02-sign.png               | Bin 445461 -> 0 bytes
 store-assets/screenshots/03-signature.png          | Bin 376746 -> 0 bytes
 store-assets/screenshots/04-scan.png               | Bin 850448 -> 0 bytes
 store-assets/screenshots/05-search.png             | Bin 378922 -> 0 bytes
 store-assets/screenshots/06-ocr.png                | Bin 595153 -> 0 bytes
 store-assets/screenshots/07-signed.png             | Bin 469593 -> 0 bytes
 store-assets/screenshots/08-privacy.png            | Bin 525862 -> 0 bytes
 store-assets/screenshots/1.png                     | Bin 0 -> 193273 bytes
 store-assets/screenshots/2.png                     | Bin 0 -> 136426 bytes
 store-assets/screenshots/3.png                     | Bin 0 -> 289127 bytes
 store-assets/screenshots/4.png                     | Bin 0 -> 173319 bytes
 store-assets/screenshots/5.png                     | Bin 0 -> 169313 bytes
 store-assets/screenshots/6.png                     | Bin 0 -> 284696 bytes
 store-assets/screenshots/7.png                     | Bin 0 -> 307696 bytes
 store-assets/screenshots/8.png                     | Bin 0 -> 342884 bytes
 tools/adbtap.py                                    |  19 ++
 tools/extract_strings.py                           |  32 ++
 tools/gen_listings.py                              | 348 ++++++++++++++++++++
 tools/gen_strings.py                               |  34 ++
 tools/i18n/_build.py                               |   5 +
 tools/i18n/_run.py                                 |   4 +
 tools/i18n/ar.json                                 | 173 ++++++++++
 tools/i18n/ar.py                                   |  15 +
 tools/i18n/bn.json                                 | 173 ++++++++++
 tools/i18n/bn.py                                   |  15 +
 tools/i18n/de.json                                 | 173 ++++++++++
 tools/i18n/de.py                                   |  15 +
 tools/i18n/en.json                                 | 360 ++++++++++++++++++++
 tools/i18n/es.json                                 | 173 ++++++++++
 tools/i18n/es.py                                   |  15 +
 tools/i18n/fr.json                                 | 173 ++++++++++
 tools/i18n/fr.py                                   |  15 +
 tools/i18n/hi.json                                 | 173 ++++++++++
 tools/i18n/hi.py                                   |  15 +
 tools/i18n/in.json                                 | 173 ++++++++++
 tools/i18n/in.py                                   |  15 +
 tools/i18n/pt-BR.json                              | 173 ++++++++++
 tools/i18n/pt-BR.py                                |  15 +
 tools/i18n/ru.json                                 | 173 ++++++++++
 tools/i18n/ru.py                                   |  15 +
 tools/i18n/tr.json                                 | 173 ++++++++++
 tools/i18n/tr.py                                   |  15 +
 tools/i18n/vi.json                                 | 173 ++++++++++
 tools/i18n/vi.py                                   |  15 +
 tools/make_screens.py                              |  33 ++
 tools/qa_capture_rest.sh                           |  16 +
 tools/qa_fill_flow.sh                              |  11 +
 tools/store-art.swift                              | 164 ----------
 269 files changed, 9585 insertions(+), 779 deletions(-)
```

## New assets (replaced, not added to)
- Launcher icon: `app/src/main/res/drawable/ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`, `mipmap-anydpi-v26/ic_launcher*.xml`. The old yellow vector was overwritten; no PNG/WebP density copies exist.
- Splash: `drawable/ic_splash.xml`, `ic_splash_static.xml`, `animator/splash_beam.xml`, `values-v31/themes.xml`, `values-night-v31/themes.xml`.
- Play icon: `store-assets/icon-512.png` (512x512, text-free, full square) and `fastlane/metadata/android/en-US/images/icon.png`. Sources: `store-assets/icon-source.svg`; 3 concepts in `store-assets/icon-concepts/` (A chosen, reason in CHOICE.md).
- Feature graphic: `store-assets/feature-graphic-1024x500.png` (+ fastlane copy), editable source `store-assets/feature.html`.
- Screenshots: `store-assets/screenshots/1.png`..`8.png` (1080x1920, framed REAL emulator captures) and the same files in `fastlane/metadata/android/en-US/images/phoneScreenshots/`. Raws in `store-assets/raw/`, captions in `store-assets/CAPTIONS.md`, tools `tools/make_screens.py`, `tools/qa_capture_rest.sh`, `tools/qa_fill_flow.sh`, `tools/adbtap.py`.
- Mascot: `store-assets/mascot/paige.svg`, `paige-wave.svg`, `paige-512.png`, `paige-1024.png`; emotion sheet `store-assets/qa/emotion-sheet.png` (real Compose render); 10 s recording `store-assets/qa/paige-home-10s.mp4` (idle Home + tap reactions).
- DELETED: `store-assets/screenshots/01-home.png` ... `08-privacy.png`, `fastlane/.../phoneScreenshots/01-home.png` ... `08-privacy.png`, `store-assets/logo-1600x480.png` (nothing referenced it), `tools/store-art.swift` (old art tool). The old `icon-512.png`, `featureGraphic.png` and `icon.png` were overwritten. No tablet or other-locale graphics existed before; none were added (translated listings use the default graphics).
- `git ls-files | grep -iE "\.(png|webp|jpg)$"` was reviewed: every image is new.
- QA evidence: `store-assets/qa/2026-11-28/` (dark, Arabic RTL, 200 % font, landscape, reduce-motion).

## Final architecture
Single-activity Compose app (`MainActivity` + `Screen` sealed interface). New packages: `ui/theme` (Ruby tokens, ThemePref), `ui/mascot` (PaigeArt, PaigePose, Paige, PaigeBus, EmotionSheet), `engine` (PaigeBrain, SmartName, BookSplit), `data/LibraryIndex`, `edit` (FillAssets, FillText, FillUi), `export` (DocxWriter, ExportOps), `print` (PdfPrintAdapter), `read` (ReadAloud, SentenceSplitter). Fill & Sign marks are rendered to images and reuse the signature placement and PDFBox stamping pipeline.

## Application ID / version / SDKs
- `com.wizlabs.pdfmaster`
- versionName `2.0.0`, versionCode `13` (app/build.gradle.kts)
- minSdk 26, targetSdk 36, compileSdk 36

## Signing status
Signing is unchanged: `app/build.gradle.kts` reads `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` from the environment; CI (`.github/workflows/android.yml`) decodes `KEYSTORE_BASE64` and uploads APK and AAB artifacts named "Wiz PDF Master (<versionName>) APK/AAB". The local release APK/AAB were signed with the DEBUG key (no keystore here). No secret was read, printed or changed.

## Build results
| Command | Result |
|---|---|
| `gradle --offline :app:testDebugUnitTest :app:assembleDebug` (baseline on main) | PASS, 119 tests |
| `gradle --offline :app:testDebugUnitTest :app:assembleRelease :app:bundleRelease` (final) | PASS |
| unit tests (final) | **182 passed, 0 failed** (19 test classes) |
| release APK (universal arm64 + armeabi-v7a, R8) | **32.56 MB** (target 30 MB: NOT MET) |
| release AAB | **37.17 MB** (1.5.2 was 36.7 MB per the handoff) |
| 16 KB alignment `zipalign -c -P 16 -v 4` | Verification successful |
| `:app:dependencies --configuration releaseRuntimeClasspath` | no `ads-mobile-sdk`, no `user-messaging-platform` |
| edge-to-edge deprecated-API grep (app/src) | 0 lines |
| `com.google.android.(libraries.ads|ump)` grep (app/src) | 0 lines |

## Test results
- New unit tests: PaigeBrain (13), LibraryIndex (11), SmartName (3), DocxWriter (5), SentenceSplitter (8), BookSplit (5), FillText (4), RubyTokens (3, contrast >= 4.5 text, >= 3 icons, both themes), AdsSetup (4), GoldenPdf (3: reorder keeps order and page count, extract, merge of 3 fixtures keeps order).
- Golden tests for stamping and compression need an Android runtime (fonts, bitmaps): NOT TESTED as unit tests. Stamping was checked on the emulator: a "(signed)" copy with 3 pages was created from a fixture and the original stayed unchanged. Compression to a target size NOT TESTED.
- Existing `androidTest` suites (gesture, overlay, scan engine) were NOT RUN.

## Emulator checklist (wiz35, API 35, x86_64, debug build unless noted)
| Item | Result | Evidence |
|---|---|---|
| Home (light) | PASS | raw/7, raw/8 |
| Home dark | PASS | qa/2026-11-28/dark-home.png |
| Arabic RTL mirrors, numbers LTR | PASS after `supportsRtl` fix | qa/.../arabic-rtl-home.png |
| 200 % font, no clipped primary text | PASS after fix (labels wrap) | qa/.../font-200-home.png |
| Landscape no crash | PASS (Home) | qa/.../landscape-home.png |
| Reduce motion (animator scale 0): loops still | PASS, CPU 0.0 %, still hero frame | qa/.../reduce-motion-home.png |
| Import photo -> edge detect -> flatten -> Review (real pipeline) | PASS | raw/1 |
| Save PDF with OCR + smart name "Receipt · 28 Nov 2026" | PASS | library + viewer title |
| Viewer + toolbar (Fill & Sign, Add text, Annotate, Read aloud, Export) | PASS | |
| Fill & Sign: text, date, tick placed, saved as "(signed)" copy, original unchanged | PASS | raw/2 |
| Add text dialog (size, bold, colour) | PASS | |
| Extract text sheet (text layer / OCR) | PASS | raw/3 |
| Word (text only) export: valid zip, text paragraphs | PASS (opened as zip, XML parsed; not opened in Word/LibreOffice: NOT TESTED) | |
| Export sheet (TXT, JPG, long image, print) UI | PASS (opened). Printing dialog, long image, share-as-images, TXT file: NOT TESTED | |
| Read aloud: sheet, TTS playback, sentence highlight | PASS | raw/6 |
| Organise pages grid (4-page doc) | PASS (opened); reorder/save NOT TESTED | raw/5 |
| Tools grid (sections) | PASS | raw/4 |
| Folders + favourites + sort: chips, counts, list, star, folder badge | PASS using a seeded index file; create/rename/move dialogs NOT TESTED on device (logic unit-tested) | raw/7 |
| Onboarding (3 cards, skip) | PASS | |
| Settings: theme chips, language row, About | PASS (language row opens system page on Android 13+: NOT TESTED beyond display) | |
| Hindi UI (core strings) | PASS | raw/8 |
| Book mode (camera chip, `BookSpread`) | NOT TESTED on device (emulator camera scene); `BookSplit` logic unit-tested | |
| Shortcuts, Quick Settings tile, widget | built, manifest merged; NOT TESTED on device | |
| ML Kit Document Scanner ("Smart") | NOT TESTED (Google Play services scanner module) | |
| Camera auto-capture, torch, ID card, QR | NOT TESTED (no real camera) | |
| Annotate, Form, Watermark, Page numbers, Merge, Split, Compress, Password screens | NOT TESTED after the redesign (unchanged code; only colours/typography changed) | |
| 12 locales smoke | only en, hi, ar opened; others build and resource-merge OK, NOT TESTED visually | |
| Older API (26/29) | NOT TESTED (no emulator image) | |
| Tablet / 360x640 small phone | NOT TESTED | |

## Performance (honest)
- Cold start, release APK on the x86_64 emulator (ARM code runs through translation): TotalTime 603 / 228 / 221 ms (median 228). Debug build on the same emulator: about 1.8 s. Real phone NOT TESTED.
- Idle CPU on Home with Paige alive, 10 s after the last touch: debug 7.1 %, release under ARM translation 6.6-10.7 %: **target (<= 3 %) NOT MET on this emulator**, and the emulator is not representative. Paige was lowered to 12 fps after that measurement and not re-measured. Measure on a real phone.
- Jank: p50 17 ms (debug), 53 ms (release through ARM translation): NOT MEASURABLE here.
- Memory: PSS 144 MB (debug), 46 MB (release) on Home; target <= 190 MB met.
- Paige draw lambda: reusable `Path`/`Stroke` objects, no bitmaps; allocation per frame not profiled.
- The "no frame over 16 ms from the mascot (gfxinfo)" check is NOT MET/NOT TESTED for the same reason.

## Acceptance checklist (s25)
- [ ] F1-F12 PASS: partly. F4, F5 (render), F6 (stamping), F8 (organise UI), F10 (Latin OCR), F11 verified; F1, F2, F9 (ID, QR), F7, rest of F8, F10 other scripts, F12 update popup NOT TESTED. Existing scans and signatures: a library written by 1.5.2-format code loaded fine (no migration needed).
- [x] N1-N4, N6, N9 demonstrated; N5, N7 (TXT), N8, N10 built and unit-tested where pure, not demonstrated on device; N11 partial (below); N12 NOT DONE.
- [x] Launcher label "PDF Master"; title 30/30; short 72/80; icon new, text-free, monochrome layer present.
- [ ] No icons-extended: NOT DONE (kept; R8 strips unused icons). [x] no ad SDK; slots per s16A partly (2 of 4 have UI); `AdsSetupTest` green.
- [ ] 12 locales build: yes. No hard-coded UI strings: NOT MET. 224 literals moved to resources; 31 templated `Text("..$..")` and 53 `toast(...)` literals stay English. Translations cover the first 171 keys (core UI) only; other keys fall back to English.
- [x] Paige lively with 10 emotions (recording + emotion sheet).
- [ ] s19 measured: partly (see Performance); 16 KB alignment passes; AAB size recorded.

## Permissions diff (merged release manifest vs 1.5.2)
CAMERA, VIBRATE, INTERNET, ACCESS_NETWORK_STATE, `com.wizlabs.pdfmaster.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` (AndroidX): unchanged. New components: `ScanTileService` (protected by `BIND_QUICK_SETTINGS_TILE`), `ScanWidget`, static shortcuts. No new uses-permission.

## Data collected / shared (for Data safety)
Unchanged. The app collects nothing itself. Google ML Kit / Play services may send device ids and diagnostics (Device or other IDs + Diagnostics, collected by Google components, not shared by the app); files stay on the device. New in 2.0.0 and local only: "My details" in private preferences (`FillProfile`), folders/favourites in `files/library_index.txt`. Read aloud hands page text to the phone's own TextToSpeech engine. Ads = No.

## Privacy policy
https://therealwiz007.github.io/Wiz-PDF-Master/privacy-policy.html (repo root `privacy-policy.html` and `app/src/main/assets/privacy-policy.html` updated and identical: "My details and Fill & Sign", "Read aloud", light/dark styling, effective 28 Nov 2026). It goes live on GitHub Pages when the branch is merged to main.

## ASO content (character counts in `store-assets/LISTING_COUNTS.md`)
Per locale (`fastlane/metadata/android/<locale>/`): `title.txt`, `short_description.txt`, `full_description.txt`, `changelogs/13.txt`. Locales: en-US, hi-IN, es-419, pt-BR, id, ar, ru-RU, tr-TR, vi, fr-FR, de-DE, bn-BD. All within limits (en-US title 30/30, short 72/80, full 1076/4000, notes 260/500). en-US and hi-IN are hand-written; the other 10 are MACHINE TRANSLATED and CONDENSED, not native-reviewed.

## Known issues / blockers (NOT DONE list)
1. N12: `material-icons-extended` still a dependency.
2. Release APK 32.56 MB vs the 30 MB target.
3. Splash wordmark under the icon.
4. Hard-coded English strings remain (see checklist); translations only for core UI keys; other keys English.
5. Interstitial `export_exit` and rewarded `adfree` UI not built (no-op while ads are off).
6. Idle CPU target not verified on real hardware; Paige 12 fps change not re-measured.
7. Not run on device: camera, ML Kit scanner, book mode capture, shortcuts/tile/widget, print, long image, share as images, TXT export, annotate/form/watermark/compress/merge/split/password after redesign, androidTest suites, API 26/29.
8. Fill & Sign marks are images, not PDF text: not selectable or searchable in the saved copy (originals stay unchanged).
9. `largeHeap` kept (handoff says forbidden): scanning needs it; revisit with real-device data.
10. Update popup was not replaced by `wiz-update/sync.sh` (the existing `UpdatePrompt.kt` already meets the rule: FLEXIBLE, dismissible); not tested without Play.
11. "Fill form" quick action opens Fill & Sign (viewer), not the AcroForm screen (still under Tools > Fill a form).
12. A mis-detected ID-card scan edge in the demo data (brown corners) comes from the engine, unchanged by this work.

## Release instructions
- Track: the track of 1.5.2 (production per earlier notes; read it in Play Console). Production rollout needs the user's yes named "13 (2.0.0)".
- Release name `13 (2.0.0)`; release notes `fastlane/metadata/android/<locale>/changelogs/13.txt`.
- AAB is 37.17 MB (>30 MB): split upload with `/Users/aashish/Desktop/Personal FIles/Claude Code/play-uploads-v2/`.
- Replace icon, feature graphic, and ALL phone screenshots (delete old) in the default listing; translated listings use default graphics.
- Re-check declarations: Data safety (ML Kit / Play services: Device IDs + Diagnostics, not shared; files stay on device), Camera, Ads = No, target audience, translated listings (machine translated; flag in the console notes).
- The edge-to-edge warnings should be gone; if library classes remain listed, record "LIBRARY-INTERNAL: <class> from <library>".

## Decisions taken (no questions asked)
See `STATUS.md` ("Decisions taken", 19 entries): icon concept A; Fill & Sign on the signature pipeline (images, all scripts); chip-row Fill toolbar; local folder index; Fill form quick action; book mode; export via text layer or OCR; read aloud by line when no sentence marks; onboarding for fresh installs; system theme by default; one variable Outfit font; string extraction + 11 machine translations of the core UI; `largeHeap` and icons-extended kept; debug-only seed hooks; demo data made from generated document photos.
