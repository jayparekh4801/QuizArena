package com.quizarena.leaderboard.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizarena.leaderboard.kafka.event.ScoreUpdatedEvent;
import com.quizarena.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScoreUpdatedConsumer {

    private final LeaderboardService leaderboardService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "score.updated", groupId = "leaderboard-service-group")
    public void consume(String message) {
        try {
            ScoreUpdatedEvent event = objectMapper.readValue(message, ScoreUpdatedEvent.class);
            leaderboardService.onScoreUpdated(event.getRoomId(), event.getPlayerId(), event.getScoreDelta());
        } catch (Exception e) {
            log.error("Failed to process score.updated event: {}", message, e);
        }
    }
}