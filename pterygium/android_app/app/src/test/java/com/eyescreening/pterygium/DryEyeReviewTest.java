package com.eyescreening.pterygium;

import org.junit.Test;
import static org.junit.Assert.*;

public class DryEyeReviewTest {
    @Test public void unansweredSymptomsDoNotProduceACompletedReview() {
        DryEyeReview.Result result = DryEyeReview.assess("EARLY_SIGNAL_CHANGE", new int[]{1, 0, 3});
        assertFalse(result.complete);
        assertEquals("Complete the symptom check", result.heading);
    }
    @Test public void frequentSymptomsRecommendAssessmentEvenWithAnInconclusiveVideo() {
        DryEyeReview.Result result = DryEyeReview.assess("INCONCLUSIVE", new int[]{1, 3, 1});
        assertTrue(result.complete);
        assertEquals("Eye examination recommended", result.heading);
        assertTrue(result.explanation.contains("Frequent symptoms"));
    }
    @Test public void earlyVideoSignalWithNoFrequentSymptomsKeepsItsCauseUnconfirmed() {
        DryEyeReview.Result result = DryEyeReview.assess("EARLY_SIGNAL_CHANGE", new int[]{1, 2, 1});
        assertEquals("Early ring change observed", result.heading);
        assertTrue(result.explanation.contains("cause is unconfirmed"));
    }
    @Test public void incompleteVideoCannotProduceANoChangeResult() {
        DryEyeReview.Result result = DryEyeReview.assess("PARTIAL_OBSERVATION", new int[]{1, 1, 1});
        assertEquals("Video result inconclusive", result.heading);
    }
    @Test public void adequateNoChangeVideoIsReportedAsAnObservation() {
        DryEyeReview.Result result = DryEyeReview.assess("NO_SIGNAL_CHANGE", new int[]{1, 1, 1});
        assertEquals("No early ring change observed", result.heading);
    }
}
