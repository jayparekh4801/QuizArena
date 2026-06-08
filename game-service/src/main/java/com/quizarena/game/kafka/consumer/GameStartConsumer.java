package com.quizarena.game.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizarena.game.engine.GameEngine;
import com.quizarena.game.kafka.event.GameStartEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameStartConsumer {

    private final GameEngine gameEngine;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "game.start", groupId = "game-service-group")
    public void consume(String message) {
        try {
            GameStartEvent event = objectMapper.readValue(message, GameStartEvent.class);
            gameEngine.startGame(event.getRoomId(), event.getQuizId());
        } catch (Exception e) {
            log.error("Failed to process game.start event: {}", message, e);
        }
    }
}