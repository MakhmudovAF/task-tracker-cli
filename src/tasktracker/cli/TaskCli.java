package tasktracker.cli;

import tasktracker.exception.RepositoryException;
import tasktracker.model.Task;
import tasktracker.model.TaskStatus;
import tasktracker.service.TaskService;
import tasktracker.util.TaskValidator;

import java.util.Objects;

public class TaskCli {

    private final TaskService service;

    public TaskCli(TaskService service) {
        this.service = Objects.requireNonNull(service, "Сервис не должен быть null");
    }

    public int run(String[] args) {
        if (args.length == 0) {
            printHelp();
            return 0;
        }

        try {
            Command command = Command.fromValue(args[0]);

            switch (command) {
                case ADD -> handleAdd(args);
                case UPDATE -> handleUpdate(args);
                case DELETE -> handleDelete(args);
                case MARK_IN_PROGRESS -> handleMarkInProgress(args);
                case MARK_DONE -> handleMarkDone(args);
                case LIST -> handleList(args);
                case HELP -> handleHelp(args);
            }

            return 0;
        } catch (IllegalArgumentException | IllegalStateException | RepositoryException e) {
            System.err.println("Ошибка: " + e.getMessage());

            return 1;
        }
    }

    private void handleAdd(String[] args) {
        validateArgs(args, 2, "add \"description\"");

        Task task = service.addTask(args[1]);

        System.out.println("Задача успешно добавлена (ID: " + task.getId() + ")");
    }

    private void handleUpdate(String[] args) {
        validateArgs(args, 3, "update <id> \"description\"");

        long id = parseId(args[1]);
        String description = TaskValidator.validateDescription(args[2]);

        System.out.println("Обновление задачи " + id + ": " + description);
    }

    private void handleDelete(String[] args) {
        validateArgs(args, 2, "delete <id>");

        long id = parseId(args[1]);

        System.out.println("Удаление задачи: " + id);
    }

    private void handleMarkInProgress(String[] args) {
        validateArgs(args, 2, "mark-in-progress <id>");

        long id = parseId(args[1]);

        System.out.println("Перевод задачи " + id + " в работу");
    }

    private void handleMarkDone(String[] args) {
        validateArgs(args, 2, "mark-done <id>");

        long id = parseId(args[1]);

        System.out.println("Завершение задачи: " + id);
    }

    private void handleList(String[] args) {
        if (args.length == 1) {
            System.out.println("Вывод всех задач");
            return;
        }

        validateArgs(args, 2, "list [todo|in-progress|done|not-done]");

        String filter = args[1].strip();

        if ("not-done".equalsIgnoreCase(filter)) {
            System.out.println("Вывод незавершённых задач");
            return;
        }

        TaskStatus status = TaskStatus.fromValue(filter);

        System.out.println("Вывод задач со статусом: " + status.getValue());
    }

    private void handleHelp(String[] args) {
        validateArgs(args, 1, "help");

        printHelp();
    }

    private static void validateArgs(String[] args, int expectedCount, String usage) {
        if (args.length != expectedCount) {
            throw new IllegalArgumentException("Использование: " + usage);
        }
    }

    private static long parseId(String value) {
        long id;

        try {
            id = Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректный идентификатор: " + value, e);
        }

        return TaskValidator.validateId(id);
    }

    private void printHelp() {
        System.out.println("""
                Task Tracker CLI

                Доступные команды:
                  add "description"
                  update <id> "description"
                  delete <id>
                  mark-in-progress <id>
                  mark-done <id>
                  list
                  list todo
                  list in-progress
                  list done
                  list not-done
                  help
                """);
    }
}