package com.eyescreening.pterygium;

/** Unscored symptom history alongside an experimental video measurement. */
final class DryEyeReview {
    static final String[] QUESTIONS = {
            "Dry or gritty feeling",
            "Burning or stinging",
            "Vision briefly blurs and clears after blinking"
    };
    static final String[] ANSWERS = {
            "Select an answer", "Never", "Occasionally", "Often", "Every day"
    };

    static final class Result {
        final String heading, explanation;
        final boolean complete;
        Result(String heading, String explanation, boolean complete) {
            this.heading = heading; this.explanation = explanation; this.complete = complete;
        }
    }

    static Result assess(String videoState, int[] answers) {
        if (answers == null || answers.length != QUESTIONS.length)
            throw new IllegalArgumentException("Answer all symptom questions");
        boolean frequent = false;
        for (int answer : answers) {
            if (answer < 0 || answer >= ANSWERS.length)
                throw new IllegalArgumentException("Invalid symptom answer");
            if (answer == 0) return new Result("Complete the symptom check",
                    "Answer the three questions about the past seven days.", false);
            frequent |= answer >= 3;
        }
        boolean early = "EARLY_SIGNAL_CHANGE".equals(videoState);
        if (frequent) {
            return new Result("Eye examination recommended",
                    early
                            ? "Frequent symptoms and an early ring-signal change were recorded. An eye-care professional can assess whether dry eye or another condition explains them."
                            : "Frequent symptoms were reported. Arrange an eye examination even if this video showed no early change or could not be timed reliably.", true);
        }
        if (early) return new Result("Early ring change observed",
                "No frequent symptoms were reported. The video change could reflect tear-film, focus, lighting or eye-position changes. Its cause is unconfirmed.", true);
        if ("NO_SIGNAL_CHANGE".equals(videoState)) return new Result("No early ring change observed",
                "No frequent symptoms were reported and the app followed the rings for at least ten seconds without a sustained change. Further assessment is appropriate if symptoms develop or persist.", true);
        if ("SIGNAL_CHANGE".equals(videoState)) return new Result("Later ring change observed",
                "No frequent symptoms were reported. The app observed a later image change whose cause is unconfirmed.", true);
        return new Result("Video result inconclusive",
                "The video did not provide a reliable timing result. The symptom answers remain available for discussion with an eye-care professional.", true);
    }

    private DryEyeReview() {}
}
