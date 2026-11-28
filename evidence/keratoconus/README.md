# Keratoconus evidence
Existing engineering results collected on 26 November 2026. No new training or clinical experiment was performed.

## Three saved photo reports
[Comparison](Three-photo-comparison.md) and [machine-readable data](Three-photo-comparison.json) contain ring counts, historical phone processing times, surface-point counts, RMS and relative fit residuals. Phone times belong to the reported old app versions; fit measurements belong to a common saved-mask reconstruction replay. These must not be presented as a single latest-version phone benchmark. Two of three saved masks pass the engineering fit check. This convenience sample is not a population rejection-rate study.

## Maps and checks
![Desktop reference and phone mathematics comparison](smartkc-reference-comparison.png)
[Comparison CSV](smartkc-reference-comparison.csv): four bundled upstream examples. Relative ranks inferred from rendered reference PNG colours are compared on a shared display grid. This is approximate map-pattern agreement, not raw numerical desktop parity or disease accuracy. Upstream SmartKC sample-data attribution/licensing remains applicable; see the upstream material in ../../smartkc/.

Reference sample maps originate from Microsoft and the contributors to [SmartKC](https://github.com/microsoft/SmartKC-A-Smartphone-based-Corneal-Topographer), distributed under [CC BY 4.0](../../smartkc/LICENSE). The comparison figure transforms the reference rendered colours into relative ranks and adds the project's phone-reconstruction comparison; this is not an endorsement by the original authors. The original [code licence](../../smartkc/LICENSE-CODE) is retained separately.

![Existing relative-map repeatability result](keratoconus-repeatability.png)
[Repeatability JSON](keratoconus-repeatability.json) is an earlier **rank-only** analysis of three captures and seven assumed distance offsets each. It predates the additional radial-contrast check shown in the phone screenshot. Its tangential persistent-pixel total must not be substituted for the later contrast-qualified result.

[Known-shape synthetic results](smartkc-known-shape-results.csv), contrast checks, distance sensitivity and detector stress CSVs record software behaviour on synthetic or saved inputs. Synthetic cases are not additional labelled patients. Reconstructed dioptres and dimensions depend on assumed geometry; they do not establish a measured corneal bulge, calibrated keratometry or a keratoconus diagnosis.

[Four phone screenshots](screenshots/README.md) now show capture review, axial/tangential maps and the contrast-qualified repeatability summary. The earlier capture review is not a separate segmentation mask. A later [offline processing screenshot](../overall/offline-tests/README.md) adds a coloured segmentation/ring-localisation overlay. Full-resolution originals, raw numerical label masks and complete original export ZIPs remain pending. Numeric data alone does not reproduce the original segmentation inference.

[Supplied full-resolution photos](originals/README.md) and [three complete historical phone exports](phone-exports/README.md) are now included; exact photo-to-report pairing remains unverified.
