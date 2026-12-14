package edu.course.lab08;

import java.util.Objects;

public final class Task {
    private final String id;
    private final String title;
    private final String category;
    private final int estimatedHours;
    private final TaskStatus status;

    public Task(String id, String title, String category, int estimatedHours, TaskStatus status) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.estimatedHours = estimatedHours;
        this.status = status;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public int getEstimatedHours() { return estimatedHours; }
    public TaskStatus getStatus() { return status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return estimatedHours == task.estimatedHours &&
               Objects.equals(id, task.id) &&
               Objects.equals(title, task.title) &&
               Objects.equals(category, task.category) &&
               status == task.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, category, estimatedHours, status);
    }
}