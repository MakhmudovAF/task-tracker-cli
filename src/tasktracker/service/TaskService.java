package tasktracker.service;

import tasktracker.exception.TaskNotFoundException;
import tasktracker.exception.ValidationException;
import tasktracker.model.Task;
import tasktracker.model.TaskChangeResult;
import tasktracker.model.TaskFilter;
import tasktracker.model.TaskStatistics;
import tasktracker.model.TaskStatus;
import tasktracker.repository.TaskRepository;
import tasktracker.util.TaskValidator;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = Objects.requireNonNull(
                repository,
                "Репозиторий не должен быть null"
        );
    }

    public Task addTask(String description) {
        String validatedDescription = TaskValidator.validateDescription(description);

        long id = repository.nextId();

        Task task = new Task(id, validatedDescription);

        repository.save(task);

        return task;
    }

    public Task getTaskById(long id) {
        TaskValidator.validateId(id);

        return findTaskOrThrow(id);
    }

    public TaskChangeResult updateTask(long id, String description) {
        TaskValidator.validateId(id);

        String validatedDescription = TaskValidator.validateDescription(description);

        return modifyTask(id, task -> task.updateDescription(validatedDescription));
    }

    public void deleteTask(long id) {
        TaskValidator.validateId(id);

        if (!repository.deleteById(id)) {
            throw new TaskNotFoundException(id);
        }
    }

    public TaskChangeResult markTodo(long id) {
        return modifyTask(id, Task::markTodo);
    }

    public TaskChangeResult markInProgress(long id) {
        return modifyTask(id, Task::markInProgress);
    }

    public TaskChangeResult markDone(long id) {
        return modifyTask(id, Task::markDone);
    }

    public List<Task> listTasks() {
        return listTasks(TaskFilter.ALL);
    }

    public List<Task> listTasks(TaskFilter filter) {
        Objects.requireNonNull(filter, "Фильтр не должен быть null");

        return listTasks(filter::matches);
    }

    public List<Task> listTasks(Predicate<Task> predicate) {
        Objects.requireNonNull(predicate, "Предикат не должен быть null");

        return repository.findAll().stream()
                .filter(predicate)
                .sorted(Comparator.comparingLong(Task::getId))
                .toList();
    }

    public List<Task> searchTasks(String query) {
        if (query == null || query.isBlank()) {
            throw new ValidationException(
                    "Поисковый запрос не должен быть пустым"
            );
        }

        String normalizedQuery = query.strip().toLowerCase(Locale.ROOT);

        return listTasks(task -> task.getDescription()
                .toLowerCase(Locale.ROOT)
                .contains(normalizedQuery));
    }

    public TaskStatistics getStatistics() {
        List<Task> tasks = repository.findAll();

        Map<TaskStatus, Long> counts = tasks.stream()
                .collect(Collectors.groupingBy(
                        Task::getStatus,
                        Collectors.counting()
                ));

        return new TaskStatistics(
                tasks.size(),
                counts.getOrDefault(TaskStatus.TODO, 0L),
                counts.getOrDefault(TaskStatus.IN_PROGRESS, 0L),
                counts.getOrDefault(TaskStatus.DONE, 0L)
        );
    }

    private TaskChangeResult modifyTask(long id, Predicate<Task> operation) {
        TaskValidator.validateId(id);

        Objects.requireNonNull(operation, "Операция не должна быть null");

        Task task = findTaskOrThrow(id);

        boolean changed = operation.test(task);

        if (changed) {
            repository.save(task);
        }

        return new TaskChangeResult(task, changed);
    }

    private Task findTaskOrThrow(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}