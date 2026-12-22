# PDF Master (Wiz PDF Master)

**Scan, sign, fill and fix PDFs — no watermark, no account, no subscription. Your documents stay on your phone.** A Wiz Labs app: document scanner, PDF signer, Fill & Sign, PDF toolkit and fast reader, all processed on-device.

- Package: `com.wizlabs.pdfmaster` · Launcher label: **PDF Master** (full name "Wiz PDF Master" in About) · Play title: *Wiz PDF Master: Scanner & Sign*
- Version **2.2.0 (16)** (2.1.0 (15) is live) · min Android 8.0 (API 26), target API 36
- Kotlin + Jetpack Compose, **Ruby Ink** look (light + dark), Outfit headings, mascot **Paige**, 12 UI languages
- Permissions: `CAMERA`, `VIBRATE`, `INTERNET`, `ACCESS_NETWORK_STATE` (Google Play services components, in-app update check and, in a later release, ads). **No ads and no ad SDK in this version.**

## What's new in 2.2.0
- **Smaller download**: Latin text recognition moved from the APK to the Google Play services model (AAB 37.46 -> 28.3 MB); OCR still on-device
- **Exam-form compress chips**: 100 / 200 / 500 KB and 1 / 2 / 5 MB
- `reportFullyDrawn()`, native debug symbols for Play crash reports, extended baseline profile, scan golden-image test set

## What's new in 2.1.0
- **Compress to a size you choose**: 1 / 2 / 5 MB chips or your own size; up to 6 real passes, the best quality that fits is kept, and the result says the size reached (or that the target is not reachable without unreadable pages)
- **Back up and restore** the library (documents, folders, favourites, signatures) as one ZIP through the system file picker; restoring never replaces a newer document and needs no permission
- **Sounds and light vibration** (Paige sound pack) with Sounds, Vibration and Show mascot switches in Settings
- **Share line** "Made with Wiz PDF Master" + Play link next to a shared PDF (switch in Settings, ON by default; the PDF is never changed)
- Rate and Send feedback rows, "More Wiz apps" list, wiz-update 1.3 update card and Play in-app review prompt (after a few saved documents)
- Edge-to-edge without the deprecated bar APIs (own helper, dex-verified), Paige rests when idle, library loads off the main thread, memory-safe image decodes
- 231 missing UI strings translated into 11 languages (machine translation, Hindi checked by hand)
- Details and measurements: `store-assets/evidence/` and `SONNET_TO_HAIKU.md`

## What's new in 2.0.1
- New text-free store and launcher icon (ink tile, scan brackets, page and signature); launcher label unchanged
- Store listing rewrite: title "Wiz PDF Master: Scanner & Sign", new short description, feature graphic
- Code: only the launcher, splash and icon resources changed; no feature change

## What's new in 2.0.0
- Full redesign (Ruby Ink) with a new text-free icon, animated splash, onboarding and the mascot Paige (code-drawn, 10 emotions, tap reactions, battery- and reduce-motion-aware)
- Home: big Scan card, quick actions (Sign PDF, Fill form, Open PDF, Tools), Recent carousel, **folders, favourites and sorting**
- **Fill & Sign**: text, date (tap to change), tick, cross, initials, saved details ("My details"), signature; **Add text** boxes. Marks are flattened into a new "(signed)" copy; the original is never changed
- **Book mode** (one shot of an open book becomes two pages), **smart file names** ("Receipt · 28 Nov 2026")
- **Export**: TXT, Word (text only), JPG pages, long image, print; **Read aloud** with the phone's voices and sentence highlight
- Scan shortcuts, Quick Settings tile and a 1x1 widget
- 12 UI languages (core UI machine translated, not native-reviewed): en, hi, es, pt-BR, in, ar, ru, tr, vi, fr, de, bn
- Edge-to-edge for Android 15+ without deprecated bar APIs



## Features

**Scanner**
- Live page-edge detection with a smoothed outline (OpenCV)
- Auto-capture when the page is held steady (progress runs around the outline)
- Single or batch mode, torch, tap-to-focus, import from the gallery
- Corner adjustment with a magnifier, auto-detect and full-page reset
- Perspective correction and five looks: Original, Magic (shadow removal + colour boost), Grayscale, B&W, No shadow
- Review: swipe between pages, rotate, reorder, delete, add more, "apply look to all"
- Save as A4 / Letter / fit-to-image PDF, optionally **searchable** (invisible OCR text layer)

**Reader**
- Opens any PDF: from the app, the phone's storage, or "Open with" / share from WhatsApp, Gmail, file managers
- Smooth scrolling with pinch-zoom, double-tap zoom and fling; pages re-render sharply after zooming
- Search with highlights and next/previous, page thumbnails, page slider, go-to-page
- Night reading, resume where you left off, document info
- **Add to home screen**: pin any PDF as its own launcher icon (first page on Wiz yellow) that opens it directly
- Password-protected PDFs (unlocked on the phone; the password is never stored)
- **Extract text** from any page: uses the PDF's own text, or OCR for scanned pages; copy or share

**Sign**
- Sign any PDF with your handwritten signature: photograph it on white paper or import a JPG/PNG; the paper is removed on-device (OpenCV: shadow flattening, Otsu threshold with a soft edge, speck and border clean-up)
- Ink colour: black, blue, red, original or a custom hue; a "clean-up" slider for faint pens or shadows
- Drag, resize and rotate on the page (pinch or the corner handle, snaps to right angles); copy to one page or to **all pages** at the same place and real size
- Signatures are saved privately (`filesDir/signatures`) for reuse
- Saves a new "(signed)" copy: the signature is stamped as a transparent image onto the original pages (PDFBox), so text stays vector and searchable; the original is never modified. Password-protected PDFs stay protected with the same password; PDFs whose author disabled editing are refused

**Library**
- My scans (private storage) with thumbnails, rename, share, save to device, delete
- Recent PDFs opened from elsewhere, with first-page thumbnails
- Search by name

## Engines (all on-device)
| Job | Library | Licence |
|---|---|---|
| Edge detection, warp, filters | OpenCV 4.10 | Apache 2.0 |
| Writing PDFs, text extraction, decryption, signature stamping | PDFBox-Android 2.0.27 | Apache 2.0 |
| Signature background removal | OpenCV 4.10 | Apache 2.0 |
| Text recognition | Google ML Kit Text Recognition (bundled Latin model) | ML Kit terms |
| Page rendering | Android `PdfRenderer` | — |
| Camera | AndroidX CameraX 1.4 | Apache 2.0 |

Documents are processed on the phone and are never uploaded. `INTERNET` / `ACCESS_NETWORK_STATE` are declared for Google components (ML Kit and Play services models, in-app update check) and, in a later release, ads; this version shows no ads and contains no ad SDK (`wiz-ads` 0.3, `--no-sdk`).

## Build

```bash
~/.local/opt/gradle-8.11.1/bin/gradle --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

Gesture tests (real two-finger pinch/scroll on a device or emulator):

```bash
~/.local/opt/gradle-8.11.1/bin/gradle --no-daemon :app:connectedDebugAndroidTest
```

Release APK + AAB (signed with the Wiz keystore when `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` are set; otherwise debug-signed for local testing only):

```bash
~/.local/opt/gradle-8.11.1/bin/gradle --no-daemon :app:assembleRelease :app:bundleRelease
```

Release builds are shrunk with R8 and ship only ARM libraries (about 29 MB APK / 32 MB AAB; Play delivers less per device). Debug builds also include x86_64 for emulators.

GitHub Actions: `.github/workflows/android.yml` builds the signed production APK and AAB on every push to `main` using the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` secrets.

## Privacy
See [privacy-policy.html](privacy-policy.html) (also bundled in the app under Settings → Privacy policy).

## Store assets
- `store-assets/`: Play icon (512), feature graphic (1024×500), 6 framed phone screenshots, logo, and **[PLAY_CONSOLE_GUIDE.md](store-assets/PLAY_CONSOLE_GUIDE.md)** (listing, content rating, Data safety answers, release steps)
- `fastlane/metadata/android/en-US/`: title, short and full description, changelog and images in Play's standard layout
- `tools/store-art.swift`: regenerates the icon, logo and feature graphic (`swift tools/store-art.swift icons store-assets`) and frames screenshots


## Changelog
- **2.0.0 (13)** — Ruby Ink redesign, Paige mascot, Fill & Sign, add text, folders/favourites/sort, book mode, smart names, export (TXT/Word/long image/print), read aloud, shortcuts/tile/widget, 12 languages, edge-to-edge fixes, wiz-ads 0.3 SDK-free.
- 1.5.2 (12) — 16 KB page size fix (OpenCV 4.12.0).
- 1.5.1 (11) — help set the app as the default PDF app.
- 1.5.0 (10) — smart scanner, multi-language OCR, annotate, forms, watermark, QR.
