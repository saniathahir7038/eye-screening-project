# Pterygium phone demonstration screenshots

Received 28 November 2026. The user explicitly confirmed permission to publish all four screenshots in the public repository. Original screenshot bytes are retained; file hashes and consent scope are recorded in [the approved-media manifest](../../approved-media.json). The source/credit for the pterygium example image is still pending from the user. This confirmation records the user's permission assertion; it does not independently verify the example image's licence or clinical label.

## Example A: suspected-pattern output

| Result | Research heatmap |
|---|---|
| ![Example A result: model score 0.361](suspected-result.jpg) | ![Example A model-influence heatmap](suspected-heatmap.jpg) |

The screenshot shows a model score of **0.361**, above the displayed **0.168** threshold, and the output **Suspected pterygium — professional eye examination recommended**. Displayed input quality: 1024 × 1024 pixels, brightness 113.5, contrast 53.9 and sharpness 886.1. Technical checks passed, eye framing still requires visual review, and the full photo was used. Source and clinical label remain unverified; this must not be counted as a confirmed true positive or a new independent test case.

## Example B: user-described own-eye demonstration

| Result | Research heatmap |
|---|---|
| ![Own-eye result: model score 0.062](own-eye-result.jpg) | ![Own-eye model-influence heatmap](own-eye-heatmap.jpg) |

The screenshot shows a model score of **0.062**, below the displayed **0.168** threshold, and **No visible pterygium pattern**. Displayed input quality: 1082 × 1442 pixels, brightness 112.7, contrast 59.2 and sharpness 2730.5. Technical checks passed, framing still requires visual review, and the full photo was used. The user described this as their own eye; there is no clinician-confirmed normal label, so it must not be counted as a confirmed true negative.

## What these screenshots establish

The app displayed classification outputs and optional heatmaps for two supplied image inputs. Scores and quality values agree between each result/heatmap pair. Four screenshots represent **two demonstrations**, not four patients or a diagnostic-accuracy study. The app version is not visible. A matching score in another screenshot or paper does not establish a separate new test.

Heatmap colours show relative contributions to the model score. Warm colours can appear on the own-eye example even though the classifier output is below threshold. Neither heatmap is a lesion outline or proof of correct clinical localisation, and scores are not calibrated disease probabilities or severity grades. The top-left neutral input mask is part of the documented preprocessing.

Machine-readable displayed values are in [displayed-results.json](displayed-results.json). The built-in sample-button failure remains a separate [open issue](../../overall/KNOWN-ISSUES.md); these image-import demonstrations do not establish that bundled samples work.
