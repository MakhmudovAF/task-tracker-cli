package tasktracker.service;

import tasktracker.model.Task;
import tasktracker.repository.TaskRepository;
import tasktracker.util.TaskValidator;

import java.util.Objects;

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
}