# Dry-eye phone review and complete analysis export

Received 28 November 2026. The user explicitly approved public publication of both screenshots, the symptom summary and the **complete analysis ZIP including embedded eye images and measured crops**. Original bytes are retained. Hashes and the authorization scope are in [the media manifest](../../approved-media.json) and [provenance](../../provenance.json).

## Screenshots

| Preview / analysis progress | Result |
|---|---|
| ![Selected eye-video preview and processing screen](video-preview.jpg) | ![Experimental ring-signal result: 6.63 seconds](result.jpg) |

The preview includes a “Technical sample videos” heading and synthetic-sample button elsewhere on the screen. Their visibility does not establish that the selected recording is synthetic or that the sample button was run. Source identification comes from the exported report hash.

## Report correspondence

The supplied [report](report.json) records **0.9.18-dry-eye-review**, **OnePlus LE2101**, **Android API 34**, a **25.728-second** source video and **206 requested samples** at 125 ms spacing. The result is **EARLY_SIGNAL_CHANGE**, with candidate reopening at **1.000 s** and an image-signal interval of **6.625 s**, rounded to **6.63 s** on screen. The anchor records 12 rings. The trace includes 57 samples used for the interval, requested from 1.125 to 8.125 s.

The source video hash matches the existing [0.9.17 report](../similarity-0917/report.json), and the complete trace is byte-identical. This is an updated-version demonstration of the same saved clip, **not a new independent video case or patient**. The original video itself is not included in the archive.

## Complete ZIP and numerical extracts

[Download the original analysis ZIP](analysis-report.zip) (55,008,457 bytes; approximately 55 MB decimal / 52.5 MiB). Its 622 members comprise 206 JPEG previews, 206 aligned PNG crops, one anchor PNG, 206 binary measured-crop records, report.json, trace.csv and summary.txt. The archive passed CRC validation. It contains eye images and exact analysis pixels, but no original MP4 or source URI.

Exact extracted text/data members: [report.json](report.json), [trace.csv](trace.csv), [summary.txt](summary.txt). [Review record](review-record.json) records screenshot correspondence, archive content and scope. The binary arrays are preserved inside the original ZIP; no media were replaced or recompressed.

## Symptom-review evidence

[Original symptom summary](symptom-summary.txt) identifies the right eye, app 0.9.18, and the past seven days. All three answers are **Occasionally**: dry/gritty feeling; burning/stinging; and transient blur that clears after blinking. The heading is **Early ring change observed**, with no frequent symptoms reported. This is an unscored prototype checklist, not a validated OSDI/DEQ instrument or clinical severity grade.

The supplied text contains three replacement characters in the answer separators. They are already present in the original UTF-8 bytes and were not introduced by this upload; original bytes are preserved and the answers are transcribed in review-record.json. See [the formatting issue](../../overall/KNOWN-ISSUES.md).

## Interpretation and remaining work

The screenshots, report and symptom text agree on the displayed timing. A sustained reflected-ring signal reduction has an unconfirmed cause: focus, motion, illumination and tear-film changes can contribute. This is not verified tear-film breakup, validated NIBUT or a dry-eye diagnosis. Later failed tracking frames do not extend the confirmed interval. Requested times are not decoder-reported frame presentation times.

The screenshots complete the three-module UI demonstration collection. Separate ring-segmentation label images, the original video, a controlled motion-compensation comparison, and elapsed processing/RAM measurements remain outstanding. Neither the 25.728-second duration nor the 6.625-second interval measures processing speed.
