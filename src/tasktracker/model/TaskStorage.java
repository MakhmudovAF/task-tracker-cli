package tasktracker.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record TaskStorage(long nextId, List<Task> tasks) {

    public TaskStorage {
        if (nextId <= 0) {
            throw new IllegalArgumentException("Следующий идентификатор должен быть больше нуля");
        }

        tasks = List.copyOf(tasks);

        Set<Long> ids = new HashSet<>();

        for (Task task : tasks) {
            long id = task.getId();

            if (!ids.add(id)) {
                throw new IllegalArgumentException("Повторяющийся идентификатор: " + id);
            }

            if (nextId != Long.MAX_VALUE && id >= nextId) {
                throw new IllegalArgumentException("Некорректное значение следующего идентификатора");
            }
        }
    }

    public static TaskStorage empty() {
        return new TaskStorage(1, List.of());
    }
}