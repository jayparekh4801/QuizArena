package com.quizarena.api.graphql;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;
import com.quizarena.api.entity.Player;
import com.quizarena.api.entity.Room;
import com.quizarena.api.graphql.dto.PlayerDTO;
import com.quizarena.api.graphql.dto.RoomDTO;
import com.quizarena.api.service.PlayerService;
import com.quizarena.api.service.RoomService;
import lombok.RequiredArgsConstructor;

import java.util.Collections;
import java.util.UUID;

@DgsComponent
@RequiredArgsConstructor
public class MutationDataFetcher {

    private final RoomService roomService;
    private final PlayerService playerService;

    @DgsMutation
    public PlayerDTO registerPlayer(@InputArgument String username) {
        Player player = playerService.registerPlayer(username);
        return PlayerDTO.builder()
                .id(player.getId().toString())
                .username(player.getUsername())
                .score(0)
                .build();
    }

    @DgsMutation
    public RoomDTO createRoom(@InputArgument String hostId, @InputArgument String quizId) {
        Room room = roomService.createRoom(UUID.fromString(hostId), UUID.fromString(quizId));
        return RoomDTO.builder()
                .roomId(room.getId().toString())
                .joinCode(room.getJoinCode())
                .status(room.getStatus())
                .players(Collections.emptyList())
                .currentQuestion(null)
                .build();
    }
}