package com.translator.loader;

import com.translator.model.WordPair;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Загрузчик данных для викторины из файла.
 * 
 * Формат файла words.txt:
 *   english|russian|category
 *   apple|яблоко|фрукты
 *   cat|кот/кошка|животные
 * 
 * Строки, начинающиеся с # — комментарии.
 * Поддерживается несколько вариантов перевода через "/" в поле russian.
 */
public class WordLoader {

    private static final Logger logger = Logger.getLogger(WordLoader.class.getName());
    private static final String DELIMITER = "\\|";
    private static final String COMMENT_PREFIX = "#";

    /**
     * Загружает слова из файла ресурсов.
     * @param resourcePath путь к файлу в classpath (например, "/words.txt")
     * @return список загруженных WordPair
     */
    public static List<WordPair> loadFromResource(String resourcePath) {
        List<WordPair> words = new ArrayList<>();

        try (InputStream is = WordLoader.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                logger.warning("Файл не найден: " + resourcePath + ". Используются встроенные слова.");
                return getDefaultWords();
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
                String line;
                int lineNum = 0;

                while ((line = reader.readLine()) != null) {
                    lineNum++;
                    line = line.trim();

                    // Пропускаем пустые строки и комментарии
                    if (line.isEmpty() || line.startsWith(COMMENT_PREFIX)) continue;

                    String[] parts = line.split(DELIMITER);
                    if (parts.length < 2) {
                        logger.warning("Неверный формат строки " + lineNum + ": " + line);
                        continue;
                    }

                    String english = parts[0].trim();
                    String russian = parts[1].trim();
                    String category = parts.length >= 3 ? parts[2].trim() : "general";

                    if (!english.isEmpty() && !russian.isEmpty()) {
                        words.add(new WordPair(english, russian, category));
                    }
                }
            }

            logger.info("Загружено слов: " + words.size() + " из " + resourcePath);
        } catch (IOException e) {
            logger.severe("Ошибка чтения файла: " + e.getMessage());
            return getDefaultWords();
        }

        return words.isEmpty() ? getDefaultWords() : words;
    }

    /**
     * Строит HashMap<english, russian> для быстрого поиска.
     * Используется для проверки ответов и хранения данных.
     * @param wordPairs список пар слов
     * @return HashMap с ключом = английское слово
     */
    public static HashMap<String, WordPair> buildWordMap(List<WordPair> wordPairs) {
        HashMap<String, WordPair> map = new HashMap<>();
        for (WordPair pair : wordPairs) {
            map.put(pair.getEnglish().toLowerCase(), pair);
        }
        return map;
    }

    /**
     * Встроенный набор слов по умолчанию.
     * Используется если файл words.txt не найден.
     */
    public static List<WordPair> getDefaultWords() {
        List<WordPair> defaults = new ArrayList<>();

        // Фрукты
        defaults.add(new WordPair("apple", "яблоко", "🍎 Фрукты"));
        defaults.add(new WordPair("banana", "банан", "🍎 Фрукты"));
        defaults.add(new WordPair("orange", "апельсин", "🍎 Фрукты"));
        defaults.add(new WordPair("grape", "виноград", "🍎 Фрукты"));
        defaults.add(new WordPair("strawberry", "клубника", "🍎 Фрукты"));

        // Животные
        defaults.add(new WordPair("cat", "кот/кошка", "🐾 Животные"));
        defaults.add(new WordPair("dog", "собака/пёс", "🐾 Животные"));
        defaults.add(new WordPair("bird", "птица", "🐾 Животные"));
        defaults.add(new WordPair("fish", "рыба", "🐾 Животные"));
        defaults.add(new WordPair("rabbit", "кролик", "🐾 Животные"));

        // Цвета
        defaults.add(new WordPair("red", "красный", "🎨 Цвета"));
        defaults.add(new WordPair("blue", "синий/голубой", "🎨 Цвета"));
        defaults.add(new WordPair("green", "зелёный", "🎨 Цвета"));
        defaults.add(new WordPair("yellow", "жёлтый", "🎨 Цвета"));
        defaults.add(new WordPair("white", "белый", "🎨 Цвета"));
        defaults.add(new WordPair("black", "чёрный", "🎨 Цвета"));

        // Числа
        defaults.add(new WordPair("one", "один", "🔢 Числа"));
        defaults.add(new WordPair("two", "два", "🔢 Числа"));
        defaults.add(new WordPair("three", "три", "🔢 Числа"));
        defaults.add(new WordPair("ten", "десять", "🔢 Числа"));

        // Дни недели
        defaults.add(new WordPair("monday", "понедельник", "📅 Дни недели"));
        defaults.add(new WordPair("tuesday", "вторник", "📅 Дни недели"));
        defaults.add(new WordPair("wednesday", "среда", "📅 Дни недели"));
        defaults.add(new WordPair("thursday", "четверг", "📅 Дни недели"));
        defaults.add(new WordPair("friday", "пятница", "📅 Дни недели"));

        // Общие слова
        defaults.add(new WordPair("house", "дом", "🏠 Быт"));
        defaults.add(new WordPair("book", "книга", "🏠 Быт"));
        defaults.add(new WordPair("table", "стол", "🏠 Быт"));
        defaults.add(new WordPair("chair", "стул", "🏠 Быт"));
        defaults.add(new WordPair("window", "окно", "🏠 Быт"));

        return defaults;
    }
}
