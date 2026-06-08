package com.quizarena.game.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameBroadcastEvent {
    private String roomId;
    private String eventType;
    private Map<String, Object> payload;
}