package com.quizarena.api.websocket.message;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmitAnswerMessage {
    private String roomId;
    private String playerId;
    private String questionId;
    private String answer;
}