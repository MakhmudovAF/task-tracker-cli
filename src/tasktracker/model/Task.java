package tasktracker.model;

import java.time.Instant;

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

    private static String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание задачи не должно быть пустым");
        }

        return description.strip();
    }

    private static long validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор должен быть строго больше нуля");
        }

        return id;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", status=" + status.getValue() +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}