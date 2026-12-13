package edu.course.lab05;

import java.util.ArrayList;
import java.util.List;

/** Разбирает одну физическую строку, сохраняя пустые поля. */
final class SampleRowParser {
    private SampleRowParser() {
    }

    static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean afterQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch != '"') {
                    field.append(ch);
                } else if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Две кавычки внутри поля обозначают одну кавычку в тексте.
                    field.append('"');
                    i++;
                } else {
                    inQuotes = false;
                    afterQuote = true;
                }
            } else if (ch == ';') {
                fields.add(afterQuote ? field.toString() : field.toString().strip());
                field.setLength(0);
                afterQuote = false;
            } else if (afterQuote) {
                if (!Character.isWhitespace(ch)) {
                    throw new IllegalArgumentException("Лишний символ после закрывающей кавычки");
                }
            } else if (ch == '"') {
                if (!field.toString().isBlank()) {
                    throw new IllegalArgumentException("Лишняя кавычка в середине поля");
                }
                field.setLength(0);
                inQuotes = true;
            } else {
                field.append(ch);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Поле в кавычках не закрыто");
        }
        // Включаем последнее поле, даже если строка заканчивается разделителем.
        fields.add(afterQuote ? field.toString() : field.toString().strip());
        return fields;
    }
}
