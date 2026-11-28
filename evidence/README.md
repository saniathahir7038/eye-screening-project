# Project evidence and progress
Initial collection **26 November 2026**, updated **28 November 2026** with screenshot sets for all three modules and the approved complete 0.9.18 dry-eye export. No new model training was performed. This folder documents an experimental prototype, with historical versions and software replays identified explicitly.

- [43-item progress tracker](PROGRESS.md) and [spreadsheet-friendly checklist](checklist.csv)
- [Keratoconus maps, fit, repeatability and synthetic checks](keratoconus/README.md)
- [Dry-eye phone traces, signal interval and brightness comparison](dry-eye/README.md)
- [Pterygium datasets, metrics, confusion matrices and model comparison](pterygium/README.md)
- [Application/device measurements and remaining tests](overall/README.md)
- [Hardware design and CAD dimensions](hardware/README.md)
- [File provenance](provenance.json) and [collection validation](validation.json)

## Interpretation
Keratoconus results show ring processing and experimental reconstruction under assumed geometry. Dry-eye results show image-signal timing after a candidate blink. Pterygium metrics describe exploratory dataset tests. These are distinct evidence types; they do not establish clinical diagnosis or a common accuracy percentage.

[Pterygium screenshots](pterygium/screenshots/README.md) and [keratoconus screenshots](keratoconus/screenshots/README.md) are included in the user-authorized public evidence collection; the pterygium example-image source/credit remains pending. The [dry-eye review](dry-eye/phone-review-0918/README.md) adds two explicitly approved screenshots, symptom text and a complete analysis ZIP with embedded eye media. The supplied original dry-eye MP4, three full-resolution Placido photos and three complete historical phone exports are now included; see the module indexes for hash matching and pairing limitations. Historical numeric-only ZIPs are explicitly labelled extracts; the new complete dry-eye ZIP is identified separately. Files already present in the original repository remain subject to their existing licences.

## Next collection order
1. Confirm permission for public eye media, then select originals, masks, result screenshots and complete exports.
2. Recover training histories and per-image predictions if still available; do not retrain merely to fabricate historical curves.
3. Record one offline demonstration, inference/processing times and peak RAM for each module on one APK/device.
4. Hardware photos and reported costs (INR 5,654) are added; verify fitted component variants and collect physical dimensions.
5. Run the missing controlled motion-compensation and clear/blur/dark quality comparisons, recording exact input lists and settings.

[Additional controlled PC experiments and training-artifact audit](experiments/README.md) are now included; phone performance remains pending an attached device. Physical measurement and source-credit follow-up were excluded by the user from current work.
