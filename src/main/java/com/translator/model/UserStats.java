package com.translator.model;

/**
 * Статистика пользователя за все сессии.
 */
public class UserStats {

    private final long userId;
    private int totalCorrect;    // всего правильных ответов
    private int totalWrong;      // всего неправильных ответов
    private int totalSessions;   // количество начатых сессий
    private int bestStreak;      // лучшая серия правильных ответов подряд
    private int currentStreak;   // текущая серия

    public UserStats(long userId) {
        this.userId = userId;
        this.totalCorrect = 0;
        this.totalWrong = 0;
        this.totalSessions = 0;
        this.bestStreak = 0;
        this.currentStreak = 0;
    }

    public void recordCorrect() {
        totalCorrect++;
        currentStreak++;
        if (currentStreak > bestStreak) bestStreak = currentStreak;
    }

    public void recordWrong() {
        totalWrong++;
        currentStreak = 0;
    }

    public void startSession() {
        totalSessions++;
    }

    public int getTotalAttempts() {
        return totalCorrect + totalWrong;
    }

    public double getAccuracy() {
        if (getTotalAttempts() == 0) return 0.0;
        return (double) totalCorrect / getTotalAttempts() * 100;
    }

    /**
     * Форматированный вывод статистики.
     */
    public String getFormattedStats(String username) {
        return "📊 <b>Статистика</b> для " + username + "\n\n" +
               "✅ Правильных ответов: " + totalCorrect + "\n" +
               "❌ Неправильных ответов: " + totalWrong + "\n" +
               "📝 Всего попыток: " + getTotalAttempts() + "\n" +
               "🎯 Точность: " + String.format("%.1f%%", getAccuracy()) + "\n" +
               "🔥 Лучшая серия: " + bestStreak + "\n" +
               "▶️ Текущая серия: " + currentStreak + "\n" +
               "🎮 Начато сессий: " + totalSessions;
    }

    public long getUserId() { return userId; }
    public int getTotalCorrect() { return totalCorrect; }
    public int getTotalWrong() { return totalWrong; }
    public int getTotalSessions() { return totalSessions; }
    public int getBestStreak() { return bestStreak; }
    public int getCurrentStreak() { return currentStreak; }
}
