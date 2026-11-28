# Keratoconus phone screenshots

Four screenshots supplied on 28 November 2026. The user explicitly approved public GitHub publication of this four-image set on the same date. Source bytes are unchanged; [the media manifest](../../approved-media.json) records hashes and authorization context. These document existing app outputs, not a new clinical study. The installed app version is not visible.

## Capture and ring-coverage review

![Ring-coverage review: 346 of 360 directions](ring-coverage-review.jpg)

The screen reports **346/360 directions (96.1%)**, with **14 directions** having limited ring data, and states that the ring check found no large gaps. This is a capture-review photo with coverage text. It is **not a separate segmentation label mask or coloured ring overlay**, does not state a detected-ring count or a surface-fit result, and does not supply the original full-resolution image.

## Axial and tangential maps

| Axial | Tangential |
|---|---|
| ![Experimental axial map](axial-map.jpg) | ![Experimental tangential map](tangential-map.jpg) |

Both screens identify the maps as **phone calculations using experimental, assumed distances**. Grey regions are unsupported. The displayed colour scale (25, 50 and 75+ D) is assumed power, not calibrated keratometry. The images do not establish a disease stage, measured bulge or clinical keratoconus finding. No fit RMS, point count or capture identifier is visible on these map screenshots, so a common source with the capture-review screenshot cannot be independently verified from this batch.

## Existing repeatability result

![Repeatability summary: three captures and 21 reconstructions](repeatability-summary.jpg)

The screen lists **3 captures and 21 reconstructions**, seven distance offsets from **−3 to +3 mm** around each capture estimate, and **72.7% shared ring coverage**. Within the shared area, **12.3% axial** and **5.0% tangential** met both all-run rank and radial-contrast checks. The displayed heading is **Steep region found consistently**.

Green means top 20% in every run and at least 8% above the radial median. Purple means rank persistence without sufficient contrast or band support; amber means rank-high in only some runs; pale blue means lower in every run; grey means missing support in at least one run. These are engineering criteria, not clinical thresholds. The listed captures are dated 15 November 2026; the screenshot receipt date is not a new capture date.

The short capture IDs are 301a18e0, 68adf936 and 76890cd2. The percentages agree with the existing [contrast-qualified checks](../keratoconus-steep-region-check.csv). They must not be substituted with the older [rank-only JSON](../keratoconus-repeatability.json), which uses a different tangential criterion. Three photos reconstructed repeatedly are not 21 independent eyes.

**Different coverage measures:** 96.1% concerns directions in the displayed capture review; 72.7% concerns shared map support across repeated reconstructions. They are not interchangeable or measures of diagnostic accuracy.

[Machine-readable displayed values](displayed-results.json) retain the screenshot scope and limitations. A subsequent [offline-test screenshot](../../overall/offline-tests/README.md) now provides a coloured ring overlay during active processing. Remaining evidence includes full-resolution original photo(s), raw numerical label masks and source-linked original report ZIPs.
