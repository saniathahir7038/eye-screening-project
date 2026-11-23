package com.eyescreening.pterygium;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class RingPhotoCheckTest {
    @Test public void joinsAGapAcrossZeroAndIgnoresSmallBreaks() {
        boolean[][] valid = new boolean[21][360];
        for (boolean[] ring : valid) {
            Arrays.fill(ring, true);
            Arrays.fill(ring, 350, 360, false);
            Arrays.fill(ring, 0, 12, false);
            Arrays.fill(ring, 180, 187, false);
        }
        RingPhotoCheck result = RingPhotoCheck.from(new PhoneMapMath.Located(null, valid, 0));
        assertEquals(1, result.gaps.size());
        assertEquals(350, result.gaps.get(0).start);
        assertEquals(22, result.gaps.get(0).length);
    }

    @Test public void showsAFullCircleWhenEveryDirectionIsLimited() {
        RingPhotoCheck result = RingPhotoCheck.from(new PhoneMapMath.Located(null, new boolean[21][360], 0));
        assertEquals(1, result.gaps.size());
        assertEquals(360, result.gaps.get(0).length);
    }
}
