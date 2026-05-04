# 🤖 Translator Bot — Бот-переводчик тренажёр

Telegram-бот для изучения английских слов. Показывает слово на английском,
пользователь вводит перевод на русском. Слова повторяются при ошибке.

## 📦 Структура проекта

```
translator-bot/
├── pom.xml
└── src/main/
    ├── java/com/translator/
    │   ├── model/
    │   │   ├── WordPair.java            # Пара слов (eng → rus)
    │   │   ├── TranslationQuestion.java # Вопрос викторины
    │   │   └── UserStats.java          # Статистика пользователя
    │   ├── loader/
    │   │   └── WordLoader.java         # Загрузка слов из файла
    │   ├── game/
    │   │   └── TranslationGame.java    # Логика одной игровой сессии
    │   ├── session/
    │   │   ├── UserSession.java        # Сессия одного пользователя
    │   │   └── SessionManager.java     # Менеджер всех сессий (HashMap)
    │   └── bot/
    │       ├── TranslatorBot.java      # Главный класс бота
    │       └── Main.java              # Точка входа
    └── resources/
        └── words.txt                   # Словарь (можно расширять)
```

## 🗂️ Коллекции и их назначение

| Коллекция | Где используется | Для чего |
|-----------|-----------------|----------|
| `HashMap<Long, UserSession>` | `SessionManager` | Хранение сессий: userId → сессия |
| `HashMap<String, WordPair>` | `WordLoader`, `TranslationGame` | Словарь: english → WordPair |
| `LinkedList<WordPair>` | `TranslationGame.wordQueue` | Очередь новых слов |
| `LinkedList<WordPair>` | `TranslationGame.repeatQueue` | Очередь слов для повторения |
| `HashSet<String>` | `TranslationGame.learnedWords` | Выученные слова (уникальность) |

## 🏗️ Архитектура

```
Пользователь → TelegramBot → SessionManager (HashMap) → UserSession → TranslationGame
                                                              ↑
                                                    UserStats (статистика)
```

## ⚙️ Сборка и запуск

### 1. Требования
- Java 17+
- Maven 3.8+
- Telegram Bot Token (получить у @BotFather)

### 2. Сборка
```bash
cd translator-bot
mvn clean package -q
```

### 3. Запуск
```bash
# Способ 1: переменные окружения
export BOT_TOKEN="ваш_токен"
export BOT_USERNAME="имя_бота"
java -jar target/translator-bot-1.0-SNAPSHOT-jar-with-dependencies.jar

# Способ 2: аргументы
java -jar target/translator-bot-1.0-SNAPSHOT-jar-with-dependencies.jar ТОКЕН ИМЯ_БОТА
```

### 4. В GigaIDE
1. Откройте проект
2. Укажите токен в переменных среды (Run → Edit Configurations → Environment Variables)
3. Запустите `Main.java`

## 📝 Добавление новых слов

Отредактируйте `src/main/resources/words.txt`:
```
# Формат: english|russian|category
apple|яблоко|🍎 Фрукты
cat|кот/кошка|🐾 Животные   # несколько вариантов через /
```

## 🎮 Команды бота

| Команда | Описание |
|---------|----------|
| `/start` | Приветствие и инструкция |
| `/quiz` | Начать тренировку |
| `/stats` | Посмотреть статистику |
| `/hint` | Подсказка к текущему слову |
| `/skip` | Пропустить слово |
| `/reset` | Сбросить прогресс |
| `/help` | Список команд |

## 💬 Пример диалога

```
Бот: apple
Польз.: яблоко
Бот: ✅ Правильно! 🔥 Серия: 3

Бот: banana
Польз.: персик
Бот: ❌ Неверно. Правильный ответ: банан. Слово повторится позже.

Бот: /stats
Бот: 📊 Статистика для Иван
      ✅ Правильных ответов: 5
      ❌ Неправильных ответов: 2
      🎯 Точность: 71.4%
      🔥 Лучшая серия: 3
```
