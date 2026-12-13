package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SampleFileLoader {
    private static final String HEADER = "id;label;source;featureCount;status";
    private static final List<String> FIELDS =
            List.of("id", "label", "source", "featureCount", "status");

    public LoadResult load(Path path) {
        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header != null && header.startsWith("\uFEFF")) {
                header = header.substring(1);
            }
            if (!HEADER.equals(header)) {
                errors.add(new ValidationError(1, "header", "Ожидается заголовок " + HEADER));
                return new LoadResult(samples, errors);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (!line.isBlank()) {
                    readSample(line, lineNumber, samples, errors);
                }
            }
        } catch (IOException cause) {
            throw new DataLoadingException("Не удалось прочитать файл " + path, cause);
        }

        return new LoadResult(samples, errors);
    }

    private void readSample(String line, int lineNumber,
                            List<DataSample> samples, List<ValidationError> errors) {
        List<String> fields;
        try {
            fields = SampleRowParser.split(line);
        } catch (IllegalArgumentException error) {
            errors.add(new ValidationError(lineNumber, "row", error.getMessage()));
            return;
        }

        if (fields.size() != FIELDS.size()) {
            errors.add(new ValidationError(lineNumber, "row",
                    "Ожидалось 5 столбцов, получено " + fields.size()));
            return;
        }

        // Для строки с корректной структурой собираем все ошибки её полей.
        int before = errors.size();
        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).isBlank()) {
                errors.add(new ValidationError(lineNumber, FIELDS.get(i), "Пустое поле"));
            }
        }

        int count = 0;
        String countText = fields.get(3);
        if (!countText.isBlank()) {
            try {
                count = Integer.parseInt(countText);
                if (count <= 0) {
                    errors.add(new ValidationError(lineNumber, "featureCount",
                            "Количество признаков должно быть больше нуля"));
                }
            } catch (NumberFormatException error) {
                errors.add(new ValidationError(lineNumber, "featureCount",
                        "Ожидается целое число в диапазоне int"));
            }
        }

        SampleStatus status = null;
        String statusText = fields.get(4);
        if (!statusText.isBlank()) {
            try {
                status = SampleStatus.valueOf(statusText);
            } catch (IllegalArgumentException error) {
                errors.add(new ValidationError(lineNumber, "status",
                        "Неизвестный статус «" + statusText + "»"));
            }
        }

        if (errors.size() == before) {
            samples.add(new DataSample(fields.get(0), fields.get(1), fields.get(2), count, status));
        }
    }
}
