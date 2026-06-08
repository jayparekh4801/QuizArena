package com.quizarena.api.graphql;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import com.quizarena.api.client.LeaderboardClient;
import com.quizarena.api.entity.Room;
import com.quizarena.api.graphql.dto.LeaderboardEntryDTO;
import com.quizarena.api.graphql.dto.PlayerDTO;
import com.quizarena.api.graphql.dto.RoomDTO;
import com.quizarena.api.service.RoomService;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@DgsComponent
@RequiredArgsConstructor
public class RoomDataFetcher {

    private final RoomService roomService;
    private final LeaderboardClient leaderboardClient;

    @DgsQuery
    public RoomDTO room(@InputArgument String roomId) {
        Room room = roomService.getRoom(UUID.fromString(roomId));
        return toRoomDTO(room);
    }

    @DgsQuery
    public List<LeaderboardEntryDTO> leaderboard(@InputArgument String roomId) {
        Room room = roomService.getRoom(UUID.fromString(roomId));
        Map<String, String> playerNames = room.getPlayers().stream()
                .collect(Collectors.toMap(
                        p -> p.getId().toString(),
                        p -> p.getUsername()
                ));
        return leaderboardClient.getLeaderboard(roomId, playerNames);
    }

    private RoomDTO toRoomDTO(Room room) {
        List<PlayerDTO> players = room.getPlayers().stream()
                .map(p -> PlayerDTO.builder()
                        .id(p.getId().toString())
                        .username(p.getUsername())
                        .score(0)
                        .build())
                .toList();

        return RoomDTO.builder()
                .roomId(room.getId().toString())
                .joinCode(room.getJoinCode())
                .status(room.getStatus())
                .players(players)
                .currentQuestion(null)
                .build();
    }
}