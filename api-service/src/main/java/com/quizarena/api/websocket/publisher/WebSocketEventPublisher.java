package com.quizarena.api.websocket.publisher;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class WebSocketEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public void broadcastToRoom(String roomId, String eventType, Object payload) {
        // Unified envelope topic — clients subscribe once and see all event types
        Map<String, Object> envelope = new LinkedHashMap<>();
        envelope.put("type", eventType);
        envelope.put("data", payload);
        messagingTemplate.convertAndSend("/topic/room/" + roomId, envelope);

        // Event-specific topic for clients that want server-side filtering
        messagingTemplate.convertAndSend("/topic/room/" + roomId + "/" + eventType, payload);
    }
}