package com.eyescreening.pterygium;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class PhoneMapRepeatability {
    static final int MIN_OFFSET = -3;
    static final int MAX_OFFSET = 3;
    static final int SIZE = 256;
    static final int OUTSIDE = 0, MISSING = 1, LOWER = 2, SOMETIMES = 3, ALWAYS = 4;
    static final int CONTRAST_UNCONFIRMED = 5;
    static final double MIN_RELATIVE_CONTRAST = .08;
    static final int MIN_SHARED_PERCENT = 55;
    private static final double BAND_WIDTH = .05;
    private static final int BANDS = 18;

    static final class Result {
        final int[] classes;
        final int shared, persistent;

        Result(int[] classes, int shared, int persistent) {
            this.classes = classes;
            this.shared = shared;
            this.persistent = persistent;
        }
    }

    final Result axial, tangential;
    final int runs;

    private PhoneMapRepeatability(Result axial, Result tangential, int runs) {
        this.axial = axial;
        this.tangential = tangential;
        this.runs = runs;
    }

    static PhoneMapRepeatability calculate(List<int[]> masks, PhoneMapMath.Progress progress) {
        if (masks.size() < 2 || masks.size() > 3) throw new IllegalArgumentException("Choose two or three captures.");
        List<double[]> axial = new ArrayList<>(), tangential = new ArrayList<>();
        for (int index = 0; index < masks.size(); index++) {
            PhoneMapMath.checkCancelled();
            int[] mask = masks.get(index);
            if (mask.length != 500 * 500) throw new IllegalArgumentException("Saved ring data is incomplete.");
            PhoneMapMath.Located rings = PhoneMapMath.locate(mask, 500);
            for (int offset = MIN_OFFSET; offset <= MAX_OFFSET; offset++) {
                progress.update("Checking capture " + (index + 1) + " of " + masks.size()
                        + " · distance offset " + offset + " mm");
                PhoneMapMath.Located scenario = new PhoneMapMath.Located(rings.radii, rings.valid, rings.gap + offset);
                PhoneMapMath.Surface surface = PhoneMapMath.reconstruct(scenario);
                PhoneMapMath.Fit fit = PhoneMapMath.fit(surface.points, surface.scale);
                PhoneMapMath.Maps maps = PhoneMapMath.maps(surface, fit, scenario.gap, SIZE);
                if (!PhoneMapQuality.assess(maps).consistent) {
                    throw new IllegalArgumentException("Capture " + (index + 1)
                            + " has a weak fit at distance offset " + offset + " mm. Try a different saved capture.");
                }
                axial.add(maps.axial);
                tangential.add(maps.tangential);
            }
        }
        return new PhoneMapRepeatability(checkContrast(axial, SIZE), checkContrast(tangential, SIZE), axial.size());
    }

    enum Outcome { INSUFFICIENT_COVERAGE, CONSISTENT_REGION, INCONCLUSIVE }

    static double sharedFraction(Result result, int size) {
        int cells = 0, shared = 0;
        for (int i = 0; i < result.classes.length; i++) {
            double x = 2.0 * (i % size) / (size - 1) - 1;
            double y = 2.0 * (i / size) / (size - 1) - 1;
            if (Math.hypot(x, y) > .90) continue;
            cells++;
            if (result.classes[i] >= LOWER) shared++;
        }
        return cells == 0 ? 0 : (double) shared / cells;
    }

    Outcome outcome() {
        return outcome(axial, tangential, SIZE);
    }

    static Outcome outcome(Result axial, Result tangential, int size) {
        if (sharedFraction(axial, size) < MIN_SHARED_PERCENT / 100.0
                || sharedFraction(tangential, size) < MIN_SHARED_PERCENT / 100.0) {
            return Outcome.INSUFFICIENT_COVERAGE;
        }
        // The localisation experiment used the tangential map. Require one
        // connected region covering at least 0.5% of its shared cells.
        int minimum = Math.max(1, (tangential.shared + 199) / 200);
        return hasConnectedRegion(tangential, size, minimum)
                ? Outcome.CONSISTENT_REGION : Outcome.INCONCLUSIVE;
    }

    private static boolean hasConnectedRegion(Result map, int size, int minimum) {
        if (map.persistent < minimum) return false;
        boolean[] visited = new boolean[map.classes.length];
        int[] queue = new int[map.persistent];
        for (int i = 0; i < map.classes.length; i++) {
            PhoneMapMath.checkCancelled();
            if (visited[i] || map.classes[i] != ALWAYS) continue;
            int count = 1;
            visited[i] = true;
            queue[0] = i;
            for (int head = 0; head < count; head++) {
                if (count >= minimum) return true;
                int x = queue[head] % size, y = queue[head] / size;
                for (int row = Math.max(0, y - 1); row <= Math.min(size - 1, y + 1); row++) {
                    for (int col = Math.max(0, x - 1); col <= Math.min(size - 1, x + 1); col++) {
                        int next = row * size + col;
                        if (visited[next] || map.classes[next] != ALWAYS) continue;
                        visited[next] = true;
                        queue[count++] = next;
                    }
                }
            }
        }
        return false;
    }

    static Result checkContrast(List<double[]> maps, int size) {
        Result ranked = classify(maps);
        // Distance from centre is measured on the same normalised display grid
        // as the repeatability map. Compare only samples shared by every run.
        int[] bandAt = new int[ranked.classes.length];
        Arrays.fill(bandAt, -1);
        int[] total = new int[BANDS], present = new int[BANDS];
        for (int i = 0; i < bandAt.length; i++) {
            double x = 2.0 * (i % size) / (size - 1) - 1;
            double y = 2.0 * (i / size) / (size - 1) - 1;
            double radius = Math.hypot(x, y);
            int band = (int) Math.floor(radius / BAND_WIDTH);
            if (band >= BANDS || radius > .90) continue;
            bandAt[i] = band;
            total[band]++;
            if (ranked.classes[i] >= LOWER) present[band]++;
        }

        double[][] values = new double[BANDS][];
        for (int band = 0; band < BANDS; band++) {
            if (present[band] > 0 && 2 * present[band] >= total[band]) {
                values[band] = new double[present[band]];
            }
        }
        int persistent = ranked.persistent;
        for (double[] map : maps) {
            PhoneMapMath.checkCancelled();
            int[] counts = new int[BANDS];
            for (int i = 0; i < bandAt.length; i++) {
                int band = bandAt[i];
                if (band >= 0 && values[band] != null && ranked.classes[i] >= LOWER) {
                    values[band][counts[band]++] = map[i];
                }
            }
            double[] medians = new double[BANDS];
            for (int band = 0; band < BANDS; band++) {
                double[] samples = values[band];
                if (samples == null) continue;
                Arrays.sort(samples);
                medians[band] = (samples[(samples.length - 1) / 2] + samples[samples.length / 2]) / 2;
            }
            for (int i = 0; i < bandAt.length; i++) {
                if (ranked.classes[i] != ALWAYS) continue;
                int band = bandAt[i];
                double median = band < 0 ? 0 : medians[band];
                if (median <= 0 || map[i] / median - 1 < MIN_RELATIVE_CONTRAST) {
                    ranked.classes[i] = CONTRAST_UNCONFIRMED;
                    persistent--;
                }
            }
        }
        return new Result(ranked.classes, ranked.shared, persistent);
    }

    static Result classify(List<double[]> maps) {
        int length = maps.get(0).length;
        int[] classes = new int[length], sharedIndices = new int[length], votes = new int[length];
        int shared = 0;
        for (int i = 0; i < length; i++) {
            int supported = 0;
            for (double[] map : maps) if (Double.isFinite(map[i])) supported++;
            if (supported == maps.size()) sharedIndices[shared++] = i;
            else if (supported > 0) classes[i] = MISSING;
        }
        if (shared == 0) return new Result(classes, 0, 0);
        double[] sorted = new double[shared];
        double position = (shared - 1) * .8;
        int lower = (int) position, upper = (int) Math.ceil(position);
        for (double[] map : maps) {
            PhoneMapMath.checkCancelled();
            for (int i = 0; i < shared; i++) sorted[i] = map[sharedIndices[i]];
            Arrays.sort(sorted);
            double cutoff = sorted[lower] + (sorted[upper] - sorted[lower]) * (position - lower);
            for (int i = 0; i < shared; i++) if (map[sharedIndices[i]] >= cutoff) votes[i]++;
        }
        int persistent = 0;
        for (int i = 0; i < shared; i++) {
            int vote = votes[i];
            classes[sharedIndices[i]] = vote == maps.size() ? ALWAYS : vote > 0 ? SOMETIMES : LOWER;
            if (vote == maps.size()) persistent++;
        }
        return new Result(classes, shared, persistent);
    }
}
