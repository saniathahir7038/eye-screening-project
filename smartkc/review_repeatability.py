"""Compare relative steepness across phone-map distance sweeps.

Input files are named CAPTURE-distance-OFFSET.bin, with big-endian float64
axial and tangential values interleaved on a 256 by 256 normalised grid.
Use sweeps from separate photos of the same eye, with the same orientation.
"""
import argparse
import json
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.colors import ListedColormap
from matplotlib.patches import Patch
import numpy as np


OFFSETS = range(-3, 4)
SIZE = 256


def read_sweep(folder, capture):
    maps = []
    for offset in OFFSETS:
        path = folder / f"{capture}-distance-{offset}.bin"
        values = np.fromfile(path, dtype=">f8")
        if values.size != SIZE * SIZE * 2:
            raise ValueError(f"Unexpected map size in {path}")
        maps.append(values.reshape(SIZE, SIZE, 2))
    return np.stack(maps)


def relative_steepness(maps, quantile):
    supported = np.isfinite(maps)
    shared = supported.all(axis=(0, 1))
    union = supported.any(axis=(0, 1))
    if not shared.any():
        raise ValueError("The captures have no area supported throughout the distance sweep.")
    values = maps[:, :, shared]
    cutoff = np.quantile(values, quantile, axis=2, keepdims=True)
    steep = values >= cutoff
    votes = steep.sum(axis=(0, 1))
    total = maps.shape[0] * maps.shape[1]
    classes = np.zeros(shared.shape, dtype=np.uint8)
    classes[union & ~shared] = 1
    classes[shared] = np.where(votes == total, 4, np.where(votes > 0, 3, 2))
    return classes, {
        "supported_in_any_run": int(union.sum()),
        "supported_in_every_run": int(shared.sum()),
        "steep_in_every_run": int((votes == total).sum()),
        "steep_in_some_runs": int(((votes > 0) & (votes < total)).sum()),
        "steep_in_no_runs": int((votes == 0).sum()),
    }


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("maps", type=Path)
    parser.add_argument("output", type=Path, help="Output path without extension")
    parser.add_argument("captures", nargs="+")
    args = parser.parse_args()
    if len(set(args.captures)) != len(args.captures) or len(args.captures) < 2:
        parser.error("Supply at least two distinct captures of the same eye")
    maps = np.stack([read_sweep(args.maps, name) for name in args.captures])
    colors = ["#ffffff", "#c9cdd1", "#e6eef1", "#e8a634", "#147b71"]
    labels = ["Outside supported area", "Support missing in at least one run",
              "Outside the steepest 20% in every run", "Among the steepest 20% in some runs",
              "Among the steepest 20% in every run"]
    fig, axes = plt.subplots(1, 2, figsize=(11, 6.8))
    summary = {
        "captures": args.captures,
        "distance_offsets_mm": list(OFFSETS),
        "runs": len(args.captures) * len(OFFSETS),
        "method": "Rank pixels within the area valid in every run on the normalised grid.",
        "steepest_fraction": 0.2,
        "maps": {},
    }
    for index, name in enumerate(["Axial", "Tangential"]):
        data = maps[..., index]
        classes, counts = relative_steepness(data, .8)
        counts["cutoff_check_persistent_pixels"] = {
            f"top_{fraction}_percent": relative_steepness(data, 1 - fraction / 100)[1]["steep_in_every_run"]
            for fraction in (10, 20, 30)
        }
        summary["maps"][name.lower()] = counts
        axes[index].imshow(classes, cmap=ListedColormap(colors), vmin=0, vmax=4, interpolation="nearest")
        axes[index].set_title(name, loc="left", fontweight="bold")
        axes[index].axis("off")
    fig.suptitle("Keratoconus capture repeatability", x=.065, y=.96, ha="left", fontsize=21, fontweight="bold")
    fig.text(.065, .899, f"{len(args.captures)} captures  |  {summary['runs']} reconstructions  |  Distance offsets −3 to +3 mm",
             fontsize=11, color="#38505a")
    fig.legend([Patch(facecolor=c, edgecolor="#aab5bb") for c in colors[1:]], labels[1:],
               loc="lower center", bbox_to_anchor=(.5, .085), ncol=2, frameon=False, fontsize=10)
    fig.text(.065, .04, "Experimental comparison on a normalised grid using assumed distances.",
             fontsize=10, color="#38505a")
    fig.subplots_adjust(top=.84, bottom=.2, left=.065, right=.935, wspace=.12)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    fig.savefig(args.output.with_suffix(".png"), dpi=165)
    plt.close(fig)
    args.output.with_suffix(".json").write_text(json.dumps(summary, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
