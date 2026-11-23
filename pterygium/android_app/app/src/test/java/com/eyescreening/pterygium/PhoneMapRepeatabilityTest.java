package com.eyescreening.pterygium;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

public class PhoneMapRepeatabilityTest {
    @Test public void ranksOnlySharedPixelsAndTracksChangingSteepAreas() {
        PhoneMapRepeatability.Result result = PhoneMapRepeatability.classify(Arrays.asList(
                new double[]{1, 2, 3, 8, 9, 100, Double.NaN},
                new double[]{1, 2, 3, 9, 8, Double.NaN, Double.NaN}));
        assertArrayEquals(new int[]{2, 2, 2, 3, 3, 1, 0}, result.classes);
        assertEquals(5, result.shared);
        assertEquals(0, result.persistent);
    }

    @Test public void sharedCoverageRejectsHalfTheRingField() {
        int size = 31;
        int[] half = new int[size * size];
        for (int i = 0; i < half.length; i++) {
            if (i % size >= size / 2) half[i] = PhoneMapRepeatability.ALWAYS;
        }
        PhoneMapRepeatability.Result map = new PhoneMapRepeatability.Result(half, 496, 496);
        assertEquals(PhoneMapRepeatability.Outcome.INSUFFICIENT_COVERAGE,
                PhoneMapRepeatability.outcome(map, map, size));
    }

    @Test public void requiresConnectedTangentialRegionForPositiveRepeatabilityResult() {
        int size = 31;
        int[] classes = new int[size * size];
        Arrays.fill(classes, PhoneMapRepeatability.LOWER);
        int middle = classes.length / 2;
        for (int i = 0; i < 5; i++) classes[middle - 10 + i * 3] = PhoneMapRepeatability.ALWAYS;
        PhoneMapRepeatability.Result map = new PhoneMapRepeatability.Result(classes, classes.length, 5);
        assertEquals(PhoneMapRepeatability.Outcome.INCONCLUSIVE,
                PhoneMapRepeatability.outcome(map, map, size));
        Arrays.fill(classes, PhoneMapRepeatability.LOWER);
        Arrays.fill(classes, middle - 2, middle + 3, PhoneMapRepeatability.ALWAYS);
        assertEquals(PhoneMapRepeatability.Outcome.CONSISTENT_REGION,
                PhoneMapRepeatability.outcome(map, map, size));
    }

    @Test public void keepsTheSteepRegionWhenOverallPowerShifts() {
        PhoneMapRepeatability.Result result = PhoneMapRepeatability.classify(Arrays.asList(
                new double[]{1, 2, 3, 4, 5}, new double[]{101, 102, 103, 104, 105}));
        assertArrayEquals(new int[]{2, 2, 2, 2, 4}, result.classes);
        assertEquals(1, result.persistent);
    }
}
