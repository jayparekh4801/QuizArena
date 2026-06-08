package com.quizarena.leaderboard.controller;

import com.quizarena.leaderboard.dto.LeaderboardEntryDTO;
import com.quizarena.leaderboard.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/{roomId}")
    public List<LeaderboardEntryDTO> getLeaderboard(@PathVariable String roomId) {
        return leaderboardService.getLeaderboard(roomId);
    }
}