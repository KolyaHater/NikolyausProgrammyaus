package edu.course.lab07;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {

    private DataAnalytics analytics;
    private List<Task> tasks;

    @BeforeEach
    void setUp() {
        analytics = new DataAnalytics();
        tasks = List.of(
                new Task("1", "Task A", "Backend", 5, TaskStatus.NEW),
                new Task("2", "Task B", " frontend ", 3, TaskStatus.DONE),
                new Task("3", "Task C", "Backend", 8, TaskStatus.NEW),
                new Task("4", "Task D", "DevOps", 8, TaskStatus.IN_PROGRESS),
                new Task("5", "Task E", "FRONTEND", 10, TaskStatus.DONE),
                new Task("6", "Task F", null, 2, TaskStatus.NEW)
        );
    }

    @Test
    void testFilterByStatus() {
        List<Task> newTasks = analytics.filterByStatus(tasks, TaskStatus.NEW);
        assertEquals(3, newTasks.size());
        assertTrue(newTasks.stream().allMatch(t -> TaskStatus.NEW == t.getStatus()));
        assertTrue(analytics.filterByStatus(null, TaskStatus.NEW).isEmpty());
        assertTrue(analytics.filterByStatus(tasks, null).isEmpty());
    }

    @Test
    void testGetSortedNormalizedCategories() {
        List<String> categories = analytics.getSortedNormalizedCategories(tasks);
        assertEquals(List.of("backend", "devops", "frontend"), categories);
        assertTrue(analytics.getSortedNormalizedCategories(List.of()).isEmpty());
    }

    @Test
    void testCountTasksByCategory() {
        Map<String, Long> counts = analytics.countTasksByCategory(tasks);
        assertEquals(2L, counts.get("backend"));
        assertEquals(2L, counts.get("frontend"));
        assertEquals(1L, counts.get("devops"));
        assertEquals(1L, counts.get("unknown"));
        assertTrue(analytics.countTasksByCategory(null).isEmpty());
    }

    @Test
    void testFindTaskWithMaxEffort() {
        Optional<Task> maxEffortTask = analytics.findTaskWithMaxEffort(tasks);
        assertTrue(maxEffortTask.isPresent());
        assertEquals("5", maxEffortTask.get().getId());
        assertEquals(10, maxEffortTask.get().getEstimatedHours());
        assertTrue(analytics.findTaskWithMaxEffort(List.of()).isEmpty());
        assertTrue(analytics.findTaskWithMaxEffort(null).isEmpty());
    }

    @Test
    void testSortByStatusAndEffort() {
        List<Task> sorted = analytics.sortByStatusAndEffort(tasks);
        assertEquals(TaskStatus.NEW, sorted.get(0).getStatus());
        assertEquals(8, sorted.get(0).getEstimatedHours());
        assertEquals(TaskStatus.NEW, sorted.get(1).getStatus());
        assertEquals(5, sorted.get(1).getEstimatedHours());
        assertEquals(TaskStatus.NEW, sorted.get(2).getStatus());
        assertEquals(2, sorted.get(2).getEstimatedHours());
        assertEquals(TaskStatus.IN_PROGRESS, sorted.get(3).getStatus());
        assertEquals(8, sorted.get(3).getEstimatedHours());
        assertEquals(TaskStatus.DONE, sorted.get(4).getStatus());
        assertEquals(10, sorted.get(4).getEstimatedHours());
        assertEquals(TaskStatus.DONE, sorted.get(5).getStatus());
        assertEquals(3, sorted.get(5).getEstimatedHours());
        assertTrue(analytics.sortByStatusAndEffort(null).isEmpty());
    }
}