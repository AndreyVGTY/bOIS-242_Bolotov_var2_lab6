package com.translator.model;

/**
 * Модель пары слов: английское слово и его перевод на русский.
 * Аналог класса Country из задания.
 */
public class WordPair {

    private final String english;   // слово на английском
    private final String russian;   // перевод на русский
    private final String category;  // категория слова (опционально)

    public WordPair(String english, String russian, String category) {
        this.english = english.trim();
        this.russian = russian.trim();
        this.category = category != null ? category.trim() : "general";
    }

    public WordPair(String english, String russian) {
        this(english, russian, "general");
    }

    public String getEnglish() {
        return english;
    }

    public String getRussian() {
        return russian;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public String toString() {
        return "WordPair{" + english + " → " + russian + " [" + category + "]}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WordPair)) return false;
        WordPair that = (WordPair) o;
        return english.equalsIgnoreCase(that.english);
    }

    @Override
    public int hashCode() {
        return english.toLowerCase().hashCode();
    }
}
