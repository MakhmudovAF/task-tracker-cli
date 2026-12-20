package tasktracker.model;

import tasktracker.util.TaskValidator;

import java.time.Instant;
import java.util.Objects;

public class Task {

    private final long id;

    private String description;

    private TaskStatus status;

    private final Instant createdAt;

    private Instant updatedAt;

    public Task(long id, String description) {
        this.id = TaskValidator.validateId(id);
        this.description = TaskValidator.validateDescription(description);
        this.status = TaskStatus.TODO;
        this.createdAt = Instant.now();
        this.updatedAt = createdAt;
    }

    private Task(
            long id,
            String description,
            TaskStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
        this.id = TaskValidator.validateId(id);
        this.description = TaskValidator.validateDescription(description);
        this.status = Objects.requireNonNull(status, "Статус не должен быть null");
        this.createdAt = Objects.requireNonNull(createdAt, "Дата создания не должна быть null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Дата изменения не должна быть null");

        if (updatedAt.isBefore(createdAt)) {
            throw new IllegalArgumentException("Дата изменения не может быть раньше даты создания");
        }
    }

    public static Task restore(
            long id,
            String description,
            TaskStatus status,
            Instant createdAt,
            Instant updatedAt
    ) {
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

    public boolean updateDescription(String description) {
        String validatedDescription = TaskValidator.validateDescription(description);

        if (this.description.equals(validatedDescription)) {
            return false;
        }

        this.description = validatedDescription;
        this.updatedAt = Instant.now();

        return true;
    }

    public boolean markTodo() {
        return updateStatus(TaskStatus.TODO);
    }

    public boolean markInProgress() {
        return updateStatus(TaskStatus.IN_PROGRESS);
    }

    public boolean markDone() {
        return updateStatus(TaskStatus.DONE);
    }

    private boolean updateStatus(TaskStatus status) {
        Objects.requireNonNull(status, "Статус не должен быть null");

        if (this.status == status) {
            return false;
        }

        this.status = status;
        this.updatedAt = Instant.now();

        return true;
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