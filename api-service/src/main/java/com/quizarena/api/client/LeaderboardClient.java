package com.quizarena.api.client;

import com.quizarena.api.graphql.dto.LeaderboardEntryDTO;
import com.quizarena.api.graphql.dto.PlayerDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class LeaderboardClient {

    private final RestClient restClient;

    public LeaderboardClient(@Value("${leaderboard.service.url}") String baseUrl) {
        this.restClient = RestClient.builder().baseUrl(baseUrl).build();
    }

    public List<LeaderboardEntryDTO> getLeaderboard(String roomId, Map<String, String> playerNames) {
        try {
            List<LeaderboardRaw> raw = restClient.get()
                    .uri("/leaderboard/{roomId}", roomId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (raw == null) return Collections.emptyList();

            return raw.stream()
                    .map(entry -> LeaderboardEntryDTO.builder()
                            .rank(entry.rank())
                            .username(playerNames.getOrDefault(entry.playerId(), entry.playerId()))
                            .score(entry.score())
                            .build())
                    .toList();
        } catch (Exception e) {
            log.warn("Could not reach leaderboard-service for room {}: {}", roomId, e.getMessage());
            return Collections.emptyList();
        }
    }

    private record LeaderboardRaw(int rank, String playerId, int score) {}
}