package com.quizarena.leaderboard.redis;

import com.quizarena.leaderboard.dto.LeaderboardEntryDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class LeaderboardRedisService {

    private final StringRedisTemplate redisTemplate;

    private String key(String roomId) {
        return "leaderboard:" + roomId;
    }

    public void incrementScore(String roomId, String playerId, int delta) {
        redisTemplate.opsForZSet().incrementScore(key(roomId), playerId, delta);
    }

    public List<LeaderboardEntryDTO> getLeaderboard(String roomId) {
        Set<ZSetOperations.TypedTuple<String>> entries =
                redisTemplate.opsForZSet().reverseRangeWithScores(key(roomId), 0, -1);

        if (entries == null || entries.isEmpty()) return Collections.emptyList();

        List<LeaderboardEntryDTO> result = new ArrayList<>();
        int rank = 1;
        for (ZSetOperations.TypedTuple<String> entry : entries) {
            result.add(LeaderboardEntryDTO.builder()
                    .rank(rank++)
                    .playerId(entry.getValue())
                    .score(entry.getScore() != null ? entry.getScore().intValue() : 0)
                    .build());
        }
        return result;
    }

    public void expireLeaderboard(String roomId) {
        redisTemplate.expire(key(roomId), 1, TimeUnit.HOURS);
    }
}