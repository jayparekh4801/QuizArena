package com.quizarena.game.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizarena.game.engine.GameEngine;
import com.quizarena.game.kafka.event.AnswerSubmittedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AnswerSubmittedConsumer {

    private final GameEngine gameEngine;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "answer.submitted", groupId = "game-service-group")
    public void consume(String message) {
        try {
            AnswerSubmittedEvent event = objectMapper.readValue(message, AnswerSubmittedEvent.class);
            gameEngine.onAnswerSubmitted(
                    event.getRoomId(),
                    event.getPlayerId(),
                    event.getQuestionId(),
                    event.getAnswer()
            );
        } catch (Exception e) {
            log.error("Failed to process answer.submitted event: {}", message, e);
        }
    }
}