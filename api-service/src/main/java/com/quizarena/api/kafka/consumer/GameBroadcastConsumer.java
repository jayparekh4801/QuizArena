package com.quizarena.api.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizarena.api.kafka.event.GameBroadcastEvent;
import com.quizarena.api.websocket.publisher.WebSocketEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameBroadcastConsumer {

    private final WebSocketEventPublisher webSocketEventPublisher;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "game.event.broadcast", groupId = "api-service-group")
    public void consume(String message) {
        try {
            GameBroadcastEvent event = objectMapper.readValue(message, GameBroadcastEvent.class);
            webSocketEventPublisher.broadcastToRoom(event.getRoomId(), event.getEventType(), event.getPayload());
            log.debug("Broadcasted {} to room {}", event.getEventType(), event.getRoomId());
        } catch (Exception e) {
            log.error("Failed to process game.event.broadcast: {}", message, e);
        }
    }
}