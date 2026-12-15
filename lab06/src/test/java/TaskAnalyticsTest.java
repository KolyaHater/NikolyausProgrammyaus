package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskAnalyticsTest {

    private final TaskAnalytics analytics = new TaskAnalytics();

    private List<Task> sampleTasks() {
        return List.of(
                new Task("T-103", "Write tests", "qa", 8, TaskStatus.READY),
                new Task("T-101", "Setup DB", "backend", 4, TaskStatus.DONE),
                new Task("T-102", "Build UI", "frontend", 8, TaskStatus.READY),
                new Task("T-104", "Fix auth", "backend", 2, TaskStatus.IN_PROGRESS)
        );
    }

    @Test
    void shouldCountTasksByStatus() {
        Map<TaskStatus, Integer> counts = analytics.countByStatus(sampleTasks());

        assertEquals(3, counts.size());
        assertEquals(2, counts.get(TaskStatus.READY));
        assertEquals(1, counts.get(TaskStatus.IN_PROGRESS));
        assertEquals(1, counts.get(TaskStatus.DONE));
    }

    @Test
    void shouldFindUniqueCategoriesInAppearanceOrder() {
        Set<String> categories = analytics.findUniqueCategories(sampleTasks());

        assertEquals(Set.of("qa", "backend", "frontend"), categories);
        assertEquals(List.of("qa", "backend", "frontend"), new ArrayList<>(categories));
    }

    @Test
    void shouldSortByEstimatedHoursAndThenIdWithoutModifyingOriginalList() {
        List<Task> original = new ArrayList<>(sampleTasks());
        List<Task> snapshot = List.copyOf(original);

        List<Task> sorted = analytics.sortByHoursAndId(original);

        assertEquals(snapshot, original);

        assertEquals("T-104", sorted.get(0).getId());
        assertEquals("T-101", sorted.get(1).getId());
        assertEquals("T-102", sorted.get(2).getId());
        assertEquals("T-103", sorted.get(3).getId());
    }

    @Test
    void shouldHandleEmptyList() {
        List<Task> empty = List.of();

        assertTrue(analytics.countByStatus(empty).isEmpty());
        assertTrue(analytics.findUniqueCategories(empty).isEmpty());
        assertTrue(analytics.sortByHoursAndId(empty).isEmpty());
    }
}