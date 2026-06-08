package com.quizarena.api.service;

import com.quizarena.api.entity.Player;
import com.quizarena.api.entity.Quiz;
import com.quizarena.api.entity.Room;
import com.quizarena.api.repository.PlayerRepository;
import com.quizarena.api.repository.QuizRepository;
import com.quizarena.api.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final PlayerRepository playerRepository;
    private final QuizRepository quizRepository;

    private static final String JOIN_CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public Room createRoom(UUID hostId, UUID quizId) {
        Player host = playerRepository.findById(hostId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + hostId));
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Quiz not found: " + quizId));

        Room room = Room.builder()
                .joinCode(generateUniqueJoinCode())
                .host(host)
                .quiz(quiz)
                .status("WAITING")
                .build();
        return roomRepository.save(room);
    }

    @Transactional(readOnly = true)
    public Room getRoom(UUID roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
    }

    @Transactional
    public Room addPlayerToRoom(UUID roomId, UUID playerId) {
        Room room = getRoom(roomId);
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));

        boolean alreadyInRoom = room.getPlayers().stream()
                .anyMatch(p -> p.getId().equals(playerId));
        if (!alreadyInRoom) {
            room.getPlayers().add(player);
            roomRepository.save(room);
        }
        return room;
    }

    @Transactional
    public void updateRoomStatus(UUID roomId, String status) {
        Room room = getRoom(roomId);
        room.setStatus(status);
        roomRepository.save(room);
    }

    private String generateUniqueJoinCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(JOIN_CODE_CHARS.charAt(random.nextInt(JOIN_CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (roomRepository.findByJoinCode(code).isPresent());
        return code;
    }
}
