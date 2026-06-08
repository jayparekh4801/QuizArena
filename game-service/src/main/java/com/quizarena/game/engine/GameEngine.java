package com.quizarena.game.engine;

import com.quizarena.game.entity.Question;
import com.quizarena.game.kafka.event.GameBroadcastEvent;
import com.quizarena.game.kafka.event.GameOverEvent;
import com.quizarena.game.kafka.event.ScoreUpdatedEvent;
import com.quizarena.game.kafka.producer.GameEventProducer;
import com.quizarena.game.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class GameEngine {

    private final ConcurrentHashMap<String, GameSession> sessions = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);

    private final QuestionRepository questionRepository;
    private final GameEventProducer gameEventProducer;
    private final ScoreCalculator scoreCalculator;

    public void onPlayerJoined(String roomId, String playerId, String username) {
        GameSession session = sessions.computeIfAbsent(roomId, GameSession::new);
        if (session.getState() == GameState.WAITING) {
            session.addPlayer(playerId, username);
            log.info("Player {} ({}) joined room {}", username, playerId, roomId);
        }
    }

    public void startGame(String roomId, String quizId) {
        GameSession session = sessions.computeIfAbsent(roomId, GameSession::new);
        if (session.getState() != GameState.WAITING) {
            log.warn("Cannot start game for room {}: already in state {}", roomId, session.getState());
            return;
        }

        List<Question> questions = questionRepository.findByQuizIdOrderByOrderIndex(UUID.fromString(quizId));
        if (questions.isEmpty()) {
            log.error("No questions found for quiz {} — game start aborted for room {}", quizId, roomId);
            return;
        }

        List<QuestionSnapshot> snapshots = questions.stream()
                .map(q -> new QuestionSnapshot(
                        q.getId().toString(),
                        q.getQuestionText(),
                        q.getOptions(),
                        q.getCorrectAnswer(),
                        q.getTimeLimitSeconds()
                ))
                .toList();

        session.loadQuestions(snapshots);
        session.setState(GameState.QUESTION_ACTIVE);
        broadcastQuestion(session, 0);
        log.info("Game started for room {} with {} questions", roomId, snapshots.size());
    }

    public void onAnswerSubmitted(String roomId, String playerId, String questionId, String answer) {
        GameSession session = sessions.get(roomId);
        if (session == null || session.getState() != GameState.QUESTION_ACTIVE) return;

        if (!session.getCurrentQuestion().getQuestionId().equals(questionId)) return;

        session.recordAnswer(playerId, new PlayerAnswer(playerId, answer, System.currentTimeMillis()));
        log.debug("Answer recorded for player {} in room {}", playerId, roomId);
    }

    private void broadcastQuestion(GameSession session, int index) {
        session.setCurrentQuestionIndex(index);
        session.clearCurrentAnswers();
        session.setQuestionStartTime(System.currentTimeMillis());

        QuestionSnapshot q = session.getCurrentQuestion();
        String eventType = index == 0 ? "GAME_STARTED" : "QUESTION_ACTIVE";

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("questionId", q.getQuestionId());
        payload.put("text", q.getText());
        payload.put("options", q.getOptions());
        payload.put("timeLimit", q.getTimeLimitSeconds());
        payload.put("questionNumber", index + 1);
        payload.put("totalQuestions", session.getTotalQuestions());

        gameEventProducer.publishBroadcast(GameBroadcastEvent.builder()
                .roomId(session.getRoomId())
                .eventType(eventType)
                .payload(payload)
                .build());

        scheduler.schedule(
                () -> evaluateQuestion(session.getRoomId()),
                q.getTimeLimitSeconds(),
                TimeUnit.SECONDS
        );
    }

    private void evaluateQuestion(String roomId) {
        GameSession session = sessions.get(roomId);
        if (session == null || session.getState() == GameState.GAME_OVER) return;

        session.setState(GameState.EVALUATING);
        QuestionSnapshot q = session.getCurrentQuestion();

        Map<String, Integer> questionScores = new LinkedHashMap<>();
        for (String playerId : session.getPlayerIds()) {
            PlayerAnswer playerAnswer = session.getAnswer(playerId);
            int score = 0;
            if (playerAnswer != null) {
                score = scoreCalculator.calculate(
                        playerAnswer.getAnswer(),
                        q.getCorrectAnswer(),
                        session.getQuestionStartTime(),
                        playerAnswer.getSubmittedAt(),
                        q.getTimeLimitSeconds()
                );
            }
            questionScores.put(playerId, score);
            session.addToTotalScore(playerId, score);

            gameEventProducer.publishScoreUpdated(ScoreUpdatedEvent.builder()
                    .roomId(roomId)
                    .playerId(playerId)
                    .scoreDelta(score)
                    .build());
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("correctAnswer", q.getCorrectAnswer());
        payload.put("questionScores", questionScores);
        payload.put("totalScores", session.getTotalScores());

        gameEventProducer.publishBroadcast(GameBroadcastEvent.builder()
                .roomId(roomId)
                .eventType("QUESTION_END")
                .payload(payload)
                .build());

        int nextIndex = session.getCurrentQuestionIndex() + 1;
        if (nextIndex < session.getTotalQuestions()) {
            scheduler.schedule(() -> {
                session.setState(GameState.QUESTION_ACTIVE);
                broadcastQuestion(session, nextIndex);
            }, 3, TimeUnit.SECONDS);
        } else {
            scheduler.schedule(() -> endGame(roomId), 3, TimeUnit.SECONDS);
        }
    }

    private void endGame(String roomId) {
        GameSession session = sessions.get(roomId);
        if (session == null) return;

        session.setState(GameState.GAME_OVER);

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(session.getTotalScores().entrySet());
        sorted.sort(Map.Entry.<String, Integer>comparingByValue().reversed());

        List<GameOverEvent.PlayerRankEntry> finalRankings = new ArrayList<>();
        List<Map<String, Object>> broadcastRankings = new ArrayList<>();

        for (int i = 0; i < sorted.size(); i++) {
            String playerId = sorted.get(i).getKey();
            int score = sorted.get(i).getValue();
            finalRankings.add(GameOverEvent.PlayerRankEntry.builder()
                    .rank(i + 1).playerId(playerId).score(score).build());

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("rank", i + 1);
            entry.put("playerId", playerId);
            entry.put("username", session.getUsername(playerId));
            entry.put("score", score);
            broadcastRankings.add(entry);
        }

        gameEventProducer.publishGameOver(GameOverEvent.builder()
                .roomId(roomId)
                .finalRankings(finalRankings)
                .build());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("finalRankings", broadcastRankings);
        payload.put("winner", broadcastRankings.isEmpty() ? null : broadcastRankings.get(0).get("username"));

        gameEventProducer.publishBroadcast(GameBroadcastEvent.builder()
                .roomId(roomId)
                .eventType("GAME_OVER")
                .payload(payload)
                .build());

        sessions.remove(roomId);
        log.info("Game over for room {}", roomId);
    }
}