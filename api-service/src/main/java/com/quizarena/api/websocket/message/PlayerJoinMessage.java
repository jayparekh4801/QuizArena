package com.quizarena.api.websocket.message;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlayerJoinMessage {
    private String roomId;
    private String playerId;
}