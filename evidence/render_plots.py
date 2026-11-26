"""Render anonymous evidence charts from the committed numeric records.

Requires matplotlib and numpy. Does not train or evaluate a model.
Run from any directory: python evidence/render_plots.py
"""
from pathlib import Path
import csv
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
import numpy as np

ROOT = Path(__file__).resolve().parent
plt.rcParams.update({'font.size': 10, 'figure.dpi': 140})
records = list(csv.DictReader((ROOT/'pterygium/metrics.csv').open()))
fig, axes = plt.subplots(2, 2, figsize=(10, 8))
for ax, row in zip(axes.flat, records):
    # Rows are actual class, columns are prediction, positive first.
    counts = np.array([[int(row['tp']), int(row['fn'])],
                       [int(row['fp']), int(row['tn'])]])
    ax.imshow(counts, cmap='Blues', vmin=0, vmax=36)
    for (i, j), val in np.ndenumerate(counts):
        ax.text(j, i, str(val), ha='center', va='center', fontsize=20,
                color='white' if val > 19 else 'black')
    ax.set(xticks=[0, 1], yticks=[0, 1],
           xticklabels=['Pterygium', 'Normal'], yticklabels=['Pterygium', 'Normal'],
           xlabel='Predicted label', ylabel='Dataset label',
           title=row['dataset'].replace('development-inspected', 'inspected')+'\n'+row['model'])
fig.suptitle('Historical pterygium confusion matrices', fontsize=16)
fig.text(.5, .015, 'Exploratory reused/inspected splits; no independent smartphone accuracy claim.', ha='center')
fig.tight_layout(rect=(0, .035, 1, .95))
fig.savefig(ROOT/'pterygium/confusion-matrices.png'); plt.close(fig)

fig, axes = plt.subplots(1, 2, figsize=(11, 4.7))
metrics = ['accuracy', 'recall', 'specificity', 'f1']
for ax, pair in zip(axes, [records[:2], records[2:]]):
    x = np.arange(len(metrics))
    for index, row in enumerate(pair):
        bars = ax.bar(x+(index-.5)*.36, [float(row[m])*100 for m in metrics],
                      width=.36, label=row['model'], color=['#6f8695', '#167d87'][index])
        ax.bar_label(bars, fmt='%.1f', fontsize=8, padding=2)
    ax.set(xticks=x, xticklabels=['Accuracy', 'Recall', 'Specificity', 'F1'],
           ylim=(0, 115), ylabel='Percent', title=pair[0]['dataset']+' (n='+pair[0]['n']+')')
    ax.legend(loc='upper center', bbox_to_anchor=(.5, 1.02), fontsize=8, ncol=2)
fig.suptitle('Existing model comparison — derived from saved confusion counts')
fig.text(.5, .015, 'Previous = immediately previous APK model. Development-inspected results are exploratory.', ha='center', fontsize=9)
fig.tight_layout(rect=(0, .04, 1, .94));fig.savefig(ROOT/'pterygium/model-comparison.png');plt.close(fig)

rows = list(csv.DictReader((ROOT/'dry-eye/similarity-0917/trace.csv').open()))
times = np.array([float(r['requested_time_ms'])/1000 for r in rows])
def values(key):
    return np.array([float(r.get(key, 'nan')) for r in rows])
fig, axes = plt.subplots(3, 1, figsize=(11, 8), sharex=True)
axes[0].plot(times, values('edge_signal'), color='#167d87', label='Ring edge signal')
axes[0].set(ylabel='Edge signal');axes[0].legend(loc='upper right')
axes[1].plot(times, values('mean_gray'), color='#926100', label='Mean gray level')
axes[1].plot(times, values('baseline_mean_gray'), '--', color='gray', label='Post-blink baseline')
axes[1].set(ylabel='Gray level');axes[1].legend(loc='upper right')
axes[2].plot(times, values('template_correlation'), label='Template correlation')
axes[2].plot(times, values('baseline_correlation'), alpha=.8, label='Baseline correlation')
axes[2].axhline(.65, color='gray', linestyle=':', label='Correlation floor')
axes[2].set(ylabel='Correlation', xlabel='Requested sample time in video (s)', ylim=(-.05, 1.05))
axes[2].legend(loc='lower left', ncol=3, fontsize=8)
for ax in axes:
    ax.axvline(1, color='#167d87', linestyle='--')
    ax.axvline(7.625, color='#b94728', linestyle='--')
    ax.axvline(8.125, color='#b94728', linestyle=':')
    ax.axvspan(1.125, 8.125, color='#167d87', alpha=.07)
    ax.grid(alpha=.15)
fig.suptitle('Existing Android 0.9.17 report: image-signal and tracking trace', fontsize=14)
fig.text(.5, .025, 'Blink candidate 1.000 s; change onset 7.625 s; confirmation 8.125 s. Interval 6.625 s.\n'
         'Later samples are not an extension of the confirmed interval. This is not a dry-eye diagnosis.', ha='center', fontsize=9)
fig.tight_layout(rect=(0, .065, 1, .95));fig.savefig(ROOT/'dry-eye/signal-and-quality.png');plt.close(fig)
print('Rendered three charts from saved numeric evidence.')
