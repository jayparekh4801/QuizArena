package com.quizarena.game.kafka.producer;

import com.quizarena.game.kafka.event.GameBroadcastEvent;
import com.quizarena.game.kafka.event.GameOverEvent;
import com.quizarena.game.kafka.event.ScoreUpdatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GameEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishBroadcast(GameBroadcastEvent event) {
        kafkaTemplate.send("game.event.broadcast", event.getRoomId(), event);
    }

    public void publishScoreUpdated(ScoreUpdatedEvent event) {
        kafkaTemplate.send("score.updated", event.getRoomId(), event);
    }

    public void publishGameOver(GameOverEvent event) {
        kafkaTemplate.send("game.over", event.getRoomId(), event);
    }
}