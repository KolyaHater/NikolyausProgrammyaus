package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskFileLoaderTest {

    private static final String HEADER = "id;title;category;estimatedHours;status";

    @TempDir
    Path tempDir;

    private final TaskFileLoader loader = new TaskFileLoader();

    @Test
    void shouldLoadValidFile() throws IOException {
        Path file = tempDir.resolve("valid.txt");
        Files.write(file, List.of(
                HEADER,
                "T-101;Prepare release;backend;8;READY",
                "T-102;Write docs;docs;3;DONE"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(2, result.getTasks().size());
        assertEquals(new Task("T-101", "Prepare release", "backend", 8, TaskStatus.READY), result.getTasks().get(0));
        assertEquals(new Task("T-102", "Write docs", "docs", 3, TaskStatus.DONE), result.getTasks().get(1));
    }

    @Test
    void shouldSupportCyrillicAndUnicodeText() throws IOException {
        Path file = tempDir.resolve("unicode.txt");
        Files.write(file, List.of(
                HEADER,
                "T-201;Починить авторизацию 🚀;бэкенд;5;IN_PROGRESS"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getErrors().isEmpty());
        assertEquals(1, result.getTasks().size());
        Task task = result.getTasks().get(0);
        assertEquals("Починить авторизацию 🚀", task.getTitle());
        assertEquals("бэкенд", task.getCategory());
    }

    @Test
    void shouldReportErrorOnEmptyField() throws IOException {
        Path file = tempDir.resolve("empty-field.txt");
        Files.write(file, List.of(
                HEADER,
                "T-101;;backend;8;READY",
                "T-102;Fix bug;backend;4;"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("title", result.getErrors().get(0).getField());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
        assertEquals("status", result.getErrors().get(1).getField());
    }

    @Test
    void shouldReportErrorOnInvalidNumberAndNonPositiveHours() throws IOException {
        Path file = tempDir.resolve("bad-number.txt");
        Files.write(file, List.of(
                HEADER,
                "T-101;Prepare release;backend;abc;READY",
                "T-102;Zero hours task;backend;0;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
        assertEquals("estimatedHours", result.getErrors().get(1).getField());
    }

    @Test
    void shouldReportErrorOnUnknownStatus() throws IOException {
        Path file = tempDir.resolve("bad-status.txt");
        Files.write(file, List.of(
                HEADER,
                "T-101;Prepare release;backend;8;ARCHIVED"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void shouldReportErrorOnWrongColumnCount() throws IOException {
        Path file = tempDir.resolve("bad-columns.txt");
        Files.write(file, List.of(
                HEADER,
                "T-101;Prepare release;backend;8",
                "T-102;Prepare release;backend;8;READY;extra"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(2, result.getErrors().size());
        assertEquals(2, result.getErrors().get(0).getLineNumber());
        assertEquals("row", result.getErrors().get(0).getField());
        assertEquals(3, result.getErrors().get(1).getLineNumber());
        assertEquals("row", result.getErrors().get(1).getField());
    }

    @Test
    void shouldKeepValidRowsWhenMixedWithInvalidRows() throws IOException {
        Path file = tempDir.resolve("mixed.txt");
        Files.write(file, List.of(
                HEADER,
                "T-101;First task;backend;4;NEW",
                "T-102;Broken hours;backend;nope;READY",
                "",
                "T-103;Second valid;frontend;6;DONE"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertEquals(2, result.getTasks().size());
        assertEquals("T-101", result.getTasks().get(0).getId());
        assertEquals("T-103", result.getTasks().get(1).getId());

        assertEquals(1, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals("estimatedHours", result.getErrors().get(0).getField());
    }

    @Test
    void shouldThrowDataLoadingExceptionWithCauseWhenFileMissing() {
        Path missingFile = tempDir.resolve("does-not-exist.txt");

        DataLoadingException exception = assertThrows(
                DataLoadingException.class,
                () -> loader.load(missingFile)
        );

        assertInstanceOf(IOException.class, exception.getCause());
    }

    @Test
    void shouldReportHeaderErrorWhenHeaderInvalid() throws IOException {
        Path file = tempDir.resolve("bad-header.txt");
        Files.write(file, List.of(
                "wrong;header",
                "T-101;Prepare release;backend;8;READY"
        ), StandardCharsets.UTF_8);

        LoadResult result = loader.load(file);

        assertTrue(result.getTasks().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals(1, result.getErrors().get(0).getLineNumber());
        assertEquals("header", result.getErrors().get(0).getField());
    }
}