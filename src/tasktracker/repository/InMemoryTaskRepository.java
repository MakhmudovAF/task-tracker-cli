package tasktracker.repository;

import tasktracker.exception.IdExhaustedException;
import tasktracker.model.Task;
import tasktracker.util.TaskValidator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new LinkedHashMap<>();

    private long nextId = 1;

    @Override
    public void save(Task task) {
        Objects.requireNonNull(task, "Задача не должна быть null");

        long id = task.getId();

        tasks.put(id, task);

        if (id == Long.MAX_VALUE) {
            nextId = Long.MAX_VALUE;
        } else {
            nextId = Math.max(nextId, id + 1);
        }
    }

    @Override
    public Optional<Task> findById(long id) {
        TaskValidator.validateId(id);

        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(tasks.values());
    }

    @Override
    public boolean deleteById(long id) {
        TaskValidator.validateId(id);

        return tasks.remove(id) != null;
    }

    @Override
    public boolean existsById(long id) {
        TaskValidator.validateId(id);

        return tasks.containsKey(id);
    }

    @Override
    public long nextId() {
        if (nextId == Long.MAX_VALUE) {
            throw new IdExhaustedException();
        }

        return nextId++;
    }
}