package com.translator.bot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.logging.Logger;

/**
 * Точка входа в приложение.
 * 
 * Токен и имя бота передаются через переменные окружения:
 *   BOT_TOKEN    — токен от @BotFather
 *   BOT_USERNAME — имя бота без @
 * 
 * Или жёстко задаются в коде для разработки (ТОЛЬКО в учебных целях).
 */
public class Main {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // Получаем токен из переменных окружения или аргументов
        String token = System.getenv("BOT_TOKEN");
        String username = System.getenv("BOT_USERNAME");

        // Если переменные окружения не заданы, проверяем аргументы командной строки
        if (token == null && args.length >= 1) token = args[0];
        if (username == null && args.length >= 2) username = args[1];

        // Если токен не задан — выводим инструкцию
        if (token == null || token.isBlank()) {
            System.out.println("=".repeat(60));
            System.out.println("⚠️  ВНИМАНИЕ: Токен бота не задан!");
            System.out.println("=".repeat(60));
            System.out.println();
            System.out.println("Способ 1 — переменные окружения:");
            System.out.println("  export BOT_TOKEN=ваш_токен_от_BotFather");
            System.out.println("  export BOT_USERNAME=имя_бота_без_собаки");
            System.out.println();
            System.out.println("Способ 2 — аргументы запуска:");
            System.out.println("  java -jar translator-bot.jar ТОКЕН ИМЯ_БОТА");
            System.out.println();
            System.out.println("Для получения токена:");
            System.out.println("  1. Откройте Telegram");
            System.out.println("  2. Найдите @BotFather");
            System.out.println("  3. Введите /newbot и следуйте инструкциям");
            System.out.println();

            // ДЛЯ РАЗРАБОТКИ: можно временно вписать токен здесь
            // token = "1234567890:ВАШТОКЕН";
            // username = "my_translator_bot";

            System.exit(1);
            return;
        }

        if (username == null || username.isBlank()) {
            username = "TranslatorBot";
        }

        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            TranslatorBot bot = new TranslatorBot(token, username);
            botsApi.registerBot(bot);

            logger.info("✅ Бот @" + username + " успешно запущен!");
            System.out.println("✅ Бот @" + username + " запущен и готов к работе!");

        } catch (TelegramApiException e) {
            logger.severe("❌ Ошибка запуска бота: " + e.getMessage());
            System.err.println("❌ Ошибка: " + e.getMessage());
            System.exit(1);
        }
    }
}
