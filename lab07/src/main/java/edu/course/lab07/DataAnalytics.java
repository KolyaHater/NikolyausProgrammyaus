package edu.course.lab07;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class DataAnalytics {

    public List<Task> filterByStatus(List<Task> tasks, TaskStatus status) {
        if (tasks == null || status == null) {
            return Collections.emptyList();
        }
        return tasks.stream()
                .filter(task -> status == task.getStatus())
                .collect(Collectors.toList());
    }

    public List<String> getSortedNormalizedCategories(List<Task> tasks) {
        if (tasks == null) {
            return Collections.emptyList();
        }
        return tasks.stream()
                .map(Task::getCategory)
                .filter(c -> c != null && !c.trim().isEmpty())
                .map(String::trim)
                .map(String::toLowerCase)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public Map<String, Long> countTasksByCategory(List<Task> tasks) {
        if (tasks == null) {
            return Collections.emptyMap();
        }
        return tasks.stream()
                .collect(Collectors.groupingBy(
                        task -> task.getCategory() != null ? task.getCategory().trim().toLowerCase() : "unknown",
                        Collectors.counting()
                ));
    }

    public Optional<Task> findTaskWithMaxEffort(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return Optional.empty();
        }
        return tasks.stream()
                .max(Comparator.comparingInt(Task::getEstimatedHours));
    }

    public List<Task> sortByStatusAndEffort(List<Task> tasks) {
        if (tasks == null) {
            return Collections.emptyList();
        }
        return tasks.stream()
                .sorted(Comparator.comparing(Task::getStatus)
                        .thenComparing(Comparator.comparingInt(Task::getEstimatedHours).reversed()))
                .collect(Collectors.toList());
    }
}