# ASO notes: Wiz PDF Master listing rework

Date: 2026-11-28. Method: Play Store web search and app pages, Chrome, India (English) storefront. Pages read with page text on 2026-11-28. Only what the pages showed is recorded here.

## 1. Research scope

- Search terms checked (top results on the first page, titles and ratings): pdf scanner, document scanner, scan to pdf, sign pdf, pdf reader, fill pdf form, ocr scanner, merge pdf, compress pdf, id card scanner, pdf to jpg, image to pdf, scanner no watermark, camscanner alternative, pdf editor, qr scanner. All 16 were read.
- Full app pages (short line, install band, ads/IAP flags, data-safety line) read for the top 8 of **pdf scanner**: Document Scanner - PDF Creator (LUFICK), PDF Scanner - ACE Scanner (QR Code Scanner.), OKEN - CamScanner (CAMBYTE), Adobe Scan (Adobe), Clear Scan (Indy Mobile), TapScanner (Tap AI), Genius Scan (The Grizzly Labs), iLovePDF.
- **Not done**: the top 8 for every other term (full pages), the other locales (es-419, pt-BR, hi-IN) search pages, and the screenshot and icon review on each page. Those are open items in section 7.

## 2. Competitor evidence (top 8, pdf scanner)

| App (as shown) | Title pattern | Short line (as shown) | Rating / band | Ads / IAP | Data safety line |
|---|---|---|---|---|---|
| Document Scanner - PDF Creator | generic + "PDF Creator" | "Document Scanner(DocScanner) and PDF Creator App to scan documents on the fly" | 4.6 / 100M+ | Contains ads, IAP | Device IDs shared |
| PDF Scanner - ACE Scanner | brand + "PDF Scanner" | "Convert documents and photos into PDF easily with Doc Scanner & Photo Scanner." | 4.8 / 50M+ | Contains ads, IAP | App activity, device IDs |
| Image to PDF - PDF Maker | keyword + brand | (not read) | 4.8 / 100M+ | Contains ads, IAP | (not read) |
| OKEN - CamScanner, PDF scanner | brand + "CamScanner" | "AI pdf scanner for pdf maker, scanner app for documents & QR code" | 4.7 / 50M+ | Contains ads | No data shared |
| Adobe Scan: PDF & Doc Scanner | brand + "PDF & Doc Scanner" | "This PDF maker and document scanner gives you clean, readable files with a scan." | 4.6 / 100M+ | IAP | App info shared |
| Clear Scan - PDF Scanner App | generic + "PDF Scanner App" | "Scan images into PDF Documents using mobile camera with high quality" | 4.6 / 10M+ | Contains ads, IAP | Location, app activity |
| TapScanner (PDF Scanner app) | keyword + brand | "AI-powered document scanner with auto enhance for perfect PDFs." | 4.5 / 100M+ | Contains ads, IAP | No data shared |
| Genius Scan - PDF Scanner | brand + "PDF Scanner" | (not read) | 4.6 / 10M+ | IAP | App info shared |
| iLovePDF: PDF Editor & Scanner | brand + tools | "PDF Tools. Sign, edit and convert PDF" | 4.6 / 10M+ | IAP | No data shared |

Other evidence on these pages:
- Recurring user complaints: subscription charges and refunds that get no reply (TapScanner, ACE, Adobe); ads on every tap (ACE, OKEN); watermark and export gated behind payment (ACE, Tap); auto-capture takes random frames (Adobe); OCR fails on blurred scans (iLovePDF).
- Many top pages push a free trial, a paid tier, or ads in the first screen. Almost none say "no subscription" or "no account" in the short line.
- Titles of the top apps are mostly generic keywords plus a brand (for example "Document Scanner - PDF Creator", "PDF Scanner app - TapScanner"). "Free" appears in several short lines. Our listing avoids "free" in the title by rule.
- Brand names in titles are common (Adobe, CamScanner, iLovePDF). "Wiz" is not a known rival name.

## 3. Keyword map (target set, en-US)

| Keyword | Intent | Competitiveness (titles on the search pages) | Where it goes |
|---|---|---|---|
| pdf scanner | scan | high (in many titles) | title, short, full |
| scanner | scan | high | title |
| document scanner | scan | high | full, caption |
| scan to pdf | scan | medium (in short lines) | short, full |
| sign pdf / sign | sign | medium | title, short, full |
| fill forms | fill | low-medium | short, full |
| ocr | tools | medium | short, full |
| merge pdf | tools | high in titles | full |
| compress pdf | tools | medium | full |
| id card scan | scan | low-medium | full, caption |
| pdf to jpg | tools | low | full |
| image to pdf | tools | medium | full |
| no watermark | differentiator | low in titles, present in some short lines | short, full |
| no account / no subscription | differentiator | low | short, full |
| pdf reader | read | high | full |
| read aloud | read | low | full |

## 4. Gap analysis (claims we can make truthfully)

Claims from the verified list in `HAIKU_ASO_REWORK.md` section 6 only. Not yet verified on a device, so not in headlines: book mode capture, print, long image, shortcuts, quick tile, widget.

- **No watermark, no account, no subscription, files stay on the phone.** Few top short lines say this; several top apps gate export or add ads.
- **12 languages.** Rivals rarely say how many UI languages.
- **Hindi and other OCR scripts** (Devanagari, Chinese, Japanese, Korean) through Google Play services components, as stated in the verified list.
- **Fill & Sign with saved details**, signature on one or all pages.
- **ID card scan, QR and barcode scan** in one app.
- **Read aloud, folders and favourites, reader night mode.**

Not claimed: "best", "#1", "top", "free" in the title, "100% offline", "unlimited", "no ads" as a promise. The build shows ads slots that render nothing; say "no ads are shown in this version" only.

## 5. Visual gap analysis

- **Not yet done:** icons and screenshots on the competitor pages were not inspected visually in this pass (page text only). The colour and style claims for rivals are open until that is done. Do not treat them as evidence.
- Our differentiation: ruby `#D61F56` on ink `#14111A`, text-free icon with a page, beam and swoosh (see section 6), and a mascot (Paige) in the feature graphic.

## 6. Title, short and icon decisions

- **Title (en-US): `Wiz PDF Master: Scanner & Sign`** (30 characters). Rationale: brand first (rule), then the two highest-intent keywords (scanner, sign). Candidate `Wiz PDF Master: PDF Scanner` (27) was not chosen because "PDF Scanner" is in the title of most top apps, which makes it hard to stand out; "Scanner & Sign" also covers the sign keyword.
- **Short (en-US):** see `fastlane/metadata/android/en-US/short_description.txt` after regeneration. Two variants tested on paper: "Scan to PDF, sign & fill forms, OCR. No watermark, no account, no subscription." (keep if <= 80) and "Scan to PDF, sign and fill forms with OCR. No watermark, no account." Chosen: the variant that fits 80 characters and carries the three differentiators.
- **Icon:** see section 8 once the concepts are rendered. Rule: text-free; launcher label stays "PDF Master".

## 7. Not done in this pass (open items)

- Research on the other 8 top results per term and the other locales.
- The new icon direction is not yet picked by the 48 px test (concept sheet pending).
- Full descriptions for the 10 non-English locales are not re-translated in this pass; they keep the 2.0.0 text and are flagged in `store-assets/LISTING_COUNTS.md`.
- Screenshots (8 frame restyles and the hi-IN set) not recaptured in this pass.

## 8. Icon concepts and pick

(filled in after rendering `store-assets/icon-concepts-v2/`)

## 9. Four-week measurement plan

Record on day 0, 7, 14 and 28 after the new listing is live (Play Console > Statistics > Store listing acquisition):

- Impressions and store-listing visitors.
- Install conversion rate.
- Rank for the 12 target keywords (search each term in Play and note the position).
- Crash rate and ANR rate (Android vitals) to confirm no regression.

## 10. Prepared store listing experiments (not started)

1. **Icon A/B**: current 2.0.0 icon vs the chosen v2 icon. Hypothesis: the v2 icon gets higher store-listing conversion. Start only after the user says yes.
2. **Short description A/B**: "Scan to PDF, sign & fill forms, OCR. No watermark, no account, no subscription." vs the variant leading with "PDF scanner". Start only after the user says yes.

No experiment is running on the production listing.
