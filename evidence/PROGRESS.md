# Evidence progress — 28 November 2026

**Added: 18**, **Partial: 11**, **Pending: 5**, **Missing: 9**. Total: 43 checklist items. These counts track evidence coverage, not app completion or clinical accuracy.

Added = requested evidence is present with its stated scope. Partial = some evidence exists but part of the requested experiment is missing. Pending = local media/selection/publication decision required. Missing = not recovered or not measured.

| ID | Module | Evidence requested | Status | Evidence / next action |
|---|---|---|---|---|
| KC01 | Keratoconus | Original Placido photographs | Partial | keratoconus/screenshots/README.md shows the capture-review image; full-resolution original photograph still pending. |
| KC02 | Keratoconus | Segmented ring images | Pending | Capture-review photo and coverage text added; no separate segmentation mask/coloured overlay in this batch. |
| KC03 | Keratoconus | Detected ring counts | Added | keratoconus/Three-photo-comparison.json |
| KC04 | Keratoconus | Axial and tangential maps | Added | Reference comparison and keratoconus/screenshots/README.md phone maps; assumed geometry. |
| KC05 | Keratoconus | Fit RMS and relative residual | Added | keratoconus/Three-photo-comparison.json; saved-mask replay. |
| KC06 | Keratoconus | Surface-point counts | Added | keratoconus/Three-photo-comparison.json |
| KC07 | Keratoconus | Pass/Retake quality assessment | Added | keratoconus/Three-photo-comparison.md; two pass / one flagged replay. |
| KC08 | Keratoconus | Processing time | Partial | Historical phone times included; same-build benchmark missing. |
| KC09 | Keratoconus | Desktop versus Android maps | Added | keratoconus/smartkc-reference-comparison.csv; rendered-rank comparison only. |
| KC10 | Keratoconus | Original exported report ZIPs | Pending | Original ZIPs local; numerical extracts published, media permission pending. |
| DE01 | Dry eye | Original Placido videos | Pending | Original source local; publication permission pending. |
| DE02 | Dry eye | Ring segmentation results | Partial | Anchor ring counts included; segmentation images pending permission. |
| DE03 | Dry eye | Blink timestamps | Added | dry-eye/similarity-0917/report.json; candidate reopening at 1 s. |
| DE04 | Dry eye | Motion/correlation measurements | Added | dry-eye/similarity-0917/trace.csv |
| DE05 | Dry eye | Brightness measurements | Added | dry-eye/similarity-0917/trace.csv |
| DE06 | Dry eye | Ring-signal intervals | Added | dry-eye/results-summary.json; 6.625 s signal interval. |
| DE07 | Dry eye | Partial/Inconclusive/Usable quality | Partial | Partial and successful-change reports added; full status demonstration pending. |
| DE08 | Dry eye | With/without brightness safeguard | Added | dry-eye/README.md; historical same-source paired reports. |
| DE09 | Dry eye | With/without motion compensation | Missing | Controlled same-input on/off comparison has not been recovered. |
| DE10 | Dry eye | Processing time | Missing | Existing exports record video duration, not elapsed processing time. |
| DE11 | Dry eye | Original analysis report ZIPs | Pending | Local originals retained; numerical-only ZIPs supplied separately. |
| PT01 | Pterygium | Dataset distribution | Added | pterygium/dataset-splits.csv |
| PT02 | Pterygium | Training/validation accuracy curves | Missing | Historical training history not recovered; do not reconstruct from final accuracy. |
| PT03 | Pterygium | Training/validation loss curves | Missing | Historical training history not recovered. |
| PT04 | Pterygium | Accuracy/precision/recall/specificity/F1 | Added | pterygium/metrics.csv; exploratory historical splits only. |
| PT05 | Pterygium | Confusion matrix | Added | pterygium/confusion-matrices.png |
| PT06 | Pterygium | ROC-AUC curve | Missing | Per-image scores not recovered; final counts are insufficient. |
| PT07 | Pterygium | Grad-CAM heatmaps | Added | pterygium/screenshots/README.md; four approved screenshots, two demonstrations; example-image attribution pending. |
| PT08 | Pterygium | Previous/domain-adapted comparison | Added | pterygium/model-comparison.png; baseline is previous APK model. |
| PT09 | Pterygium | Clear/blur/dark quality results | Partial | Historical quality-gate counts documented; controlled triplet missing. |
| PT10 | Pterygium | Model size | Added | pterygium/model-assets.json; measured current file bytes. |
| PT11 | Pterygium | Inference time | Missing | Same-phone same-build measurement needed. |
| APP01 | Application | Screenshots of all three modules | Partial | Pterygium and keratoconus screenshot sets added (2/3 modules). Dry-eye screenshots remain pending. |
| APP02 | Application | Peak RAM by module | Missing | Phone measurement needed. |
| APP03 | Application | CPU usage (optional) | Missing | Optional phone measurement. |
| APP04 | Application | Offline functionality tests | Partial | Local architecture/source manifest documented; airplane-mode run missing. |
| APP05 | Application | Quality rejection rates by module | Partial | Convenience-mask and historical gate counts exist; common-cohort study missing. |
| APP06 | Application | Smartphone specifications | Partial | Device/API from exports; actual RAM and verified processor missing. |
| HW01 | Hardware | Assembled-device photographs | Pending | Need actual assembled photos and publication permission. |
| HW02 | Hardware | 3D attachment design | Added | ../smartkc/hardware/; CAD extents/hash record added. |
| HW03 | Hardware | Component specifications | Partial | Upstream design specified; actual fitted components not independently verified. |
| HW04 | Hardware | Individual and total costs | Missing | Actual component and printing costs needed; upstream estimates are not receipts. |
| HW05 | Hardware | Measured attachment dimensions | Partial | CAD extents available; physical measurements remain missing. |

## Current collection session

Paper work is paused. Four pterygium screenshots and four keratoconus screenshots are included as of 28 November 2026. PT07 is Added; APP01 is Partial with 2/3 modules documented. KC01 is Partial because the capture review is a screenshot rather than the full-resolution original. KC02 remains Pending: the submitted ring image is not a separate segmentation mask. The pterygium example's source/credit is pending. Own-eye screenshots are demonstration inputs with no verified clinical label. No independent accuracy sample has been added to the historic metrics.

### Collection order

1. Pterygium result and heatmap pairs: **received and added**. Source/credit for example A remains pending.
2. Keratoconus capture review, axial map, tangential map and repeatability summary: **received and added (4/4)**. True segmentation image, original photo and complete report ZIP remain pending.
3. **Next: dry-eye video-result/quality screenshots** and the source-linked exported analysis report. Use an existing analysed clip; no new recording is required for the demonstration step.
4. Phone specifications, offline demonstration and performance measurements.
5. Assembled hardware photographs, physical dimensions and actual costs.
6. Recover missing training histories and prediction scores, and run the remaining controlled comparisons where feasible.

### Open software issue

The user reports that selecting built-in pterygium samples exits the module to the home screen. This is untriaged and not independently reproduced. No sample-path pass is claimed. See [known issues](overall/KNOWN-ISSUES.md).
