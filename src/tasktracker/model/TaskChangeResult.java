package tasktracker.model;

import java.util.Objects;

public record TaskChangeResult(Task task, boolean changed) {

    public TaskChangeResult {
        Objects.requireNonNull(task, "Задача не должна быть null");
    }
}