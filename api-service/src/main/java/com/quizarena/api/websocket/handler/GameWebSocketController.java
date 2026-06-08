package com.quizarena.api.websocket.handler;

import com.quizarena.api.entity.Room;
import com.quizarena.api.kafka.event.AnswerSubmittedEvent;
import com.quizarena.api.kafka.event.GameStartEvent;
import com.quizarena.api.kafka.event.PlayerJoinedEvent;
import com.quizarena.api.kafka.producer.GameEventProducer;
import com.quizarena.api.service.PlayerService;
import com.quizarena.api.service.RoomService;
import com.quizarena.api.websocket.message.PlayerJoinMessage;
import com.quizarena.api.websocket.message.StartGameMessage;
import com.quizarena.api.websocket.message.SubmitAnswerMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class GameWebSocketController {

    private final GameEventProducer gameEventProducer;
    private final RoomService roomService;
    private final PlayerService playerService;

    @MessageMapping("/player.join")
    public void handlePlayerJoin(PlayerJoinMessage msg) {
        var player = playerService.getPlayer(UUID.fromString(msg.getPlayerId()));
        roomService.addPlayerToRoom(UUID.fromString(msg.getRoomId()), player.getId());
        gameEventProducer.publishPlayerJoined(
                PlayerJoinedEvent.builder()
                        .roomId(msg.getRoomId())
                        .playerId(msg.getPlayerId())
                        .username(player.getUsername())
                        .build()
        );
    }

    @MessageMapping("/game.start")
    public void handleStartGame(StartGameMessage msg) {
        Room room = roomService.getRoom(UUID.fromString(msg.getRoomId()));
        roomService.updateRoomStatus(UUID.fromString(msg.getRoomId()), "IN_PROGRESS");
        gameEventProducer.publishGameStart(
                GameStartEvent.builder()
                        .roomId(msg.getRoomId())
                        .quizId(room.getQuiz().getId().toString())
                        .hostId(msg.getHostId())
                        .build()
        );
    }

    @MessageMapping("/answer.submit")
    public void handleSubmitAnswer(SubmitAnswerMessage msg) {
        gameEventProducer.publishAnswerSubmitted(
                AnswerSubmittedEvent.builder()
                        .roomId(msg.getRoomId())
                        .playerId(msg.getPlayerId())
                        .questionId(msg.getQuestionId())
                        .answer(msg.getAnswer())
                        .build()
        );
    }
}