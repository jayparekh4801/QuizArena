package com.quizarena.game.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerSubmittedEvent {
    private String roomId;
    private String playerId;
    private String questionId;
    private String answer;
}