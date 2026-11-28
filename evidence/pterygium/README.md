# Pterygium evidence
[Dataset splits](dataset-splits.csv), [derived metrics](metrics.csv), [asset sizes/hashes](model-assets.json), [model manifest](model-manifest.json).

![Confusion matrices](confusion-matrices.png)
![Historical model comparison](model-comparison.png)

Metrics are calculated from existing confusion counts in [the historical evaluation record](experimental-test-evaluation-2026-10-02.md); no retraining or re-evaluation was performed. The immediately previous deployed model is the comparison baseline, not the earliest ImageNet initialization or first project model.

The domain-adapted model obtains 60/61 correct on the reused SLID split, but 24/33 on the development-inspected external partition. These are different image domains. SLID uses slit-lamp images, duplicate grouping cannot prove patient separation, and the test split was used in earlier project iterations. The external partition was inspected during development. Neither result establishes independent smartphone or clinical accuracy.

On the external 33-image partition, the Android quality checks would reject 21 images (63.6%). The 12 eligible images give TP=5, TN=4, FP=3, FN=0 in the recorded preprocessing replay. This is a historical Python replay of app checks, not an end-to-end phone evaluation. On the 61 SLID images, all pass the recorded technical checks.

Original training/validation history and per-image prediction files were not recovered in the current inventory. Consequently accuracy/loss training curves and an ROC curve are left missing. A single operating-point confusion matrix cannot reconstruct an ROC curve. [Four approved result/Grad-CAM screenshots](screenshots/README.md) now demonstrate two supplied inputs; their clinical labels are not independently verified, and example A source attribution is pending. Heatmaps show score-influencing regions, not lesion boundaries.

Model size is measured from the current repository asset; inference latency and peak RAM on the phone have not been measured here.

[Controlled reference/blur/dark desktop quality experiment](../experiments/README.md) is now added. A scoped artifact search found no original training histories or per-image prediction scores.
