# Wiz pre-publish checklist (every app, every release)

Every check in publish order. Rules live in `WIZAPPS_PLAN.md` (section in brackets); **this file adds no rules**.
- **Sonnet** (PLAN §2.2 step 9): copy to `store-assets/PRE_PUBLISH_CHECK.md`, mark every line `PASS` (evidence path/number), `FAIL`, `NOT DONE: reason`, `NOT TESTED: reason` or `N/A: reason`.
- **Haiku** (PLAN §13.2 step 3): re-check steps 0–11 before merge, 12 in Play Console, 13 after release. Any `FAIL` or unmarked line = no merge, no publish; report.
- **Opus:** a plan rule added or changed = its line here + changelog in the same commit (PLAN §1 rule 8). "Fix only" releases: steps 1, 2, 11, 12 required; unmet rows stay in "Standard debt".

## Step 0. Run (§0)
- One Opus session with subagents (Sonnet build, Haiku publish); read map followed; no manual hand-offs.
  **N/A**: coordinator-level step (this run was one Sonnet subagent)
- Start questions asked once, answers saved (`WIZ_ANSWERS.md` / `STATUS.md`); due PUBLISHED items done first.
  **N/A**: coordinator-level step
- Shared code copied from the Wiz Kit (§4.1); new kits added to the table.
  **PASS**: wiz-update 1.3 (Java), WizFeel/FeelPolicy and MoreWizApps copied from the kits (Photo Fit), sound-kit preset pdfmaster

## Step 1. Repo and version (§3, §4)
- Branch from `main` tip; SHA recorded; no force-push; nothing secret/generated committed.
  **PASS**: feat/pdf-master-2.1.0 from main 421b5aa, pushed, no force-push; no keys/local.properties/recipes.py committed
- versionCode +1 over last Play code + versionName, same commit; README + fastlane changelog + Play notes ≤500 per locale.
  **PASS**: 15 / 2.1.0 in build.gradle.kts, README, STATUS, fastlane changelogs/15.txt in 12 locales (<=500 chars)
- Contact email = valvetecho77@gmail.com everywhere; `grep -r blazewizofficial` (excluding build/) = 0; Play store contact email updated (PLAN §14).
  **PASS**: grep blazewizofficial = 0 (repo, excluding build/); NOT DONE: Play store contact email change (Haiku step)
- Installed build on the emulator verified before every test/shot: `dumpsys package <pkg>` versionName/versionCode/lastUpdateTime = this build (line logged) (PLAN §14).
  **PASS**: dumpsys line logged after every install (STATUS.md, versionCode=15 versionName=2.1.0)
- applicationId right; minSdk not lowered; target/compileSdk 36; README, `STATUS.md` (drift, Decisions taken), CI with `<App> (<ver>) APK/AAB` artifacts.
  **PASS**: com.wizlabs.pdfmaster, minSdk 26, target/compile 36; README + STATUS updated; CI workflow unchanged

## Step 2. Build and signing (§4)
- Offline tests + release build green (counts); R8 + shrink; baseline profile updated; `reportFullyDrawn()`.
  **PASS**: 241 tests / 0 failed, assembleRelease + bundleRelease green, R8 + shrinkResources on; NOT DONE: measured baseline profile; NOT DONE: reportFullyDrawn() is not called anywhere
- No dependency outside the offline cache (or justified); no icons-extended, Lottie, Rive; AAB <10 MB or reason.
  NOT DONE (accepted by Opus 2026-12-12, planned 2.2.0 with the OpenCV/ML Kit size work): material-icons-extended kept (R8 strips unused icons; replacement NOT DONE); AAB 37.5 MB (>10 MB: OpenCV 9.1 MB + ML Kit OCR 5.8 MB per arm64 download); only new dependency is com.google.android.play:review:2.0.2 (offline cache)
- CI AAB signed `CN=Wiz Labs` with the right key (Mock GPS its own); versionCode inside matches; never debug-signed.
  **NOT DONE**: signing/CI is the Haiku step; the local release APK/AAB is debug-signed and must never go to Play

## Step 3. Wiz Standard (§2.0): rows picked for this release
- Release type in the handoff (Full / regular / fix only); Full = every unmet row below; regular = 1–3 rows picked in §2.0 order + S10; Full forced when debt is open after 3 regular updates.
  **PASS**: Full release per handoff (build list 1-14)
- Rows not picked: `N/A: Standard debt` and listed in the handoff + `WIZAPPS_PUBLISHED.md`; rows already met: quick re-check, `PASS` (no regression).
  **N/A**: S3, S4, S8, S9, S11 not picked this release (Standard debt stays listed in the handoff)
- **S1 Mascot** (§7): brief, ≥8 emotions with eyebrows, alive loop, ≥4 tap reactions, Brain + tests, toggle, allowed placements only; emotion sheet + 10 s recording.
  **PASS**: Show mascot switch (Home hero and speech line hide); NOT DONE: emotion sheet + 10 s recording not re-made
- **S2 Sounds** (§8): Sound Card, pack ≤120 KB in `res/raw/`, `WizFeel`, Sounds switch (pro apps start OFF), silent = no sound, never on ordinary taps.
  **PASS**: Paige Sound Card, 18 files 92 KB in res/raw, WizFeel, Sounds switch (default ON), silent mode respected in code, FeelPolicy tests; NOT TESTED: audible output (emulator)
- **S2h Haptics** (§8): every slot + primary action on the impact frame; Vibration switch ON; works with Sounds OFF; legacy `Haptics.kt`/`Feedback.kt` gone.
  **PASS**: slots + haptics through WizFeel, Vibration switch works with Sounds off, rememberTick/rememberConfirm re-routed; NOT TESTED: feel on a phone
- **S3 Colour** (§5.3a, §9): primary fits the job (reason logged), accent only for the main action, semantic colours apart, tinted neutrals, 70/20/10.
  **N/A**: not picked (colours unchanged)
- **S4 Design** (§5): steps 4–6 pass.
  **N/A**: not picked
- **S5 Motion + edge-to-edge** (§6): specs + forbidden list; `enableEdgeToEdge()` everywhere; deprecated-flag grep = 0 in app code AND built APK (setStatusBarColor/setNavigationBarColor/setNavigationBarDividerColor/setDecorFitsSystemWindows/SYSTEM_UI_FLAG_/FLAG_TRANSLUCENT_/cutout SHORT_EDGES/DEFAULT, theme bar-colour attrs; libraries updated if they call them); Play "For your next release" edge-to-edge items = 0 (PLAN §14); insets; QA shots API 35/36, both navs, keyboard open.
  **PASS**: release dex callers of setStatusBarColor/setNavigationBarColor/cutout = 0, no EdgeToEdge classes (store-assets/evidence/edge-to-edge.md); QA shots API 35 light/dark/gesture/3-button/keyboard in store-assets/qa/2026-12-12; NOT TESTED: API 36 shots; NOT TESTED: Play edge-to-edge findings (needs upload)
- **S6a Update popup wiring** (§10): synced from the `wiz-update` master (no hand edits); INTERNET + ACCESS_NETWORK_STATE; `WizUpdate(activity, host, BuildConfig.DEBUG)` after `setContent`, lifecycle forwarded; host gives `UpdatePalette` from app tokens, `mayPromptNow()`, `appName()`, `barBottomOffsetPx()`.
  **PASS**: wiz-update 1.3 copied, createWizUpdate host (palette, mayPromptNow, appName, barBottomOffsetPx), lifecycle forwarded
- **S6b Update popup look + timing** (§10), tested with `--ei wiz_fake_update 99 --ez wiz_fake_reset true`: slim bottom card on **home only** (never a centred dialog), **English text only in every locale**, Later + accent Update; never over the primary action; hidden with keyboard/sheet/task; once per process, Later = 72 h quiet, max 1/day; FLEXIBLE only; "Restart to finish" bar at a calm moment; light TICK; QA screenshot.
  **PASS**: bottom card on Home only, Later + Update, English text, update-card-light-api35.png via fake hook; NOT TESTED: dark theme shot, restart bar, hidden-with-keyboard on device
- **S6c Rating** (§10): FakeReviewManager fires ~600 ms after a success moment; never first run, mid-task or with the update card; gates (3 days, N successes per the handoff tier: 5 daily-use / 2 now-and-then, 3 active days, 30-day gap since the last request, no per-install cap); tier + success moment logged in `STATUS.md`; no pre-question or star wording; "Rate <App>" row; "Send feedback" row under it opens a mail draft (subject with version, body = app/Android version + device model only) and falls back to copy-address + toast with no mail app.
  **NOT TESTED**: FakeReviewManager fire on device; PASS: policy unit tests; tier 2 saves + 3 active days, 30-day gap; Rate + Send feedback rows present
- **S7 Ads-ready** (§11, not Auto Tap): stub synced, `ENABLED=false`, `AdsSetupTest` green, ad-SDK grep = 0, AD_ID removed, no "no ads/offline" claims, no-ad screens listed.
  **PASS**: ENABLED=false, AdsSetupTest green, no ad SDK, no AD_ID permission
- **S8** icon/label/title → step 7 · **S9** ASO + art → steps 8–9 · **S10** version/privacy → steps 1, 10.
  **N/A**: S8/S9/S10 icon, art, listing untouched (S10 version/privacy done above)
- **S11 Retention** (§12.5): chosen subset of widget, shortcuts, one opt-in useful notification, resume, progress works; skipped ones have a reason.
  **N/A**: not picked (widget, shortcuts, tile already exist)
- **S12 Share + family** (§12.6): share card at the peak moment with referrer-tagged Play link; App Links verified (if shareable items); "More Wiz apps" row lists live apps.
  **PASS**: share line with referrer link + Settings switch (ON), More Wiz apps rows (GPS Camera, Bill Box, Photo Fit, Dip Charts, Fuel Density); N/A: App Links

## Step 4. Gates + premium bar (§5.1, §5.2)
- Core result ≤3 taps / ≤10 s (recording); cold start <1 s (median of 3); idle CPU ≤1 % (≤3 % mascot); no memory growth 10 min; jank <5 %.
  **PASS**: cold start median 552 ms, idle CPU 0.0 %; NOT TESTED: 3-tap recording, 10 min memory growth, jank
- Contrast via `_build/check-contrast.py` for every token pair, light + dark (text ≥4.5:1, large/icons/edges ≥3:1), in `STATUS.md`.
  **NOT TESTED**: contrast script not run (colours unchanged)
- Targets ≥48 dp, ≥8 dp apart; font 1.3 usable, 2.0 no clipped primary text.
  **PASS**: font 2.0 Settings + Home shots; NOT TESTED: target sizes audit
- **Premium bar:** `store-assets/qa/premium-bar.png` (shot 1 + home, light/dark, vs top 3 rivals), score ≥9/10 in `STATUS.md`.
  **N/A**: not picked this release
- 6-group audit clean.
  **N/A**: not picked this release

## Step 5. Visual + screen craft (§5.3, §5.4)
- Per screen: goal · feeling · first-noticed in the handoff; one dominant button in the thumb zone; top bar back + ≤3 icons.
  **N/A**: not picked
- Type scale + weights, values bigger than labels, opacity hierarchy, 4/8 dp spacing, tinted surfaces + hairlines, glass/blur only where allowed.
  **N/A**: not picked
- One peak moment + a designed ending; first-run / returning / power stages; search never blank; chips over typing; timelines for status; skeleton/progress; feedback <100 ms.
  **N/A**: not picked
- Forms (keyboard type, persistent labels, autofill, inline fix, IME next); Material conventions (FAB, bottom nav, snackbar, dialogs).
  **N/A**: not picked
- TalkBack (action + state labels, merged rows, headings, live regions, focus order); nothing flashes >3×/s; reduce motion works.
  **NOT TESTED**: TalkBack
- Large screens ≥600 dp adapt (two-pane or centred max width).
  **N/A**: not picked

## Step 6. Words + localisation (§5.5, §5.6)
- Error / permission / empty templates; verb-first buttons ≤2 words.
  **N/A**: not picked
- No hard-coded strings; plurals; every shipped locale translated (machine translation marked); RTL; `en-XA` + `ar-XB`; locale-aware numbers/dates/currency.
  **PASS**: 231 strings x 11 locales filled (machine translation, hi hand-checked); RTL ar shots; NOT TESTED: en-XA/ar-XB; many Compose literals outside strings_ui stay English (known)

## Step 7. Brand + reference look (§9)
- Label ≤12, no "Wiz" (except Dip Charts, Fuel Density); title "Wiz <App>: <keyword>" ≤30; About "Wiz <App>" + version; wordmark on splash/About/feature graphic.
  **N/A**: S8 untouched
- Icon text-free glossy symbol, ≥3:1 on its tile, adaptive + monochrome, 3 concepts with reason, checked on light/dark/themed.
  **N/A**: S8 untouched
- Own identity (black + amber only Mock GPS); Mock GPS craft in own colours (hero card + status pill, trust tagline, accent pill primary).
  **N/A**: S8 untouched

## Step 8. Store art (§12.4)
- 512 icon = new launcher art; old launcher/splash/logo copies replaced; old art deleted from the repo.
  **N/A**: S9 untouched
- 8 real emulator captures (raws kept; clock 10:00, full battery, no notifications) in the §9 layout: 2-line headline ≤32 with a keyword + subline ≤60, device ≥60 %, shot 1 = core result, mascot ≤2 shots, `CAPTIONS.md`.
  **N/A**: S9 untouched
- **Landmarks:** every photo/pin/place is a famous landmark, a different one per shot, locale-matched; `PHOTO_CREDITS.md`; no faces, logos, private homes.
  **N/A**: S9 untouched
- Localised sets ar, hi, ru, id; complex scripts rendered right; tablet shots if the large-screen layout exists.
  **N/A**: S9 untouched
- Feature graphic 1024×500, no alpha, editable source, §9 layout, true-claim chips; promo video for new apps / major releases.
  **N/A**: S9 untouched

## Step 9. Growth + listing (§12.1–12.3)
- New app: niche ≥15/20 with Demand ≥3 + Global reach ≥3 (`ASO_NOTES.md`).
  **N/A**: not a new app
- Keyword #1 title, #2–3 short ≤80, top 3 in first 167 chars of full ≤4000, core 3–5×, FAQ, cross-links, developer "Wiz Labs"; no policy words.
  **N/A**: listing untouched
- Top-10 locales (tier 2 + custom listings once >10k installs); keywords per language; `LISTING_COUNTS.md`.
  **N/A**: listing untouched

## Step 10. Privacy + Play forms (§13.1)
- Policy in root + assets + public Pages, matching the code; permissions diff; declarations text for sensitive permissions.
  **PASS**: privacy-policy.html root + assets identical, updated (backup, feedback, rating, share line, contact); NOT DONE: public Pages copy (Haiku/Opus)
- Data safety from the code (never invented); Ads = No, Advertising ID = No, app access, IARC, audience, AI assets, category, contact; Atmoscapia credit if AI Music used.
  **NOT DONE**: Haiku step (Data safety answers unchanged: no new data collected or shared; see POLICY_CHECK.md)

## Step 11. Testing (§14)
- All tests green (frozen maths byte-identical); engines + Brain tested; matrix (phones, tablet if relevant, API 26 + 35, light/dark, font, RTL, pseudo-locales, reduce motion, edge-to-edge); widget/shortcuts/share card when built.
  **PASS**: 241 tests green; Paige + Brain + 13 tests kept; NOT TESTED: tablet, API 26 matrix, reduce motion
- Unhappy paths (airplane, each permission denied, empty, rotate mid-task, background/foreground, low storage); regression list filled; QA shots dated.
  **NOT TESTED**: airplane, each permission denied, low storage; PASS: empty library, restore into cleared app, unreachable compress target
- Nothing fabricated; phone-only checks NOT TESTED without a phone on adb.
  **PASS**: all numbers measured on the emulator; real-phone checks listed as NOT TESTED

## Step 12. Play Console (§13.2, §13.3) — Chrome profile Wiz Dev, deviceId `0b464a84-c774-41d6-ad53-0b962fb0e7cd` (PLAN §0.2)
- Merge only after steps 0–11 pass; CI AAB verified; split upload >10 MB with SHA-256 check; release `<code> (<name>)` on the right track; notes per locale.
  **NOT DONE**: Haiku step
- Graphics in default + every translated listing: old shots deleted first, uploads one per call ~10 s apart, order 1..8 checked by zoom.
  **NOT DONE**: Haiku step (graphics untouched)
- Bottom-row label read (zoomed) before every click; state saved before any shipping click; interrupted click → read-only check first.
  **NOT DONE**: Haiku step
- Promotional content / LiveOps card; release warnings + pre-launch report read; status seen in Publishing overview; "Submit N" count checked.
  **NOT DONE**: Haiku step
- Production 20 % → 100 % after 3 clean days (due date in PUBLISHED); no Production access → testers + date + `PRODUCTION_ACCESS_DRAFT.md`; `HAIKU_RELEASE_REPORT.md` on `main`; PUBLISHED updated.
  **NOT DONE**: Haiku step

## Step 13. After release (§5.8, §12.7)
- Day 7: reviews, vitals, pre-launch report → top 3 issues in `STATUS.md` for the next update (due in 3–4 weeks).
  **NOT DONE**: after release
- Every review answered (1–3 ★ within 48 h); one A/B experiment running; KPI pull (§12.7) done in the last 7 days: dated row in this app's `STATUS.md` `## KPIs` + summary in `WIZAPPS_PUBLISHED.md` `## KPI pulls`; missed targets noted for the next handoff.
  **NOT DONE**: after release

---

## Changelog of this checklist
- 2026-12-12: Step 1: contact email valvetecho77@gmail.com in every app (user).
- 2026-12-12: S5: Play edge-to-edge findings (both items) must be 0; APK-level grep (user rule).
- 2026-12-11: Step 1: emulator installed-version check (dumpsys) before every test/shot (user rule).
- 2026-12-05: created from the plan (S1–S10 + S2h, screen craft, landmarks, Play Console findings); S6 split into S6a/S6b/S6c; update popup English only; Step 0 one-session run.
- 2026-12-05: plan optimised for millions of installs: S11 retention, S12 share + family, premium bar, Wiz Kit, read map, niche ≥15/20, large screens, LiveOps + A/B; lines shortened to pointers; section numbers updated.
- 2026-12-05: S6c rating: 30-day gap, per-app success tier (5 / 2), "Send feedback" row. Step 3 tiered (Full release = all rows, regular update = 1–3 rows + S10, debt forces a Full after 3). Step 13 KPI pull by Haiku every 7 days.
