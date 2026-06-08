package com.quizarena.leaderboard.kafka.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GameOverEvent {
    private String roomId;
    private List<PlayerRankEntry> finalRankings;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PlayerRankEntry {
        private int rank;
        private String playerId;
        private int score;
    }
}