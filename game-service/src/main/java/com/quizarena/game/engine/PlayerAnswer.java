package com.quizarena.game.engine;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlayerAnswer {
    private final String playerId;
    private final String answer;
    private final long submittedAt;
}