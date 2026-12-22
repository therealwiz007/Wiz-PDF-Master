# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## 2.2.0 (16) release: function + size release (necessary-only; no Standard row picked beyond S10, met rows re-checked, not rebuilt)
Branch feat/pdfmaster-2.2.0 from aso/keyword-round-2026-12-20 @ ea79641 (that branch holds only fastlane text). Evidence: `store-assets/evidence/measurements-2.2.0.md`, `feature-matrix-2.2.0.md`, `scan-golden-2.2.0.md`.

## Step 0. Run (§0)
- Coordinator steps. **N/A**: coordinator-level (one Sonnet subagent)
## Step 1. Repo and version (§3, §4)
- Branch + SHA, no force-push, nothing secret. **PASS**: pushed branch, no keys / local.properties committed
- versionCode +1 and versionName, README, changelogs <=500. **PASS**: 16 / 2.2.0; README; changelogs/16.txt in 12 locales (max 305 chars, `LISTING_COUNTS.md`)
## Step 2. Build and signing (§4)
- Release build + tests. **PASS**: `testDebugUnitTest assembleDebug bundleRelease assembleRelease` green offline; 241 tests, 0 failed; AAB 28.27 MB, release APK 47.0 MB
- Signing. **NOT TESTED**: local build is debug-signed (no KEYSTORE_FILE); Haiku verifies signer CN=Wiz Labs on the CI AAB
## Step 3. Wiz Standard (§2.0)
- Regular update, S10 always in. **PASS**: S10 version + changelog + privacy unchanged (no new data). Met rows S1-S9, S11, S12: not touched by this diff (no regression expected; Home launch + onboarding render checked on release build). Remaining rows stay in Standard debt as in 2.1.0
## Step 4-7. Gates, visual, words, brand
- **N/A**: no screen redesign. Only change in UI: two chip rows (100/200/500 KB, 1/2/5 MB) in Compress > Exact size; **NOT TESTED visually on the emulator** (needs a PDF source in the picker; compiled and used existing WizChip/strings x_kb x_mb)
- Hard-coded strings: none added (chips reuse `x_kb`/`x_mb`; English What's new updated, other locales fall back as before)
## Step 8. Store art (§12.4)
- **N/A**: user rule: no screenshot / icon / feature-graphic changes for this release
## Step 9. Growth + listing
- Listing text: only en-US + hi-IN from the ASO round (already on this branch). `LISTING_COUNTS.md` refreshed. **PASS**
- Offline claims in listing/app: Latin OCR now comes from the Play-services model. **PASS with risk**: scanning/signing/filling/compressing work without internet; the OCR text layer needs Play to have fetched the model once (asked right after install via manifest meta-data). Opus decides whether to soften "offline" wording
## Step 10. Privacy + Play forms (§13.1)
- No new permission (CAMERA, VIBRATE, INTERNET, ACCESS_NETWORK_STATE), no new data; policy unchanged. **PASS**. Data safety unchanged
- `blazewizofficial` in app, fastlane, privacy-policy: 0 (only old docs HAIKU_RELEASE_REPORT.md / old prompt). **PASS**
## Step 11. Testing (§14)
- Unit tests. **PASS**: 241 green
- Emulator API 35: versions logged each install (debug `lastUpdateTime=2026-12-22 23:29:16`, `23:30:10`, `23:31:12`; release `23:33:55`: all `versionCode=16 versionName=2.2.0`). Scan golden set 5/5 PASS (evidence). Release cold start 5x no crash (667-1016 ms, fresh install). **PASS**
- OCR with the Play-services Latin model succeeding. **NOT TESTED**: model does not download on the emulator; failure path (no crash, scan saved without text layer) proven. Needs a real phone before >20 % rollout
- Compress chips visual, API 26, tablet, font 2.0, RTL, airplane, low-RAM phone. **NOT TESTED**
- Edge-to-edge: no code touched; grep of setStatusBarColor etc. unchanged from 2.1.0. **PASS (unchanged)**
- Native debug symbols: **NOT DONE**: set `debugSymbolLevel=FULL`, but the AAB holds none (libs are stripped prebuilts) so Haiku has nothing to upload
## Step 12-13. Play Console, after release
- **NOT DONE**: Haiku steps. See HAIKU_COPY_PASTE_PROMPT.md

## Changelog of this checklist
- 2026-12-12: Step 1: contact email valvetecho77@gmail.com in every app (user).
- 2026-12-12: S5: Play edge-to-edge findings (both items) must be 0; APK-level grep (user rule).
- 2026-12-11: Step 1: emulator installed-version check (dumpsys) before every test/shot (user rule).
- 2026-12-05: created from the plan (S1–S10 + S2h, screen craft, landmarks, Play Console findings); S6 split into S6a/S6b/S6c; update popup English only; Step 0 one-session run.
- 2026-12-05: plan optimised for millions of installs: S11 retention, S12 share + family, premium bar, Wiz Kit, read map, niche ≥15/20, large screens, LiveOps + A/B; lines shortened to pointers; section numbers updated.
- 2026-12-05: S6c rating: 30-day gap, per-app success tier (5 / 2), "Send feedback" row. Step 3 tiered (Full release = all rows, regular update = 1–3 rows + S10, debt forces a Full after 3). Step 13 KPI pull by Haiku every 7 days.
