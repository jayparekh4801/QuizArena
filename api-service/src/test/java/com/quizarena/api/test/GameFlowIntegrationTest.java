package com.quizarena.api.test;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * End-to-end WebSocket game flow test.
 *
 * Requires all three services running (ports 8080, 8081, 8082) and
 * the V3 test quiz seeded (quiz id c1b2c3d4-e5f6-7890-abcd-ef1234567891).
 *
 * Run individually:
 *   mvn test -pl api-service -Dtest=GameFlowIntegrationTest
 *
 * Expected runtime: ~25 seconds (3 questions × 5 s + 2 × 3 s inter-question delay).
 */
class GameFlowIntegrationTest {

    private static final String HTTP    = "http://localhost:8080";
    private static final String WS_URL  = "http://localhost:8080/ws";    // SockJS endpoint
    private static final String QUIZ_ID = "c1b2c3d4-e5f6-7890-abcd-ef1234567891";

    // Correct answers for V3 test quiz questions 1-3
    private static final Map<Integer, String> ALICE_ANSWERS = Map.of(
        1, "4",      // What is 2 + 2?
        2, "Blue",   // What color is the sky on a clear day?
        3, "3"       // How many sides does a triangle have?
    );

    private final HttpClient   http   = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    @Timeout(value = 3, unit = TimeUnit.MINUTES)
    void playFullGame() throws Exception {
        log("=== QuizArena End-to-End WebSocket Test ===\n");
        long ts = System.currentTimeMillis() % 100_000L;
        String aliceName = "Alice_" + ts;
        String bobName   = "Bob_"   + ts;

        // ── 1. Register two players via GraphQL ─────────────────────────────
        String aliceId = registerPlayer(aliceName);
        String bobId   = registerPlayer(bobName);
        log("Registered  %s  (%s)", aliceName, aliceId);
        log("Registered  %s  (%s)\n", bobName, bobId);

        // ── 2. Create a room for the test quiz ──────────────────────────────
        Map<String, Object> roomData = createRoom(aliceId);
        String roomId   = (String) roomData.get("roomId");
        String joinCode = (String) roomData.get("joinCode");
        assertNotNull(roomId, "Room ID must not be null after createRoom");
        log("Room  %s  (join code: %s)\n", roomId, joinCode);

        // ── 3. Connect both players via STOMP / SockJS ──────────────────────
        BlockingQueue<Map<String, Object>> events = new LinkedBlockingQueue<>();
        WebSocketStompClient stomp = buildStompClient();

        StompSession aliceSess = connectAndSubscribe(stomp, roomId, events, aliceName);
        StompSession bobSess   = connectAndSubscribe(stomp, roomId, events, bobName);
        log("Both players connected via WebSocket\n");

        // ── 4. Players join room (triggers PlayerJoinedEvent via Kafka) ─────
        aliceSess.send("/app/player.join", Map.of("roomId", roomId, "playerId", aliceId));
        bobSess.send(  "/app/player.join", Map.of("roomId", roomId, "playerId", bobId));
        log("Sent PLAYER_JOIN — waiting for Kafka round-trip (api → player.joined → game-service)...");
        waitForPlayers(roomId, 2);
        log("Both players confirmed in room\n");

        // ── 5. Host starts the game ─────────────────────────────────────────
        aliceSess.send("/app/game.start", Map.of("roomId", roomId, "hostId", aliceId));
        log("Sent START_GAME — game loop running...\n");

        // ── 6. Game event loop ──────────────────────────────────────────────
        int questionNumber = 0;

        while (true) {
            Map<String, Object> event = events.poll(30, TimeUnit.SECONDS);
            assertNotNull(event, "Timed out (30 s) waiting for a game broadcast event");

            String type = (String) event.get("type");
            @SuppressWarnings("unchecked")
            Map<String, Object> data = (Map<String, Object>) event.get("data");

            switch (type) {

                case "GAME_STARTED", "QUESTION_ACTIVE" -> {
                    questionNumber = toInt(data.get("questionNumber"));
                    String qId = (String) data.get("questionId");
                    log("── Question %d/%s ──────────────────────────────────────",
                        questionNumber, data.get("totalQuestions"));
                    log("   %s", data.get("text"));
                    log("   Options : %s", data.get("options"));
                    log("   Timeout : %ss", data.get("timeLimit"));

                    // Alice answers correctly; Bob always answers wrong
                    String aliceAns = ALICE_ANSWERS.getOrDefault(questionNumber, "wrong");
                    aliceSess.send("/app/answer.submit", Map.of(
                        "roomId", roomId, "playerId", aliceId,
                        "questionId", qId, "answer", aliceAns));
                    bobSess.send("/app/answer.submit", Map.of(
                        "roomId", roomId, "playerId", bobId,
                        "questionId", qId, "answer", "wrong"));
                    log("   %s → \"%s\"  |  %s → \"wrong\"", aliceName, aliceAns, bobName);
                }

                case "QUESTION_END" -> {
                    log("   Correct answer : %s", data.get("correctAnswer"));
                    log("   Round scores   : %s", data.get("questionScores"));
                    log("   Running totals : %s\n", data.get("totalScores"));
                }

                case "GAME_OVER" -> {
                    log("══════════════════════════════════════════════");
                    log("                  GAME  OVER                  ");
                    log("══════════════════════════════════════════════");

                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> rankings =
                        (List<Map<String, Object>>) data.get("finalRankings");
                    assertFalse(rankings.isEmpty(), "finalRankings must not be empty");

                    for (Map<String, Object> r : rankings) {
                        log("  #%s  %-20s  %s pts",
                            r.get("rank"), r.get("username"), r.get("score"));
                    }

                    // Alice answered correctly every round — she must be ranked #1
                    String winner = (String) rankings.get(0).get("username");
                    assertEquals(aliceName, winner,
                        aliceName + " should win — she answered correctly every round");
                    log("\n[ASSERT]  %s is ranked #1  ✓", aliceName);

                    // ── 7. Leaderboard via GraphQL (leaderboard-service) ────
                    Thread.sleep(600); // give leaderboard-service time to process game.over Kafka event
                    log("\n── Leaderboard via GraphQL ─────────────────────────────");
                    List<?> lb = queryLeaderboard(roomId);
                    if (lb.isEmpty()) {
                        log("   (empty — leaderboard-service may not have processed game.over yet)");
                    } else {
                        lb.forEach(entry -> log("   %s", entry));
                    }

                    aliceSess.disconnect();
                    bobSess.disconnect();
                    stomp.stop();
                    log("\n=== Test PASSED ===");
                    return;
                }

                default -> log("[skip] unrecognised event type: %s", type);
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private WebSocketStompClient buildStompClient() {
        SockJsClient sockJs = new SockJsClient(
            List.of(new WebSocketTransport(new StandardWebSocketClient())));
        WebSocketStompClient client = new WebSocketStompClient(sockJs);
        client.setMessageConverter(new MappingJackson2MessageConverter());
        return client;
    }

    /**
     * Connects a STOMP session and subscribes to the unified room topic.
     * All game broadcasts arrive as {type, data} envelopes on /topic/room/{roomId}.
     */
    private StompSession connectAndSubscribe(WebSocketStompClient stomp, String roomId,
                                             BlockingQueue<Map<String, Object>> queue,
                                             String playerName) throws Exception {
        StompSessionHandlerAdapter handler = new StompSessionHandlerAdapter() {
            @Override
            public void handleTransportError(StompSession session, Throwable ex) {
                System.err.printf("[%s] WebSocket transport error: %s%n",
                    playerName, ex.getMessage());
            }
            @Override
            public void handleException(StompSession session, StompCommand command,
                                        StompHeaders headers, byte[] payload, Throwable ex) {
                System.err.printf("[%s] STOMP frame error: %s%n", playerName, ex.getMessage());
            }
        };

        StompSession session = stomp.connectAsync(WS_URL, handler).get(10, TimeUnit.SECONDS);

        session.subscribe("/topic/room/" + roomId, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return new TypeReference<Map<String, Object>>() {}.getType();
            }
            @Override
            @SuppressWarnings("unchecked")
            public void handleFrame(StompHeaders headers, Object payload) {
                queue.offer((Map<String, Object>) payload);
            }
        });

        return session;
    }

    /**
     * Polls GraphQL until the room shows at least {@code expectedCount} players
     * (max 5 seconds, checking every 500 ms).
     */
    private void waitForPlayers(String roomId, int expectedCount) throws Exception {
        for (int attempt = 0; attempt < 10; attempt++) {
            Map<String, Object> room = queryRoom(roomId);
            List<?> players = (List<?>) room.get("players");
            if (players != null && players.size() >= expectedCount) return;
            Thread.sleep(500);
        }
    }

    private String registerPlayer(String username) throws Exception {
        String q = "mutation { registerPlayer(username: \"%s\") { id } }".formatted(username);
        Map<String, Object> data = graphql(q);
        @SuppressWarnings("unchecked")
        Map<String, Object> player = (Map<String, Object>) data.get("registerPlayer");
        return (String) player.get("id");
    }

    private Map<String, Object> createRoom(String hostId) throws Exception {
        String q = "mutation { createRoom(hostId: \"%s\", quizId: \"%s\") { roomId joinCode status } }"
            .formatted(hostId, QUIZ_ID);
        Map<String, Object> data = graphql(q);
        @SuppressWarnings("unchecked")
        Map<String, Object> room = (Map<String, Object>) data.get("createRoom");
        return room;
    }

    private Map<String, Object> queryRoom(String roomId) throws Exception {
        String q = "{ room(roomId: \"%s\") { roomId status players { id username } } }"
            .formatted(roomId);
        Map<String, Object> data = graphql(q);
        @SuppressWarnings("unchecked")
        Map<String, Object> room = (Map<String, Object>) data.get("room");
        return room;
    }

    private List<?> queryLeaderboard(String roomId) throws Exception {
        String q = "{ leaderboard(roomId: \"%s\") { rank username score } }".formatted(roomId);
        Map<String, Object> data = graphql(q);
        return (List<?>) data.get("leaderboard");
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> graphql(String query) throws Exception {
        String body = mapper.writeValueAsString(Map.of("query", query));
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(HTTP + "/graphql"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        Map<String, Object> result = mapper.readValue(response.body(), new TypeReference<>() {});
        Object errors = result.get("errors");
        if (errors != null) throw new RuntimeException("GraphQL error: " + errors);
        return (Map<String, Object>) result.get("data");
    }

    private static int toInt(Object value) {
        if (value instanceof Integer i) return i;
        if (value instanceof Double  d) return d.intValue();
        return Integer.parseInt(value.toString());
    }

    private static void log(String fmt, Object... args) {
        System.out.printf(fmt + "%n", args);
    }
}