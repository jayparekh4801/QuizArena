package com.quizarena.leaderboard.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizarena.leaderboard.kafka.event.GameOverEvent;
import com.quizarena.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameOverConsumer {

    private final LeaderboardService leaderboardService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "game.over", groupId = "leaderboard-service-group")
    public void consume(String message) {
        try {
            GameOverEvent event = objectMapper.readValue(message, GameOverEvent.class);
            leaderboardService.onGameOver(event.getRoomId(), event.getFinalRankings());
        } catch (Exception e) {
            log.error("Failed to process game.over event: {}", message, e);
        }
    }
}