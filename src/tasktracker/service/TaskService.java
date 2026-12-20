package tasktracker.service;

import tasktracker.model.Task;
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
import java.util.stream.Collectors;

public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = Objects.requireNonNull(repository, "Репозиторий не должен быть null");
    }

    public Task addTask(String description) {
        String validatedDescription = TaskValidator.validateDescription(description);

        long id = repository.nextId();

        Task task = new Task(id, validatedDescription);

        repository.save(task);

        return task;
    }

    public List<Task> listTasks() {
        return listTasks(TaskFilter.ALL);
    }

    public List<Task> listTasks(TaskFilter filter) {
        Objects.requireNonNull(filter, "Фильтр не должен быть null");

        return repository.findAll().stream()
                .filter(filter::matches)
                .sorted(Comparator.comparingLong(Task::getId))
                .toList();
    }

    public List<Task> searchTasks(String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Поисковый запрос не должен быть пустым");
        }

        String normalizedQuery = query.strip().toLowerCase(Locale.ROOT);

        return repository.findAll().stream()
                .filter(task -> task.getDescription()
                        .toLowerCase(Locale.ROOT)
                        .contains(normalizedQuery))
                .sorted(Comparator.comparingLong(Task::getId))
                .toList();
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
}