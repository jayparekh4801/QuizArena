package com.quizarena.game.engine;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class QuestionSnapshot {
    private final String questionId;
    private final String text;
    private final List<String> options;
    private final String correctAnswer;
    private final int timeLimitSeconds;
}