# Application evidence
[Device/build record](device-and-build.json) records both the latest source build and latest supplied dry-eye phone export as 0.9.18; older reports remain separately identified. Existing exports identify OnePlus LE2101 and Android API 34. The supplied device-settings screenshot now records OnePlus 9R, model LE2101, Snapdragon 870 octa-core, 8.00 GB RAM and Android 14.

All three analysis paths are implemented locally and the source Android manifest has no INTERNET permission. [Offline demonstration evidence](offline-tests/README.md) now covers all three modules, including active-processing and output states for keratoconus and dry eye with Airplane mode visible. This is a user-assisted screenshot demonstration; continuous execution and Wi-Fi isolation are not independently recorded. It is not an instrumented network-isolation pass. Peak RAM, per-module latency on the same phone/build, optional CPU and a prespecified quality-rejection cohort are missing. Keratoconus three-mask replay and pterygium historical gate counts are described separately; dry-eye sample rejection must not be mixed with whole-video rejection.

## Capture session still required
Use one APK/build for all measurements. Save the version screen and device specifications. Enable airplane mode and run one saved input for each module. Save input/result/quality-screen screenshots and time analysis separately from loading or recording. Record peak RAM for each module using the same sampling method and test conditions. For rejection rates, fix the full input list in advance and count rejected inputs / all inputs, keeping partial dry-eye observations separate. Clear, dark and blurry pterygium examples are still needed as a controlled quality-gate demonstration.

[Pterygium screenshots](../pterygium/screenshots/README.md) and [keratoconus screenshots](../keratoconus/screenshots/README.md) are included in the user-authorized evidence collection. [Dry-eye screenshots, symptom review and the complete export](../dry-eye/phone-review-0918/README.md) now complete the three-module screenshot collection. Other original eye media remain pending. The [reported built-in sample issue](KNOWN-ISSUES.md) remains open. A screenshot of a result is supporting evidence, not independent validation of its clinical interpretation.


## Device specifications received 28 November 2026

![OnePlus 9R device specifications](device-specifications.jpg)

| Field | Displayed value |
|---|---|
| Device name | OnePlus 9R |
| Model | LE2101 |
| Processor | Qualcomm Snapdragon 870, octa-core |
| RAM capacity | 8.00 GB |
| Android version | 14 |
| Storage capacity | 128 GB |
| Battery specification | 4500 mAh (typical) |
| Screen size | 16.64 cm |
| Camera specifications | Front 16 MP; rear 48 + 16 + 5 + 2 MP |

Values are transcribed from the user's supplied settings screen, not independently measured hardware benchmarks. No phone number, IMEI or unit serial is visible. Android 14 agrees with API 34 in the exported app report. RAM capacity does not measure peak app memory; camera megapixels are sensor specifications, not the resolution used by every input or model. The battery value is a displayed typical specification, not a measured battery-health result.
