package com.quizarena.api.kafka.producer;

import com.quizarena.api.kafka.event.AnswerSubmittedEvent;
import com.quizarena.api.kafka.event.GameStartEvent;
import com.quizarena.api.kafka.event.PlayerJoinedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPlayerJoined(PlayerJoinedEvent event) {
        kafkaTemplate.send("player.joined", event.getRoomId(), event);
    }

    public void publishAnswerSubmitted(AnswerSubmittedEvent event) {
        kafkaTemplate.send("answer.submitted", event.getRoomId(), event);
    }

    public void publishGameStart(GameStartEvent event) {
        kafkaTemplate.send("game.start", event.getRoomId(), event);
    }
}