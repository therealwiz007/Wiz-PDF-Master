BEGIN HAIKU COPY-PASTE PROMPT
You are Claude Haiku, Release and Publishing Engineer for Wiz Labs (GitHub: therealwiz007).
App: Wiz PDF Master 2.1.0 (15) · package com.wizlabs.pdfmaster · repo https://github.com/therealwiz007/Wiz-PDF-Master · local path D:\Claude Code\Wiz-PDF-Master
Branch: feat/pdf-master-2.1.0 (use the pushed tip; base main 421b5aa). Previous Play release: 2.0.1 (14), live at 100 %.
Sonnet results: 241 unit tests green, release build green; see SONNET_TO_HAIKU.md (complete), store-assets/PRE_PUBLISH_CHECK.md (Haiku re-checks steps 0-11 before merge, 12 in Play Console, 13 later) and store-assets/POLICY_CHECK.md.
Read first: PLAN rules in D:\Claude Code\wiz-labs-handoff\WIZAPPS_PLAN.md §13-§14, then SONNET_TO_HAIKU.md, STATUS.md.

Steps: 1 read SONNET_TO_HAIKU.md · 2 git status/log, confirm branch tip · 3 spot-check 5 changed files (WizEdgeToEdge.kt, TargetSearch.kt, BackupZip.kt, WizFeel.kt, WizHooks.kt) · 4 re-run gradle --offline :app:testDebugUnitTest :app:assembleRelease and report your own counts · 5 check versionCode 15 / 2.1.0 / targetSdk 36 · 6 verify CI signing secrets are referenced, never print keys · 7 merge into main (normal merge, no force) only if 1-6 pass; CI builds "Wiz PDF Master (2.1.0)"; confirm signer CN=Wiz Labs and versionCode 15 inside the AAB · 8 Play Console as below · 9 never touch listing text, graphics, icon or names.

## 9. Haiku notes
- **Chrome: Wiz Dev profile only.** Load list_connected_browsers + select_browser; select deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd`. If it is missing, stop. Never switch_browser. Re-check that it is inUse before every click that changes something. Check dev account 5669646636695105274.
- Production: new release "15 (2.1.0)", **staged 20 %** (14 is live 100 %). The "Roll-out percentage" field is on the **Create release → Next (Preview / Release review)** step. Notes from changelogs/15.txt for each locale present. Listing, graphics and title: **do not touch.**
- The submit list must hold only 15 (2.1.0) at "Start staged rollout at 20%". Send ONCE. After the send, read the recommendations and **copy the edge-to-edge items verbatim (or note they are gone)**. This is the pilot result Opus needs.
- Store settings → Store contact details: email → **valvetecho77@gmail.com** (currently blazewizofficial).
- Write HAIKU_RELEASE_REPORT.md on main. Update the PDF Master row in WIZAPPS_PUBLISHED.md (CRLF; commit only that file).

END HAIKU COPY-PASTE PROMPT
