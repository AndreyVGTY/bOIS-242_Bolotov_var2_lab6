package com.translator.model;

/**
 * Вопрос викторины переводчика.
 * Аналог класса QuizQuestion из задания.
 * 
 * Показывает английское слово, ожидает ввод русского перевода.
 */
public class TranslationQuestion {

    private final WordPair wordPair;  // правильная пара слов
    private boolean answeredCorrectly; // был ли дан правильный ответ

    public TranslationQuestion(WordPair wordPair) {
        this.wordPair = wordPair;
        this.answeredCorrectly = false;
    }

    /**
     * Проверяет ответ пользователя (без учёта регистра и лишних пробелов).
     * @param userAnswer введённый пользователем текст
     * @return true если ответ правильный
     */
    public boolean isCorrect(String userAnswer) {
        if (userAnswer == null || userAnswer.isBlank()) return false;
        String normalized = userAnswer.trim().toLowerCase();
        String correct = wordPair.getRussian().toLowerCase();
        // Поддержка нескольких правильных ответов через "/"
        String[] variants = correct.split("/");
        for (String variant : variants) {
            if (normalized.equals(variant.trim())) {
                answeredCorrectly = true;
                return true;
            }
        }
        return false;
    }

    /**
     * Возвращает текст вопроса, который показывается пользователю.
     */
    public String getQuestion() {
        return "🔤 Переведите слово на русский:\n\n" +
               "  <b>" + wordPair.getEnglish() + "</b>" +
               "\n\n📂 Категория: " + wordPair.getCategory();
    }

    /**
     * Возвращает подсказку с правильным ответом.
     */
    public String getCorrectAnswer() {
        return wordPair.getRussian();
    }

    public WordPair getWordPair() {
        return wordPair;
    }

    public boolean wasAnsweredCorrectly() {
        return answeredCorrectly;
    }
}
