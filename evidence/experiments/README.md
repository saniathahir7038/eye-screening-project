# Additional evidence experiments — 28 November 2026

These experiments reuse the supplied files and bundled images. No new model was trained, and the APK was not changed.

## Image-quality comparison

The existing Python quality gate was applied to four bundled images, then the same images after deterministic blur and darkening. All four references passed; all four blurred copies and all four dark copies were rejected. These are severe synthetic degradations, not a clinical cohort or estimates of general rejection rates. Python and Android resampling/grayscale implementations differ, so this is not an Android pixel-parity result.

![Quality comparison](quality-comparison.png)

[Parameters and counts](quality-comparison.json), [per-image measurements](quality-comparison.csv).

## Dry-eye motion comparison

206 samples from the original supplied video were decoded on the PC. One arm applied the phone-recorded translation, scale and rotation; the other used a fixed crop on the same frames. Both retained the same recorded template-pass flags, production Java brightness checks and residual-motion checks. No threshold or tracker parameter was optimized for these results.

| Arm | Output | Post-blink signal-change interval |
|---|---|---|
| Recorded corrections applied to PC-decoded frames | CHANGE | 6.625 s |
| Fixed crop on the same PC-decoded frames | INCONCLUSIVE | No interval |
| Exact phone-exported double-precision crops, replay control | CHANGE | 6.625 s |

The exact-crop control must reproduce the exported phone result. The corrected PC arm also reproduces the interval. The fixed-crop arm failed the post-blink reference match during baseline at 1.63 seconds. The result demonstrates sensitivity to registration in this recording; it does not establish tear-film breakup or diagnostic accuracy. Registration transforms and flags come from the phone export: this is an ablation of applying correction, not an independent rerun of segmentation and tracker search. PC video decoding and resizing differ from Android decoding.

![Motion comparison](motion-comparison.png)

[Method and results](motion-comparison.json), [requested/decoded frame times](motion-decoder-times.csv), [corrected trace](motion-registered-trace.csv), [fixed-crop trace](motion-fixed-trace.csv), [exact phone replay trace](motion-phone_exact-trace.csv).

## Saved training artifacts

The search considered 76,703 workspace file names, excluding runtime/build/environment directories. No historical training-history or per-image prediction-score artifacts were found. The project results/artifact folders, user Temp directory and SmartKC Sania Desktop folder were also checked. This is a scoped search, not proof the files cannot exist elsewhere. Accuracy/loss curves and ROC-AUC remain missing; neither can be recovered from aggregate confusion counts.

[Search record](training-artifact-search.json).

## Phone performance

Android debugging started successfully but reported no attached devices. Current phone latency and peak RAM cannot be measured remotely until a phone connection is authorized and available. Existing historical keratoconus report timings remain available; PC experiment runtime is not substituted for smartphone performance.

## Reproduction

Run `run_available_checks.py` from this directory using the project pterygium Python environment (NumPy, OpenCV and Pillow) and a JDK. It calls unchanged production Python quality checks and compiles unchanged production Java signal/tracking classes with an offline adapter. Raw decoded crops remain in ignored local scratch storage; only numeric results and plots are published.
