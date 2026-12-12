# Haiku release report: ASO rework, Wiz PDF Master 2.0.1 (14)

Date: 2026-11-28. Branch `redesign/wiz-pdf-master-v2.0.0`. Commits: `692a740` (icon, version), `3dc9c3b` (listing).

## What changed
- Title (all 12 locales) now starts with `Wiz PDF Master`, 27 to 30 characters. en-US: `Wiz PDF Master: Scanner & Sign` (30).
- en-US short description (79/80) and full description (1258/4000) rewritten from the verified feature list. Release notes (en-US) rewritten; unverified shortcuts, quick tile and widget removed from all locales' notes.
- Store and launcher icon: new text-free ink-scan design (`store-assets/icon-512.png`, fastlane `icon.png`, adaptive background/foreground and monochrome XML, static splash). Launcher label is still `PDF Master` (`values/strings.xml`, `app_name`).
- Feature graphic restyled (`store-assets/feature.html` to `feature-graphic-1024x500.png`).
- Version 2.0.1 (14); `README.md` changelog; `changelogs/14.txt` for 12 locales.

## Evidence
- Competitor research: 16 search terms read (titles and ratings); full app pages for the top 8 of "pdf scanner". Table and findings in `ASO_NOTES.md` sections 1 to 2.
- Icon: 3 concepts in `store-assets/icon-concepts-v2/` with `sheet.png` (48/96/192 px, light and dark). Pick: concept A (ink scan), reason in ASO_NOTES section 8.
- Build: `testDebugUnitTest` 182 tests, 0 failures. `assembleRelease` and `bundleRelease` BUILD SUCCESSFUL. AAB 37,173,149 bytes, signer SHA-256 `4E:2E:EA:81…AE:1F:AC` (matches the Wiz Labs upload key).
- Merged manifest: versionCode 14, versionName 2.0.1.

## Statuses
- Git: pushed to origin (`6dccdf9..3dc9c3b`).
- Play Console: **not changed in this pass.** (Update 2026-12-12: 14 (2.0.1) is live at 100 %; 2.1.0 (15) is the next release, see SONNET_TO_HAIKU.md.) Historical text: store listing text, icon, feature graphic and the 14 AAB were not uploaded in that pass.
- Google review result: not known.

## Outstanding
1. Play Console: remove 13 from review, upload 14 AAB (split upload in `play-uploads-v2/`), update title, short, full and graphics for en-US and the 12 translated listings, re-check Ads = No, Data safety, Camera and target audience, submit. Needs user yes (replaces the pending review).
2. Screenshots: 8 frame restyles and hi-IN set not recaptured. Old screenshots still in repo.
3. Competitor research: top 8 for the other 15 terms, and icon and screenshot inspection on competitor pages, not done.
4. Other 10 locales: full description and release notes not re-translated; titles and short descriptions updated only for the title.
5. Animated splash (`ic_splash.xml`), shortcut icons, tile and widget art keep the 2.0.0 ruby art.
6. Icon concept sheet does not include competitor icons (not inspected).
7. Measurement plan and two experiments are written in `ASO_NOTES.md` sections 9 and 10; no experiment started.
