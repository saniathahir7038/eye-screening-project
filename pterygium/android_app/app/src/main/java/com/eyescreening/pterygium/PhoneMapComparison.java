package com.eyescreening.pterygium;

import java.util.Arrays;

final class PhoneMapComparison {
    static final int NEITHER = 0, FIRST_ONLY = 1, SECOND_ONLY = 2, BOTH = 3;
    final int[] coverage;
    final double[] axialDifference, tangentialDifference;
    final int shared, union;

    PhoneMapComparison(PhoneMapMath.Maps first, PhoneMapMath.Maps second) {
        if (first.size != second.size) throw new IllegalArgumentException("Map grids differ.");
        int count = first.size * first.size;
        coverage = new int[count];
        axialDifference = new double[count];
        tangentialDifference = new double[count];
        Arrays.fill(axialDifference, Double.NaN);
        Arrays.fill(tangentialDifference, Double.NaN);
        int common = 0, covered = 0;
        for (int i = 0; i < count; i++) {
            boolean a = first.supported[i], b = second.supported[i];
            coverage[i] = (a ? FIRST_ONLY : 0) | (b ? SECOND_ONLY : 0);
            if (a || b) covered++;
            if (a && b) {
                common++;
                axialDifference[i] = Math.abs(first.axial[i] - second.axial[i]);
                tangentialDifference[i] = Math.abs(first.tangential[i] - second.tangential[i]);
            }
        }
        shared = common;
        union = covered;
    }
}
