# Evidence progress â€” 28 November 2026

**Added: 30**, **Partial: 5**, **Pending: 0**, **Missing: 7**, **Deferred: 1**. Total: 43 checklist items. These counts track evidence coverage, not app completion or clinical accuracy.

Added = requested evidence is present with its stated scope. Partial = some evidence exists but part of the requested experiment is missing. Pending = local media/selection/publication decision required. Missing = not recovered or not measured. Deferred = explicitly excluded by the user from current work.

| ID | Module | Evidence requested | Status | Evidence / next action |
|---|---|---|---|---|
| KC01 | Keratoconus | Original Placido photographs | Added | keratoconus/originals/README.md: three supplied full-resolution photos. Exact pairing to supplied reports is not byte-verified. |
| KC02 | Keratoconus | Segmented ring images | Added | overall/offline-tests/keratoconus-processing-airplane.jpg: coloured ring overlay during processing. Raw label mask is not supplied. |
| KC03 | Keratoconus | Detected ring counts | Added | keratoconus/Three-photo-comparison.json |
| KC04 | Keratoconus | Axial and tangential maps | Added | Reference comparison and keratoconus/screenshots/README.md phone maps; assumed geometry. |
| KC05 | Keratoconus | Fit RMS and relative residual | Added | keratoconus/Three-photo-comparison.json; saved-mask replay. |
| KC06 | Keratoconus | Surface-point counts | Added | keratoconus/Three-photo-comparison.json |
| KC07 | Keratoconus | Pass/Retake quality assessment | Added | keratoconus/Three-photo-comparison.md; two pass / one flagged replay. |
| KC08 | Keratoconus | Processing time | Partial | Historical phone times included; same-build benchmark missing. |
| KC09 | Keratoconus | Desktop versus Android maps | Added | keratoconus/smartkc-reference-comparison.csv; rendered-rank comparison only. |
| KC10 | Keratoconus | Original exported report ZIPs | Added | keratoconus/phone-exports/README.md: three complete 0.9.4 ZIPs, 11 members each, original bytes and CRC verified. |
| DE01 | Dry eye | Original Placido videos | Added | dry-eye/original-video/dryeyesproof2.mp4: source SHA-256 matches the 0.9.18 report and 6.625-second result. |
| DE02 | Dry eye | Ring segmentation results | Partial | 0.9.18 anchor ring count and aligned crops included; no separate segmentation label image in supplied ZIP. |
| DE03 | Dry eye | Blink timestamps | Added | dry-eye/similarity-0917/report.json; candidate reopening at 1 s. |
| DE04 | Dry eye | Motion/correlation measurements | Added | dry-eye/similarity-0917/trace.csv |
| DE05 | Dry eye | Brightness measurements | Added | dry-eye/similarity-0917/trace.csv |
| DE06 | Dry eye | Ring-signal intervals | Added | dry-eye/results-summary.json; 6.625 s signal interval. |
| DE07 | Dry eye | Partial/Inconclusive/Usable quality | Partial | Partial numeric report plus successful 0.9.18 result screenshot added; full status demonstration still incomplete. |
| DE08 | Dry eye | With/without brightness safeguard | Added | dry-eye/README.md; historical same-source paired reports. |
| DE09 | Dry eye | With/without motion compensation | Added | experiments/README.md: controlled same-video correction-applied versus fixed-crop replay with unchanged production Java safeguards and exact-phone-crop control; decoder limitations documented. |
| DE10 | Dry eye | Processing time | Missing | Existing exports record video duration, not elapsed processing time. |
| DE11 | Dry eye | Original analysis report ZIPs | Added | dry-eye/phone-review-0918/analysis-report.zip; complete 55 MB user-approved export, 622 members, CRC and hashes checked. |
| PT01 | Pterygium | Dataset distribution | Added | pterygium/dataset-splits.csv |
| PT02 | Pterygium | Training/validation accuracy curves | Missing | Historical training history not recovered; do not reconstruct from final accuracy. |
| PT03 | Pterygium | Training/validation loss curves | Missing | Historical training history not recovered. |
| PT04 | Pterygium | Accuracy/precision/recall/specificity/F1 | Added | pterygium/metrics.csv; exploratory historical splits only. |
| PT05 | Pterygium | Confusion matrix | Added | pterygium/confusion-matrices.png |
| PT06 | Pterygium | ROC-AUC curve | Missing | Per-image scores not recovered; final counts are insufficient. |
| PT07 | Pterygium | Grad-CAM heatmaps | Added | pterygium/screenshots/README.md; four approved screenshots, two demonstrations; example-image attribution pending. |
| PT08 | Pterygium | Previous/domain-adapted comparison | Added | pterygium/model-comparison.png; baseline is previous APK model. |
| PT09 | Pterygium | Clear/blur/dark quality results | Added | experiments/quality-comparison.csv: controlled desktop reference/blur/dark triplets for four bundled images; 4/4 reference accepted, 0/4 in each degraded arm. Not an Android UI or clinical-cohort evaluation. |
| PT10 | Pterygium | Model size | Added | pterygium/model-assets.json; measured current file bytes. |
| PT11 | Pterygium | Inference time | Missing | Same-phone same-build measurement needed. |
| APP01 | Application | Screenshots of all three modules | Added | Pterygium, keratoconus and dry-eye screenshot sets added (3/3 modules); dry-eye symptom summary included. |
| APP02 | Application | Peak RAM by module | Missing | Phone measurement needed. |
| APP03 | Application | CPU usage (optional) | Missing | Optional phone measurement. |
| APP04 | Application | Offline functionality tests | Added | overall/offline-tests/README.md: all three Airplane-mode screenshot demonstrations, with processing/result states for KC/dry eye; not instrumented network verification. |
| APP05 | Application | Quality rejection rates by module | Partial | Convenience-mask and historical gate counts exist; common-cohort study missing. |
| APP06 | Application | Smartphone specifications | Added | overall/device-specifications.jpg and device-and-build.json: OnePlus 9R LE2101, Snapdragon 870, 8 GB RAM, Android 14. |
| HW01 | Hardware | Assembled-device photographs | Added | hardware/photos/README.md: four real-life photographs showing illuminated rings, phone/attachment connection, LED/controller and printed parts. |
| HW02 | Hardware | 3D attachment design | Added | ../smartkc/hardware/; CAD extents/hash record added. |
| HW03 | Hardware | Component specifications | Partial | Supplied tables identify WS2812B ring, ATtiny85 Digispark board, PA12 head/base and PLA diffuser. Measured electrical conditions and independent printing-material verification remain missing. |
| HW04 | Hardware | Individual and total costs | Added | hardware/cost-entry.csv and reported-costs.json: user-reported total INR 5654; printing and board/OTG grouped, receipts not supplied. |
| HW05 | Hardware | Measured attachment dimensions | Deferred | User excluded physical attachment measurement collection from current scope; same-design 100% scale confirmation and nominal STL dimensions remain recorded. |

## Current collection session

Paper work remains paused. Screenshot collection is complete for all three modules: four pterygium screens, four keratoconus screens and two dry-eye screens. The dry-eye set also includes the user-approved unscored symptom text and complete 0.9.18 export ZIP. APP01 and DE11 are Added. Device specifications are now documented from the supplied settings screenshot, and APP06 is Added. The new report uses the same saved video and byte-identical trace as the prior 0.9.17 record; it does not increase the independent video/patient count. Pterygium example-image source/credit remains pending.

### Collection order

1. Pterygium result and heatmap pairs: **received and added (4/4)**.
2. Keratoconus capture review, axial/tangential maps and repeatability: **received and added (4/4)**. A coloured ring-processing overlay, three full-resolution photos and complete exports containing raw masks are now added. Exact photo-to-report pairing remains unverified.
3. Dry-eye preview/result, symptom summary and complete analysis ZIP: **received and added**. Original video is now added with a matching report-source hash; a separate dry-eye segmentation-label output remains pending.
4. Phone specifications: **received and added** (OnePlus 9R LE2101, Snapdragon 870, 8 GB RAM, Android 14). Airplane-mode screenshots are now **received for all three modules**; keratoconus and dry eye include processing and result states. APP04 is Added for this scoped demonstration. KC02 is Added for the coloured ring overlay. Performance measurements remain outstanding.
5. Real-life hardware photographs: **received and added (4/4)**; HW01 is Added. **Costs received: INR 5,654**, with combined printing and board/OTG prices preserved; HW04 is Added. **Component names confirmed from the supplied table: WS2812B ring and ATtiny85 Digispark board. Material specifications received: PA12 head/base and PLA diffuser; STL geometry, volumes and estimated masses recorded. Next: physical measurements**; measured electrical specifications remain missing. A rigid camera mount or calibrated working distance is not established by the photos.
6. Recover missing training histories/prediction scores and run the remaining controlled comparisons where feasible.

### Open software issues

The user-reported pterygium built-in sample failure remains untriaged. The submitted symptom text also has replacement characters in three answer separators. See [known issues](overall/KNOWN-ISSUES.md). Neither issue is fixed by this evidence upload.

The user confirms that the printed parts are the same designs at 100% scale. Nominal geometry is documented; HW05 remains Partial specifically because it requests physical measurements.

Latest originals: three full-resolution Placido photographs, three complete 0.9.4 phone-export ZIPs and the exact dry-eye MP4 are now added. KC01, KC10 and DE01 are Added. The dry-eye video hash matches; keratoconus photo-to-report hashes do not, so pairing remains unverified. The three supplied export capture IDs match the repeatability screenshot; these are not the older replay comparison captures.

## Current scope and autonomous checks

The user excluded physical attachment measurements and pterygium example-source follow-up from current work. HW05 is Deferred; source attribution remains unsupplied and is not represented as resolved. No new clinical label or image licence is inferred.

[Additional experiments](experiments/README.md) complete the controlled motion-correction comparison and desktop clear/blur/dark quality comparison. The search for original training histories and prediction scores found none in the inspected locations; PT02, PT03 and PT06 remain Missing. No Android device is attached over debugging, so current smartphone timing and peak RAM await a connection. Existing software was not changed.
