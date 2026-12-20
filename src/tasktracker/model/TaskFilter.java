package tasktracker.model;

import tasktracker.exception.ValidationException;

import java.util.function.Predicate;

public enum TaskFilter {

    ALL("all", task -> true),

    TODO("todo", task -> task.getStatus() == TaskStatus.TODO),

    IN_PROGRESS("in-progress", task -> task.getStatus() == TaskStatus.IN_PROGRESS),

    DONE("done", task -> task.getStatus() == TaskStatus.DONE),

    NOT_DONE("not-done", task -> task.getStatus() != TaskStatus.DONE);

    private final String value;

    private final Predicate<Task> predicate;

    TaskFilter(String value, Predicate<Task> predicate) {
        this.value = value;
        this.predicate = predicate;
    }

    public String getValue() {
        return value;
    }

    public boolean matches(Task task) {
        return predicate.test(task);
    }

    public static TaskFilter fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Фильтр не должен быть пустым");
        }

        String normalizedValue = value.strip();

        for (TaskFilter filter : values()) {
            if (filter.value.equalsIgnoreCase(normalizedValue)) {
                return filter;
            }
        }

        throw new ValidationException("Неизвестный фильтр: " + value);
    }
}