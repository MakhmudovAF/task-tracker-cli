package tasktracker.model;

import java.time.Instant;
import java.util.Objects;

public class Task {

    private final long id;
    private String description;
    private TaskStatus status;
    private final Instant createdAt;
    private Instant updatedAt;

    public Task(long id, String description) {
        this.id = validateId(id);
        this.description = validateDescription(description);
        this.status = TaskStatus.TODO;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
    }

    private Task(long id, String description, TaskStatus status, Instant createdAt, Instant updatedAt) {
        this.id = validateId(id);
        this.description = validateDescription(description);
        this.status = Objects.requireNonNull(status, "Статус не должен быть null");
        this.createdAt = Objects.requireNonNull(createdAt, "Дата создания не должна быть null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Дата изменения не должна быть null");

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Дата изменения не может быть раньше даты создания");
        }
    }

    public static Task restore(long id, String description, TaskStatus status,
                               Instant createdAt, Instant updatedAt) {
        return new Task(id, description, status, createdAt, updatedAt);
    }

    public long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void updateDescription(String description) {
        this.description = validateDescription(description);
        this.updatedAt = Instant.now();
    }

    public void markInProgress() {
        updateStatus(TaskStatus.IN_PROGRESS);
    }

    public void markDone() {
        updateStatus(TaskStatus.DONE);
    }

    private void updateStatus(TaskStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    private static long validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор должен быть строго больше нуля");
        }

        return id;
    }

    private static String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание задачи не должно быть пустым");
        }

        return description.strip();
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}