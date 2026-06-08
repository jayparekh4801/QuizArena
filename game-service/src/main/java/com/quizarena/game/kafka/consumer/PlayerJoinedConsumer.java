package com.quizarena.game.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizarena.game.engine.GameEngine;
import com.quizarena.game.kafka.event.PlayerJoinedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlayerJoinedConsumer {

    private final GameEngine gameEngine;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "player.joined", groupId = "game-service-group")
    public void consume(String message) {
        try {
            PlayerJoinedEvent event = objectMapper.readValue(message, PlayerJoinedEvent.class);
            gameEngine.onPlayerJoined(event.getRoomId(), event.getPlayerId(), event.getUsername());
        } catch (Exception e) {
            log.error("Failed to process player.joined event: {}", message, e);
        }
    }
}