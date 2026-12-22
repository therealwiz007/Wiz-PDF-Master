# Haiku release report: Wiz PDF Master 2.2.0 (16), 2026-12-23
- Merge: feat/pdfmaster-2.2.0 (74db0ba, based on aso/keyword-round-2026-12-20) → main 5c3cfcd. CI run 51138053767 success.
- AAB: Wiz PDF Master (2.2.0).aab 28,267,263 B, SHA-256 EA8AF77F6AA5740BCBF8AAEF0D5FDB5CA72D94DFD7C4A1E340AB2858A82B0A2A, signer CN=Wiz Labs, versionCode 16 / 2.2.0.
- Play: Production release "16 (2.2.0)" staged 20 %, notes en-US + hi-IN, SENT for review 2026-12-23 ("Changes in review"). Before: 15 (2.1.0) live 100 %, 178 countries. Upload via split/join (first assignment stuck, then added from library).
- Listing: en-US + hi-IN title/short/full already equal to fastlane (no push). No graphics changes.
- Preview: 1 warning, no native debug symbols (none exist: prebuilt stripped libs). Pre-launch report, edge-to-edge and per-device size not yet available.
- HOLD at 20 %: do not raise to 100 % until OCR (Play-services Latin model, `play-services-mlkit-text-recognition:19.0.1`) is verified on a real phone (scan a page, search a word). Rollback: gradle line back to `com.google.mlkit:text-recognition:16.0.1`.
- Written by Opus from the Haiku run's verified facts (the Haiku shell gate blocked its commit).
