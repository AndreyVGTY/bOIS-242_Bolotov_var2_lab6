package com.translator.session;

import com.translator.game.TranslationGame;
import com.translator.model.UserStats;
import com.translator.model.WordPair;

import java.util.HashMap;

/**
 * Сессия пользователя: связывает пользователя с активной игрой
 * и его персональной статистикой.
 * 
 * Аналог UserSession из задания.
 */
public class UserSession {

    private final long userId;
    private final String username;
    private TranslationGame currentGame;     // текущая игра (может быть null)
    private final UserStats stats;           // общая статистика пользователя
    private boolean waitingForAnswer;        // ожидаем ли ответа прямо сейчас

    public UserSession(long userId, String username) {
        this.userId = userId;
        this.username = username;
        this.stats = new UserStats(userId);
        this.waitingForAnswer = false;
    }

    /**
     * Начинает новую игровую сессию.
     * @param wordMap HashMap всех слов для этой игры
     */
    public void startNewGame(HashMap<String, WordPair> wordMap) {
        this.currentGame = new TranslationGame(wordMap);
        this.waitingForAnswer = false;
        stats.startSession();
    }

    /**
     * Завершает текущую игру.
     */
    public void endGame() {
        this.currentGame = null;
        this.waitingForAnswer = false;
    }

    /**
     * Синхронизирует счёт из игры в общую статистику пользователя.
     * Вызывается после каждого ответа.
     */
    public void syncStats(boolean wasCorrect) {
        if (wasCorrect) {
            stats.recordCorrect();
        } else {
            stats.recordWrong();
        }
    }

    public boolean hasActiveGame() {
        return currentGame != null && currentGame.isActive();
    }

    public long getUserId() { return userId; }
    public String getUsername() { return username; }
    public TranslationGame getCurrentGame() { return currentGame; }
    public UserStats getStats() { return stats; }
    public boolean isWaitingForAnswer() { return waitingForAnswer; }
    public void setWaitingForAnswer(boolean waiting) { this.waitingForAnswer = waiting; }
}
