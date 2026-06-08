package com.quizarena.leaderboard.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "game_results")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class GameResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "room_id", nullable = false)
    private UUID roomId;

    @Column(name = "player_id", nullable = false)
    private UUID playerId;

    @Column(name = "final_score", nullable = false)
    private int finalScore;

    @Column(name = "final_rank", nullable = false)
    private int finalRank;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @PrePersist
    void prePersist() {
        if (completedAt == null) completedAt = LocalDateTime.now();
    }
}