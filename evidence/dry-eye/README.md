# Dry-eye evidence
Historical numerical extracts are retained below. The explicitly user-approved [0.9.18 phone review](phone-review-0918/README.md) now adds screenshots, symptom text and the complete media-bearing analysis ZIP. The original video is not included. Original ZIP filenames and hashes are recorded in ../provenance.json. The numeric files are exact extracted files, not newly simulated reports.

## Successful similarity-tracking report
[Report](similarity-0917/report.json), [trace](similarity-0917/trace.csv), [summary](similarity-0917/summary.txt).
The 25.728-second video has 206 requested samples at 125 ms spacing. The candidate blink reopening is at 1.000 s. The reported ring-signal change interval is 6.625 s after that candidate blink. This measures a sustained image-signal reduction; it does not confirm tear-film breakup or diagnose dry-eye disease. Motion, focus and lighting can also change the signal. Requested sample times are not decoder-reported frame presentation times. Later failed frames do not invalidate an already-confirmed interval, but cannot extend the reliable observation.

![Signal and tracking measurements](signal-and-quality.png)

## Existing brightness safeguard comparison
[Before guard](before-brightness-guard-093/report.json) versus [with guard](brightness-guard-094/report.json) comes from the same older 15.765-second source video. The former reports a 4.00-second change interval; the guarded result is PARTIAL_OBSERVATION, with only 4.00 usable post-blink seconds before brightness interruption. These two quantities have different meanings. This is a historical same-input comparison, not a new latest-version experiment.

The earlier source-linked documentation describes exact-crop agreement: [tracking notes](../../docs/DRY-EYE-TRACKING.md). A controlled compensation-on/off replay is still missing. Version-to-version tracking improvements also change other logic and must not be advertised as an isolated motion ablation.

[Desktop lossless replay](desktop-lossless-replay.csv) is a separate decoder replay of the successful source. Agreement of an interval is not pixel parity with Android decoding. [Results summary](results-summary.json) distinguishes interval types and reports sample-level reason counts. Sample rejection is not video rejection. Elapsed processing time was not recorded in these exports.

[Original video](original-video/README.md) is now included and its SHA-256 exactly matches the 0.9.18 report source.

[New controlled offline motion-correction comparison](../experiments/README.md): corrected 6.625 s versus fixed-crop inconclusive, with an exact-phone-crop replay control.
