# Offline demonstration evidence

The user explicitly approved the three-module offline-test screenshot set on 28 November 2026. Five screenshots now document the requested user-assisted demonstration. Originals are preserved with [hashes and authorization](../../approved-media.json).

| Module | Captured evidence | Status within this demonstration |
|---|---|---|
| Pterygium | Result with Airplane mode icon | Received |
| Keratoconus | Active ring processing, then map result; Airplane mode visible in both | Received |
| Dry eye | Active video processing, then signal result; Airplane mode visible in both | Received |

APP04 is Added for this screenshot-based demonstration. This is not an instrumented network-isolation test, a test of every input path, or clinical validation. No new inference or reconstruction was performed on the PC for this upload.

## Pterygium

![Pterygium result with Airplane mode visible](pterygium-airplane-result.jpg)

The app displays **No visible pterygium pattern**, score **0.062**, threshold **0.168**, dimensions 1082 × 1442, brightness 112.7, contrast 59.2 and sharpness 2730.5. The screenshot was supplied in response to fresh-offline-rerun instructions. Only the final state is captured; the start of this analysis is not shown. Clinical normality is not established. The visible sample selector does not prove the bundled sample button worked; the [reported sample issue](../KNOWN-ISSUES.md) remains open.

## Keratoconus processing and output

| Active processing | Result |
|---|---|
| ![Keratoconus processing with coloured ring overlay and Airplane mode](keratoconus-processing-airplane.jpg) | ![Experimental map result with Airplane mode](keratoconus-maps-airplane.jpg) |

At displayed clock 6:05, the app shows **Reading rings (grayscale, attempt 1)...**, a spinner, disabled map-generation control and a coloured ring overlay with centre marker. At 6:06 it displays an axial map and part of the tangential map. Both screenshots show Airplane mode. This provides active-processing and output states rather than only an already-open map.

The first screen supplies the previously missing **segmentation/ring-localisation overlay screenshot** for KC02. It is a rendered overlay, not the original numerical label mask, labelled ground truth or proof of segmentation accuracy. The maps remain experimental and use assumed geometry. The screenshots do not reveal capture IDs or fit statistics, and the exact source-photo correspondence cannot be verified from these images alone.

## Dry-eye processing and output

| Active processing | Result |
|---|---|
| ![Dry-eye analysis in progress with Airplane mode](dry-eye-processing-airplane.jpg) | ![Dry-eye ring-signal result with Airplane mode](dry-eye-result-airplane.jpg) |

At displayed clock 6:06, a progress bar and **Following the reflected rings and checking the usable video after a blink...** are visible. At 6:08 the app reports **Ring-signal change - cause unconfirmed**, an interval of **6.63 s** and candidate blink reopening at **1.00 s**. Airplane mode appears in both. The displayed timing agrees with the earlier [0.9.18 report](../../dry-eye/phone-review-0918/README.md), but no new source-linked report accompanies this offline screenshot batch. It is not an additional independent patient/video case.

The synthetic-sample control elsewhere on the screen does not establish that this analysis used a synthetic clip or that the sample button was run.

## Scope and remaining limits

The user was instructed to keep Airplane mode on and Wi-Fi off while rerunning locally stored inputs. The screenshots show the Airplane mode icon; they do not independently verify the Wi-Fi setting or continuously record the full execution sequence. No packet capture, network-state log or exhaustive cache audit was collected. The [source-manifest record](../device-and-build.json) separately documents the absence of an INTERNET permission.

Screenshot clock gaps include user interaction and screenshot timing. **They are not processing-time measurements** and must not be used as latency results. Installed APK version is not visible in these screenshots. The demonstration supports local operation on the supplied inputs; it does not establish disease accuracy, calibrated maps or validated NIBUT.

[Structured observations](observations.json) distinguish visible facts from unobserved steps. Further performance measurements and the open sample-button bug remain separate work.
