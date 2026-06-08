package com.quizarena.game.engine;

import org.springframework.stereotype.Component;

@Component
public class ScoreCalculator {

    private static final int MAX_SCORE_PER_QUESTION = 1000;

    public int calculate(String submitted, String correct, long questionStartTime, long submittedAt, int timeLimitSeconds) {
        if (!submitted.equalsIgnoreCase(correct.trim())) return 0;

        long timeTakenMs = submittedAt - questionStartTime;
        long timeLimitMs = timeLimitSeconds * 1000L;
        long timeRemainingMs = Math.max(0, timeLimitMs - timeTakenMs);

        return (int) (MAX_SCORE_PER_QUESTION * timeRemainingMs / timeLimitMs);
    }
}