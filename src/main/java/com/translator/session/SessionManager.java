package com.translator.session;

import com.translator.model.WordPair;

import java.util.Collection;
import java.util.HashMap;
import java.util.logging.Logger;

/**
 * Менеджер сессий всех пользователей.
 * 
 * Использует HashMap<Long, UserSession> для хранения сессий.
 * Ключ: Telegram userId (Long)
 * Значение: UserSession (игра + статистика пользователя)
 * 
 * Аналог SessionManager из задания.
 */
public class SessionManager {

    private static final Logger logger = Logger.getLogger(SessionManager.class.getName());

    // HashMap: userId → UserSession
    // O(1) доступ по ключу; хранит состояние всех активных пользователей
    private final HashMap<Long, UserSession> sessions;

    public SessionManager() {
        this.sessions = new HashMap<>();
    }

    /**
     * Получает или создаёт сессию пользователя.
     * @param userId  Telegram ID пользователя
     * @param username имя пользователя
     * @return UserSession (всегда не null)
     */
    public UserSession getOrCreateSession(long userId, String username) {
        // computeIfAbsent — атомарное создание при отсутствии
        return sessions.computeIfAbsent(userId, id -> {
            logger.info("Создана новая сессия для userId=" + userId + " (" + username + ")");
            return new UserSession(userId, username);
        });
    }

    /**
     * Возвращает сессию или null, если пользователь не зарегистрирован.
     */
    public UserSession getSession(long userId) {
        return sessions.get(userId);
    }

    /**
     * Проверяет, есть ли сессия у пользователя.
     */
    public boolean hasSession(long userId) {
        return sessions.containsKey(userId);
    }

    /**
     * Удаляет сессию пользователя (например при /reset).
     */
    public void removeSession(long userId) {
        sessions.remove(userId);
        logger.info("Сессия удалена для userId=" + userId);
    }

    /**
     * Возвращает количество активных пользователей.
     */
    public int getActiveSessionCount() {
        return sessions.size();
    }

    /**
     * Возвращает все сессии (для администрирования).
     */
    public Collection<UserSession> getAllSessions() {
        return sessions.values();
    }
}
