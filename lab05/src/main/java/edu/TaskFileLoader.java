package edu.course.lab05;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class TaskFileLoader {
    private static final String EXPECTED_HEADER = "id;title;category;estimatedHours;status";
    private static final int EXPECTED_COLUMNS = 5;

    public LoadResult load(Path path) {
        if (path == null) {
            throw new IllegalArgumentException("Path must not be null");
        }

        List<Task> tasks = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String headerLine = reader.readLine();
            if (!isValidHeader(headerLine, errors)) {
                return new LoadResult(tasks, errors);
            }

            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) {
                    continue;
                }
                parseRow(line, lineNumber, tasks, errors);
            }
        } catch (IOException cause) {
            throw new DataLoadingException("Cannot read " + path, cause);
        }

        return new LoadResult(tasks, errors);
    }

    private boolean isValidHeader(String headerLine, List<ValidationError> errors) {
        if (headerLine == null) {
            errors.add(new ValidationError(1, "header", "File is empty, expected header: " + EXPECTED_HEADER));
            return false;
        }
        if (!EXPECTED_HEADER.equals(headerLine.trim())) {
            errors.add(new ValidationError(1, "header", "Invalid header, expected: " + EXPECTED_HEADER));
            return false;
        }
        return true;
    }

    private void parseRow(String line, int lineNumber, List<Task> tasks, List<ValidationError> errors) {
        String[] parts = line.split(";", -1);
        if (parts.length != EXPECTED_COLUMNS) {
            errors.add(new ValidationError(
                    lineNumber,
                    "row",
                    "Expected " + EXPECTED_COLUMNS + " columns, got " + parts.length
            ));
            return;
        }

        String id = parts[0].trim();
        String title = parts[1].trim();
        String category = parts[2].trim();
        String hoursRaw = parts[3].trim();
        String statusRaw = parts[4].trim();

        boolean rowValid = true;

        if (id.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "id", "Field must not be empty"));
            rowValid = false;
        }
        if (title.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "title", "Field must not be empty"));
            rowValid = false;
        }
        if (category.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "category", "Field must not be empty"));
            rowValid = false;
        }

        int estimatedHours = 0;
        if (hoursRaw.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "estimatedHours", "Field must not be empty"));
            rowValid = false;
        } else {
            try {
                estimatedHours = Integer.parseInt(hoursRaw);
                if (estimatedHours <= 0) {
                    errors.add(new ValidationError(lineNumber, "estimatedHours", "Must be greater than 0"));
                    rowValid = false;
                }
            } catch (NumberFormatException e) {
                errors.add(new ValidationError(lineNumber, "estimatedHours", "Invalid integer: " + hoursRaw));
                rowValid = false;
            }
        }

        TaskStatus status = null;
        if (statusRaw.isEmpty()) {
            errors.add(new ValidationError(lineNumber, "status", "Field must not be empty"));
            rowValid = false;
        } else {
            try {
                status = TaskStatus.valueOf(statusRaw);
            } catch (IllegalArgumentException e) {
                errors.add(new ValidationError(lineNumber, "status", "Unknown status: " + statusRaw));
                rowValid = false;
            }
        }

        if (rowValid) {
            tasks.add(new Task(id, title, category, estimatedHours, status));
        }
    }
}