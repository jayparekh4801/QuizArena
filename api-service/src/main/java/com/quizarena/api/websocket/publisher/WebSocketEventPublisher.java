package com.quizarena.api.websocket.publisher;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public void broadcastToRoom(String roomId, String eventType, Object payload) {
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/" + eventType, payload);
    }
}