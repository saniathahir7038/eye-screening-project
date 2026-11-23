package com.eyescreening.pterygium;

import java.util.ArrayList;
import java.util.List;

final class RingPhotoCheck {
    // Capture guidance heuristic based on the three handheld examples.
    // A direction can contain up to 21 tracked features.
    private static final int MIN_FEATURES = 15;
    private static final int MIN_GAP_DEGREES = 20;
    final List<Gap> gaps = new ArrayList<>();

    static RingPhotoCheck from(PhoneMapMath.Located located) {
        int angles = PhoneMapMath.ANGLES;
        boolean[] limited = new boolean[angles];
        int good = -1;
        for (int angle = 0; angle < angles; angle++) {
            int features = 0;
            for (boolean[] ring : located.valid) if (ring[angle]) features++;
            limited[angle] = features < MIN_FEATURES;
            if (!limited[angle]) good = angle;
        }
        RingPhotoCheck result = new RingPhotoCheck();
        if (good < 0) {
            result.gaps.add(new Gap(0, angles));
            return result;
        }
        int run = 0;
        for (int offset = 1; offset <= angles; offset++) {
            int angle = (good + offset) % angles;
            if (limited[angle]) {
                run++;
            } else {
                if (run >= MIN_GAP_DEGREES) result.gaps.add(new Gap((angle - run + angles) % angles, run));
                run = 0;
            }
        }
        return result;
    }

    boolean hasGap() { return !gaps.isEmpty(); }

    static final class Gap {
        final int start, length;

        Gap(int start, int length) {
            this.start = start;
            this.length = length;
        }
    }
}
