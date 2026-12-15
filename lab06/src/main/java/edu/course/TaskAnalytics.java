package edu.course.lab06;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TaskAnalytics {

    public Map<TaskStatus, Integer> countByStatus(List<Task> tasks) {
        validateTasksList(tasks);

        Map<TaskStatus, Integer> counts = new EnumMap<>(TaskStatus.class);
        for (Task task : tasks) {
            if (task == null) {
                throw new IllegalArgumentException("Task must not be null");
            }
            TaskStatus status = task.getStatus();
            counts.put(status, counts.getOrDefault(status, 0) + 1);
        }
        return Collections.unmodifiableMap(counts);
    }

    public Set<String> findUniqueCategories(List<Task> tasks) {
        validateTasksList(tasks);

        Set<String> categories = new LinkedHashSet<>();
        for (Task task : tasks) {
            if (task == null) {
                throw new IllegalArgumentException("Task must not be null");
            }
            categories.add(task.getCategory());
        }
        return Collections.unmodifiableSet(categories);
    }

    public List<Task> sortByHoursAndId(List<Task> tasks) {
        validateTasksList(tasks);

        List<Task> sorted = new ArrayList<>(tasks);
        for (Task task : sorted) {
            if (task == null) {
                throw new IllegalArgumentException("Task must not be null");
            }
        }

        Comparator<Task> byHoursThenId = Comparator
                .comparingInt(Task::getEstimatedHours)
                .thenComparing(Task::getId);

        sorted.sort(byHoursThenId);
        return List.copyOf(sorted);
    }

    private void validateTasksList(List<Task> tasks) {
        if (tasks == null) {
            throw new IllegalArgumentException("Tasks list must not be null");
        }
    }
}