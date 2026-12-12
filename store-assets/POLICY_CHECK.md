# POLICY_CHECK 2.1.0 (15): new features vs Google Play policy (checked against the code, 2026-12-12)
Markers: PASS / FAIL / NOT DONE / NOT TESTED / N/A

| Feature | Policy area | Result |
|---|---|---|
| Back up / restore ZIP (`CreateDocument`/`OpenDocument`) | Permissions + User Data: no storage permission, no upload, user picks the location; restore validates entry names (path traversal guard, size limits, tested) | PASS |
| Send feedback (mailto valvetecho77@gmail.com, app/Android version + device model only, copy + toast fallback) | User Data / Data safety: nothing sent by the app; user sees and edits the mail | PASS |
| Rating prompt (Play In-App Review, 2 saves + 3 active days, 30-day gap, ~600 ms after a save, never with the update card) | Ratings policy: no incentive, no pre-question, no star wording | PASS |
| Update card (wiz-update 1.3, flexible, always dismissible, English text) | Device and Network Abuse: no blocking, Play API only | PASS |
| Share line "Made with Wiz PDF Master" + referrer Play link (Settings switch, ON by default; PDF unchanged, no watermark) | Spam / Deceptive behaviour: user-visible switch, plain text beside the file, no hidden promotion | PASS |
| More Wiz apps rows (market:// + web fallback) | Ads/Promotion: user-initiated links to own apps, no ads | PASS |
| Sounds + vibration | Permissions: `VIBRATE` already declared; sounds only on moments, silent mode respected | PASS |
| Compress to target size | No policy surface | N/A |
| Permissions unchanged (CAMERA, VIBRATE, INTERNET, ACCESS_NETWORK_STATE) | Manifest diff vs 14 = none | PASS |
| Ads | `ENABLED=false`, no ad SDK, no AD_ID | PASS |
| Listing claims | Listing not touched (S8/S9 N/A); changelog 15.txt has no "best/secure/private/offline/faster" claims | PASS |
| Update card text "Smoother and faster" (wiz-update master string, not this app) | Metadata/claims: unmeasured "faster" wording lives in the shared kit | NOT DONE: Opus to reword in the master |
| Data safety / privacy policy | Policy updated (backup, feedback, share line, contact); Data safety answers unchanged (no new data collected or shared); Play Pages copy of the policy must be republished | NOT DONE: Haiku/Opus publish the Pages copy |
