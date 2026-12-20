package tasktracker;

import tasktracker.cli.TaskCli;
import tasktracker.exception.RepositoryException;
import tasktracker.repository.JsonTaskRepository;
import tasktracker.repository.TaskRepository;
import tasktracker.service.TaskService;

import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        int exitCode;

        try {
            TaskRepository repository = new JsonTaskRepository(Path.of("tasks.json"));

            TaskService service = new TaskService(repository);

            TaskCli cli = new TaskCli(service);

            exitCode = cli.run(args);
        } catch (RepositoryException e) {
            System.err.println("Ошибка: " + e.getMessage());

            exitCode = 1;
        }

        System.exit(exitCode);
    }
}