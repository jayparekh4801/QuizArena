package com.quizarena.leaderboard.service;

import com.quizarena.leaderboard.dto.LeaderboardEntryDTO;
import com.quizarena.leaderboard.entity.GameResult;
import com.quizarena.leaderboard.kafka.event.GameOverEvent;
import com.quizarena.leaderboard.redis.LeaderboardRedisService;
import com.quizarena.leaderboard.repository.GameResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LeaderboardService {

    private final LeaderboardRedisService redisService;
    private final GameResultRepository gameResultRepository;

    public void onScoreUpdated(String roomId, String playerId, int scoreDelta) {
        redisService.incrementScore(roomId, playerId, scoreDelta);
        log.debug("Score updated: room={} player={} delta={}", roomId, playerId, scoreDelta);
    }

    @Transactional
    public void onGameOver(String roomId, List<GameOverEvent.PlayerRankEntry> finalRankings) {
        List<GameResult> results = finalRankings.stream()
                .map(entry -> GameResult.builder()
                        .roomId(UUID.fromString(roomId))
                        .playerId(UUID.fromString(entry.getPlayerId()))
                        .finalScore(entry.getScore())
                        .finalRank(entry.getRank())
                        .build())
                .toList();

        gameResultRepository.saveAll(results);
        log.info("Persisted {} final results for room {}", results.size(), roomId);

        // Keep Redis key alive for 1 hour after game ends so live queries still work
        redisService.expireLeaderboard(roomId);
    }

    public List<LeaderboardEntryDTO> getLeaderboard(String roomId) {
        return redisService.getLeaderboard(roomId);
    }
}