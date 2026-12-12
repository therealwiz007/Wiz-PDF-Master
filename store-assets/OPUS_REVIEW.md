# Opus review: Wiz PDF Master 2.1.0 (15), 2026-12-12

Verdict: **CLEARED for Haiku publish** (Production, staged 20 %).

- POLICY_CHECK: the backup goes through the user-picked SAF location only, the rating prompt has no incentive, the share line has a switch and never changes the PDF (no watermark, so the listing promise holds), and permissions are unchanged. The Data safety form is **unchanged**. PASS.
- Changelog 15.txt: claims match the code; no "faster/best/secure/offline".
- **Opus edit:** the wiz-update card body changed from "Smoother and faster. Takes a few seconds." to "New fixes and features. Takes a few seconds." (unmeasured claim), in the master `D:\Claude Code\wiz-update` and this app. Other apps get it at their next sync.
- **Edge-to-edge pilot:** the release dex has 0 setStatusBarColor/setNavigationBarColor/cutout callers and no EdgeToEdge classes. Haiku must copy Play's recommendations verbatim after upload; that is the pilot result.
- Idle CPU on Home 5.3 % → 0.0 %. largeHeap removed (34-page scan + 133-page merge, no OOM). Install size about 56.6 → 42.4 MB.

Accepted debt (fix planned 2.2.0): material-icons-extended kept (R8 strips unused icons), the AGP 9 / optimized resource shrinking R8 item, OpenCV + ML Kit size, the measured baseline profile, the emotion sheet recording. NOT TESTED: API < 35 bar icons, API 36, TalkBack, tablet, real sound/haptic feel, a low-RAM phone. These go on the 2.2.0 phone pass.
