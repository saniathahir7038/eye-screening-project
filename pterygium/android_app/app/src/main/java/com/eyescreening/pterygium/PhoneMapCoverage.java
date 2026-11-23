package com.eyescreening.pterygium;

import java.util.Locale;

final class PhoneMapCoverage {
    private PhoneMapCoverage() {}

    static String describe(int supported) {
        int total = PhoneMapMath.ANGLES;
        if (supported < 0 || supported > total) {
            return "Ring coverage unavailable for this saved result. Generate maps again to check it.";
        }
        String coverage = String.format(Locale.US, "Ring coverage: %d of %d directions (%.1f%%).",
                supported, total, 100.0 * supported / total);
        if (supported == total) {
            return coverage;
        }
        return coverage + " " + (total - supported) + " directions had limited ring data."
                + "\nIf you see a large grey gap, centre the reflections and keep the outer rings visible before retaking.";
    }
}
