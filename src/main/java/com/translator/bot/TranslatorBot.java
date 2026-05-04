package com.translator.bot;

import com.translator.game.TranslationGame;
import com.translator.loader.WordLoader;
import com.translator.model.TranslationQuestion;
import com.translator.model.WordPair;
import com.translator.session.SessionManager;
import com.translator.session.UserSession;

import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.HashMap;
import java.util.List;
import java.util.logging.Logger;

/**
 * Главный класс Telegram-бота переводчика-тренажера.
 */
public class TranslatorBot extends TelegramLongPollingBot {

    private static final Logger logger = Logger.getLogger(TranslatorBot.class.getName());

    private final String botToken;
    private final String botUsername;
    private final SessionManager sessionManager;
    private final HashMap<String, WordPair> wordMap;

    public TranslatorBot(String botToken, String botUsername) {
        this.botToken = botToken;
        this.botUsername = botUsername;
        this.sessionManager = new SessionManager();

        List<WordPair> wordList = WordLoader.loadFromResource("/words.txt");
        this.wordMap = WordLoader.buildWordMap(wordList);

        logger.info("Бот запущен. Загружено слов: " + wordMap.size());
    }

    @Override
    public String getBotToken() {
        return botToken;
    }

    @Override
    public String getBotUsername() {
        return botUsername;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        Message message = update.getMessage();
        long chatId = message.getChatId();
        long userId = message.getFrom().getId();
        String text = message.getText().trim();
        String username = message.getFrom().getFirstName();

        UserSession session = sessionManager.getOrCreateSession(userId, username);

        try {
            if (text.startsWith("/")) {
                handleCommand(chatId, text, session);
            } else {
                handleAnswer(chatId, text, session);
            }
        } catch (Exception e) {
            logger.severe("Ошибка обработки сообщения: " + e.getMessage());
            sendMessage(chatId, "Произошла ошибка. Попробуйте еще раз или введите /start.");
        }
    }

    private void handleCommand(long chatId, String command, UserSession session) {
        String cmd = command.split("\\s+")[0].split("@")[0].toLowerCase();

        switch (cmd) {
            case "/start" -> handleStart(chatId, session);
            case "/quiz" -> handleQuiz(chatId, session);
            case "/stop" -> handleStop(chatId, session);
            case "/stats" -> handleStats(chatId, session);
            case "/hint" -> handleHint(chatId, session);
            case "/skip" -> handleSkip(chatId, session);
            case "/reset" -> handleReset(chatId, session);
            case "/help" -> handleHelp(chatId);
            default -> sendMessage(chatId, "Неизвестная команда. Введите /help для списка команд.");
        }
    }

    private void handleStart(long chatId, UserSession session) {
        String text = "Привет, <b>" + html(session.getUsername()) + "</b>!\n\n" +
                "Я бот-переводчик. Буду показывать английские слова, а ты вводи перевод на русском.\n\n" +
                "Доступно слов: <b>" + wordMap.size() + "</b>\n\n" +
                "Введите /quiz, чтобы начать тренировку.\n\n" +
                getCommandList();
        sendMessage(chatId, text);
    }

    private void handleQuiz(long chatId, UserSession session) {
        session.startNewGame(wordMap);

        TranslationGame game = session.getCurrentGame();
        TranslationQuestion question = game.nextQuestion();

        if (question == null) {
            sendMessage(chatId, "Нет доступных слов. Добавьте слова в файл words.txt.");
            return;
        }

        session.setWaitingForAnswer(true);

        String response = "<b>Новая тренировка началась!</b>\n" +
                "Слов в очереди: " + game.getRemainingCount() + "\n\n" +
                question.getQuestion() + "\n\n" +
                "/hint - подсказка, /skip - пропустить, /stop - остановить";
        sendMessage(chatId, response);
    }

    private void handleAnswer(long chatId, String text, UserSession session) {
        if (!session.hasActiveGame() || !session.isWaitingForAnswer()) {
            sendMessage(chatId, "Введите /quiz, чтобы начать тренировку.");
            return;
        }

        TranslationGame game = session.getCurrentGame();
        TranslationGame.AnswerResult result = game.submitAnswer(text);

        if (result.errorMessage != null) {
            sendMessage(chatId, result.errorMessage);
            return;
        }

        session.syncStats(result.correct);

        StringBuilder response = new StringBuilder();

        if (result.correct) {
            response.append("<b>Правильно!</b>\n");
            response.append("Серия: ").append(session.getStats().getCurrentStreak()).append("\n\n");
        } else {
            response.append("<b>Неверно.</b>\n");
            response.append("Правильный ответ: <b>").append(html(result.word.getRussian())).append("</b>\n");
            response.append("Слово повторится позже.\n\n");
        }

        appendNextQuestionOrFinish(response, session, game);
        sendMessage(chatId, response.toString());
    }

    private void handleStats(long chatId, UserSession session) {
        String stats = session.getStats().getFormattedStats(session.getUsername());
        if (session.hasActiveGame()) {
            TranslationGame game = session.getCurrentGame();
            stats += "\n\n<b>Текущая сессия:</b>\n" +
                    "Правильно: " + game.getSessionCorrect() +
                    " | Ошибок: " + game.getSessionWrong() +
                    " | Осталось: " + game.getRemainingCount();
        }
        sendMessage(chatId, stats);
    }

    private void handleStop(long chatId, UserSession session) {
        if (!session.hasActiveGame()) {
            sendMessage(chatId, "Активной тренировки нет. Введите /quiz, чтобы начать.");
            return;
        }

        TranslationGame game = session.getCurrentGame();
        String summary = "<b>Тренировка остановлена.</b>\n\n" +
                "Правильно: " + game.getSessionCorrect() + "\n" +
                "Ошибок: " + game.getSessionWrong() + "\n" +
                "Осталось слов: " + game.getRemainingCount() + "\n\n" +
                "Статистика сохранена. Введите /quiz, чтобы начать новую тренировку.";

        session.endGame();
        sendMessage(chatId, summary);
    }

    private void handleHint(long chatId, UserSession session) {
        if (!session.hasActiveGame() || !session.isWaitingForAnswer()) {
            sendMessage(chatId, "Нет активного вопроса. Введите /quiz, чтобы начать.");
            return;
        }

        TranslationQuestion question = session.getCurrentGame().getCurrentQuestion();
        if (question == null) {
            sendMessage(chatId, "Нет активного вопроса. Введите /quiz, чтобы начать.");
            return;
        }

        String answer = question.getCorrectAnswer();
        String firstVariant = answer.split("/")[0].trim();
        String firstLetter = firstVariant.isEmpty() ? "?" : firstVariant.substring(0, 1);

        sendMessage(chatId, "Подсказка: ответ начинается с <b>" + html(firstLetter) +
                "</b>, длина первого варианта: " + firstVariant.length() + ".");
    }

    private void handleSkip(long chatId, UserSession session) {
        if (!session.hasActiveGame() || !session.isWaitingForAnswer()) {
            sendMessage(chatId, "Нет активного вопроса. Введите /quiz, чтобы начать.");
            return;
        }

        TranslationGame game = session.getCurrentGame();
        TranslationGame.AnswerResult result = game.skipCurrentQuestion();

        if (result.errorMessage != null) {
            sendMessage(chatId, result.errorMessage);
            return;
        }

        session.syncStats(false);

        StringBuilder response = new StringBuilder();
        response.append("<b>Пропущено.</b> Правильный ответ: <b>")
                .append(html(result.word.getRussian()))
                .append("</b>\n");
        response.append("Слово добавлено в очередь повторения.\n\n");

        appendNextQuestionOrFinish(response, session, game);
        sendMessage(chatId, response.toString());
    }

    private void handleReset(long chatId, UserSession session) {
        session.endGame();
        sessionManager.removeSession(session.getUserId());
        sendMessage(chatId, "Прогресс сброшен. Введите /start, чтобы начать заново.");
    }

    private void handleHelp(long chatId) {
        sendMessage(chatId, "<b>Список команд</b>\n\n" + getCommandList() +
                "\n\nПросто вводите перевод слова на русском языке.");
    }

    private void appendNextQuestionOrFinish(StringBuilder response, UserSession session, TranslationGame game) {
        if (game.hasMoreWords()) {
            TranslationQuestion nextQuestion = game.nextQuestion();
            if (nextQuestion != null) {
                response.append(nextQuestion.getQuestion());
                response.append("\n\n/hint - подсказка, /skip - пропустить, /stop - остановить");
                session.setWaitingForAnswer(true);
                return;
            }
        }

        session.setWaitingForAnswer(false);
        response.append(game.getSessionSummary());
        session.endGame();
    }

    private String getCommandList() {
        return "/quiz - начать тренировку\n" +
                "/stop - остановить текущую тренировку\n" +
                "/stats - моя статистика\n" +
                "/hint - подсказка\n" +
                "/skip - пропустить слово\n" +
                "/reset - сбросить прогресс\n" +
                "/help - помощь";
    }

    private String html(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(text);
        message.setParseMode("HTML");
        message.setDisableWebPagePreview(true);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            logger.severe("Ошибка отправки сообщения: " + e.getMessage());
        }
    }
}
