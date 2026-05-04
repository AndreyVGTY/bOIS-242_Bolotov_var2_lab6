package com.translator.game;

import com.translator.model.TranslationQuestion;
import com.translator.model.WordPair;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;

/**
 * Логика одной игровой сессии викторины-переводчика.
 */
public class TranslationGame {

    private final HashMap<String, WordPair> wordMap;
    private final LinkedList<WordPair> wordQueue;
    private final LinkedList<WordPair> repeatQueue;
    private final HashSet<String> learnedWords;

    private TranslationQuestion currentQuestion;
    private int sessionCorrect;
    private int sessionWrong;
    private boolean active;

    public TranslationGame(HashMap<String, WordPair> allWords) {
        this.wordMap = new HashMap<>(allWords);
        this.wordQueue = new LinkedList<>(allWords.values());
        this.repeatQueue = new LinkedList<>();
        this.learnedWords = new HashSet<>();
        this.sessionCorrect = 0;
        this.sessionWrong = 0;
        this.active = true;

        Collections.shuffle(wordQueue);
    }

    public TranslationQuestion nextQuestion() {
        WordPair wordPair;

        if (!repeatQueue.isEmpty()) {
            wordPair = repeatQueue.poll();
        } else if (!wordQueue.isEmpty()) {
            wordPair = wordQueue.poll();
        } else {
            active = false;
            return null;
        }

        currentQuestion = new TranslationQuestion(wordPair);
        return currentQuestion;
    }

    public AnswerResult submitAnswer(String userAnswer) {
        if (currentQuestion == null) {
            return new AnswerResult(false, null, "Нет активного вопроса. Введите /quiz для начала.");
        }

        boolean correct = currentQuestion.isCorrect(userAnswer);
        WordPair word = currentQuestion.getWordPair();

        if (correct) {
            sessionCorrect++;
            learnedWords.add(word.getEnglish().toLowerCase());
        } else {
            sessionWrong++;
            repeatQueue.add(word);
        }

        currentQuestion = null;
        return new AnswerResult(correct, word, null);
    }

    public AnswerResult skipCurrentQuestion() {
        if (currentQuestion == null) {
            return new AnswerResult(false, null, "Нет активного вопроса. Введите /quiz для начала.");
        }

        WordPair word = currentQuestion.getWordPair();
        sessionWrong++;
        repeatQueue.add(word);
        currentQuestion = null;

        return new AnswerResult(false, word, null);
    }

    public boolean hasMoreWords() {
        return !wordQueue.isEmpty() || !repeatQueue.isEmpty();
    }

    public String getSessionSummary() {
        int total = sessionCorrect + sessionWrong;
        double accuracy = total > 0 ? (double) sessionCorrect / total * 100 : 0;

        StringBuilder sb = new StringBuilder();
        sb.append("<b>Сессия завершена!</b>\n\n");
        sb.append("Правильно: ").append(sessionCorrect).append("\n");
        sb.append("Ошибок: ").append(sessionWrong).append("\n");
        sb.append("Всего ответов: ").append(total).append("\n");
        sb.append("Точность: ").append(String.format("%.1f%%", accuracy)).append("\n");
        sb.append("Слов выучено: ").append(learnedWords.size()).append("\n\n");
        sb.append("Введите /quiz, чтобы начать новую сессию.");
        return sb.toString();
    }

    public boolean isActive() { return active; }
    public int getSessionCorrect() { return sessionCorrect; }
    public int getSessionWrong() { return sessionWrong; }
    public TranslationQuestion getCurrentQuestion() { return currentQuestion; }
    public HashSet<String> getLearnedWords() { return learnedWords; }
    public int getRemainingCount() { return wordQueue.size() + repeatQueue.size(); }

    public static class AnswerResult {
        public final boolean correct;
        public final WordPair word;
        public final String errorMessage;

        public AnswerResult(boolean correct, WordPair word, String errorMessage) {
            this.correct = correct;
            this.word = word;
            this.errorMessage = errorMessage;
        }
    }
}
