package com.eyescreening.pterygium;

/** Tracks a fixed post-blink reference with bounded translation, scale and rotation. */
final class RingVideoTracker {
    static final int SIZE = 160;
    static final double MIN_CORRELATION = 0.65;
    static final class Frame {
        final int width, height;
        final double[] gray;
        Frame(int width, int height, double[] gray) {
            if (width < 2 || height < 2 || gray.length != width * height)
                throw new IllegalArgumentException("Invalid video frame");
            this.width = width; this.height = height; this.gray = gray;
        }
    }
    static final class Sample {
        final double[] image;
        final double x, y, correlation;
        final boolean reliable;
        final double scale, angleDegrees;
        Sample(double[] image, double x, double y, double correlation, boolean reliable) {
            this(image, x, y, correlation, reliable, 1, 0);
        }
        Sample(double[] image, double x, double y, double correlation, boolean reliable,
                double scale, double angleDegrees) {
            this.image = image; this.x = x; this.y = y;
            this.correlation = correlation; this.reliable = reliable;
            this.scale = scale; this.angleDegrees = angleDegrees;
        }
    }
    private final double[] reference;
    private final double referenceDetail;
    private final double side;
    private double x, y;
    private double currentScale = 1, currentAngle;

    RingVideoTracker(Frame anchor, double cx, double cy, double side) {
        if (!Double.isFinite(cx) || !Double.isFinite(cy) || !Double.isFinite(side)
                || side < 16 || !inside(anchor, cx, cy, side))
            throw new IllegalArgumentException("Ring crop is outside the video");
        this.side = side; x = cx; y = cy;
        double[] pixels = patch(anchor, cx, cy, side);
        referenceDetail = detail(pixels);
        reference = smooth(pixels, SIZE, SIZE);
    }

    Sample track(Frame frame) {
        double unit = side / SIZE;
        double best = -2; int bestX = 0, bestY = 0;
        // Sample the search region once. Exhaustive one-pixel translation search
        // avoids skipping narrow ring peaks between coarse grid positions.
        double[] area = smooth(square(frame, x, y, side * 224 / SIZE, 224), 224, 224);
        double sum = 0, variance = 0; int count = 0;
        int[] offsets = new int[800]; double[] values = new double[800];
        for (int py = 24; py < 136; py += 4) for (int px = 24; px < 136; px += 4) {
            if ((px - 80) * (px - 80) + (py - 80) * (py - 80) > 56 * 56) continue;
            offsets[count] = (py + 32) * 224 + px + 32;
            values[count] = reference[py * SIZE + px]; sum += values[count++];
        }
        for (int i = 0; i < count; i++) { values[i] -= sum / count; variance += values[i] * values[i]; }
        if (variance / count >= 4)
            for (int dy = -32; dy <= 32; dy++) for (int dx = -32; dx <= 32; dx++) {
                if (!inside(frame, x + dx * unit, y + dy * unit, side)) continue;
                double b = 0, bb = 0, ab = 0; int offset = dy * 224 + dx;
                for (int i = 0; i < count; i++) {
                    double value = area[offsets[i] + offset]; b += value; bb += value * value; ab += values[i] * value;
                }
                double vb = bb - b * b / count;
                if (vb / count < 4) continue;
                double score = ab / Math.sqrt(variance * vb);
                if (score > best) { best = score; bestX = dx; bestY = dy; }
            }
        Match match = new Match(x + bestX * unit, y + bestY * unit, 1, 0, best);
        if (best < .90 || currentScale != 1 || currentAngle != 0) {
            match = similarity(frame, new Frame(224, 224, area), match);
        }
        double[] measured = warp(frame, match.x, match.y, side * match.scale, match.angle);
        boolean reliable = match.score >= MIN_CORRELATION && detail(measured) >= referenceDetail * .45
                && Math.abs(match.x - x) < 30 * unit && Math.abs(match.y - y) < 30 * unit
                && match.scale > .85 && match.scale < 1.15 && Math.abs(match.angle) < 8;
        if (reliable) {
            x = match.x; y = match.y;
            currentScale = match.scale; currentAngle = match.angle;
        }
        return new Sample(reliable ? measured : warp(frame, x, y, side * currentScale, currentAngle),
                x, y, match.score, reliable, currentScale, currentAngle);
    }

    private static final class Match {
        final double x, y, scale, angle, score;
        Match(double x, double y, double scale, double angle, double score) {
            this.x = x; this.y = y; this.scale = scale; this.angle = angle; this.score = score;
        }
    }

    private Match similarity(Frame frame, Frame search, Match translated) {
        Match best = translated;
        // Compare every candidate against the original reference. A later
        // image never replaces it, preventing accumulated template drift.
        for (double[] centre : new double[][]{{translated.x, translated.y}, {x, y}}) {
            for (int step = -7; step <= 7; step++) {
                double scale = 1 + step * .02;
                for (int angle = -8; angle <= 8; angle += 2) {
                    Match candidate = match(frame, search, centre[0], centre[1], scale, angle);
                    if (candidate.score > best.score) best = candidate;
                }
            }
        }
        double unit = side / SIZE;
        Match seed = best;
        for (int dy = -8; dy <= 8; dy += 2) {
            for (int dx = -8; dx <= 8; dx += 2) {
                Match candidate = match(frame, search, seed.x + dx * unit, seed.y + dy * unit, seed.scale, seed.angle);
                if (candidate.score > best.score) best = candidate;
            }
        }
        seed = best;
        for (int scaleStep = -1; scaleStep <= 1; scaleStep++) {
            for (int angleStep = -1; angleStep <= 1; angleStep++) {
                for (int dy = -1; dy <= 1; dy++) for (int dx = -1; dx <= 1; dx++) {
                    Match candidate = match(frame, search, seed.x + dx * unit, seed.y + dy * unit,
                            seed.scale + scaleStep * .01, seed.angle + angleStep);
                    if (candidate.score > best.score) best = candidate;
                }
            }
        }
        return best;
    }

    private Match match(Frame frame, Frame search, double cx, double cy, double scale, double angle) {
        double radians = Math.toRadians(angle), cos = Math.cos(radians), sin = Math.sin(radians);
        double actualSide = side * scale;
        double extent = actualSide * (Math.abs(cos) + Math.abs(sin));
        if (scale < .85 || scale > 1.15 || Math.abs(angle) > 8 || !inside(frame, cx, cy, extent))
            return new Match(cx, cy, scale, angle, -2);
        double a = 0, b = 0, aa = 0, bb = 0, ab = 0;
        int count = 0;
        for (int py = 24; py < 136; py += 4) for (int px = 24; px < 136; px += 4) {
            if ((px - 80) * (px - 80) + (py - 80) * (py - 80) > 56 * 56) continue;
            double dx = (px + .5 - 80) * actualSide / SIZE;
            double dy = (py + .5 - 80) * actualSide / SIZE;
            double av = reference[py * SIZE + px];
            double unit = side / SIZE;
            double bv = at(search, 112 + (cx + cos * dx - sin * dy - x) / unit,
                    112 + (cy + sin * dx + cos * dy - y) / unit);
            a += av; b += bv; aa += av * av; bb += bv * bv; ab += av * bv; count++;
        }
        double va = aa - a * a / count, vb = bb - b * b / count;
        double score = va / count >= 4 && vb / count >= 4
                ? (ab - a * b / count) / Math.sqrt(va * vb) : -2;
        return new Match(cx, cy, scale, angle, score);
    }

    static double[] smooth(double[] input, int width, int height) {
        double[] horizontal = new double[input.length], output = new double[input.length];
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            int left = Math.max(0, x - 1), right = Math.min(width - 1, x + 1);
            horizontal[y * width + x] = (input[y * width + left] + 2 * input[y * width + x]
                    + input[y * width + right]) / 4;
        }
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            int top = Math.max(0, y - 1), bottom = Math.min(height - 1, y + 1);
            output[y * width + x] = (horizontal[top * width + x] + 2 * horizontal[y * width + x]
                    + horizontal[bottom * width + x]) / 4;
        }
        return output;
    }

    private static double detail(double[] image) {
        double edges = 0;
        for (int y = 1; y < SIZE - 1; y++) for (int x = 1; x < SIZE - 1; x++) {
            int p = y * SIZE + x;
            edges += Math.abs(image[p] - image[p - 1]) + Math.abs(image[p] - image[p - SIZE]);
        }
        return edges / (158.0 * 158 * 2);
    }

    private static double[] warp(Frame frame, double cx, double cy, double side, double angle) {
        if (angle == 0) return patch(frame, cx, cy, side);
        double cos = Math.cos(Math.toRadians(angle)), sin = Math.sin(Math.toRadians(angle));
        double[] pixels = new double[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
            double dx = (x + .5 - 80) * side / SIZE, dy = (y + .5 - 80) * side / SIZE;
            pixels[y * SIZE + x] = at(frame, cx + cos * dx - sin * dy, cy + sin * dx + cos * dy);
        }
        return pixels;
    }

    static double[] patch(Frame frame, double cx, double cy, double side) {
        return square(frame, cx, cy, side, SIZE);
    }

    private static double[] square(Frame frame, double cx, double cy, double side, int size) {
        double[] result = new double[size * size];
        for (int py = 0; py < size; py++) for (int px = 0; px < size; px++)
            result[py * size + px] = at(frame, cx + (px + .5 - size / 2.0) * side / size,
                    cy + (py + .5 - size / 2.0) * side / size);
        return result;
    }

    private static boolean inside(Frame frame, double cx, double cy, double side) {
        return cx - side / 2 >= 0 && cy - side / 2 >= 0
                && cx + side / 2 <= frame.width - 1 && cy + side / 2 <= frame.height - 1;
    }

    private static double at(Frame frame, double x, double y) {
        x = Math.max(0, Math.min(frame.width - 1, x - .5));
        y = Math.max(0, Math.min(frame.height - 1, y - .5));
        int ix = (int) x, iy = (int) y;
        int nx = Math.min(ix + 1, frame.width - 1), ny = Math.min(iy + 1, frame.height - 1);
        double fx = x - ix, fy = y - iy;
        return (1 - fy) * ((1 - fx) * frame.gray[iy * frame.width + ix] + fx * frame.gray[iy * frame.width + nx])
                + fy * ((1 - fx) * frame.gray[ny * frame.width + ix] + fx * frame.gray[ny * frame.width + nx]);
    }
}
