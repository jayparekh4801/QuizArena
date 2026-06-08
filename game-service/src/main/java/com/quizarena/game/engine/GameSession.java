package com.quizarena.game.engine;

import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter
public class GameSession {

    private final String roomId;

    @Setter private volatile GameState state = GameState.WAITING;
    @Setter private volatile int currentQuestionIndex = 0;
    @Setter private volatile long questionStartTime;

    private List<QuestionSnapshot> questions = Collections.emptyList();
    private final Map<String, String> playerUsernames = new ConcurrentHashMap<>();
    private final Map<String, Integer> totalScores = new ConcurrentHashMap<>();
    private volatile Map<String, PlayerAnswer> currentAnswers = new ConcurrentHashMap<>();

    public GameSession(String roomId) {
        this.roomId = roomId;
    }

    public void addPlayer(String playerId, String username) {
        playerUsernames.putIfAbsent(playerId, username);
        totalScores.putIfAbsent(playerId, 0);
    }

    public List<String> getPlayerIds() {
        return new ArrayList<>(playerUsernames.keySet());
    }

    public String getUsername(String playerId) {
        return playerUsernames.getOrDefault(playerId, playerId);
    }

    public void loadQuestions(List<QuestionSnapshot> snapshots) {
        this.questions = List.copyOf(snapshots);
    }

    public QuestionSnapshot getCurrentQuestion() {
        return questions.get(currentQuestionIndex);
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public void clearCurrentAnswers() {
        currentAnswers = new ConcurrentHashMap<>();
    }

    public void recordAnswer(String playerId, PlayerAnswer answer) {
        currentAnswers.putIfAbsent(playerId, answer);
    }

    public PlayerAnswer getAnswer(String playerId) {
        return currentAnswers.get(playerId);
    }

    public void addToTotalScore(String playerId, int delta) {
        totalScores.merge(playerId, delta, Integer::sum);
    }

    public Map<String, Integer> getTotalScores() {
        return Collections.unmodifiableMap(totalScores);
    }
}