package tasktracker.cli;

import tasktracker.exception.ValidationException;
import tasktracker.model.Task;
import tasktracker.model.TaskChangeResult;
import tasktracker.model.TaskFilter;
import tasktracker.service.TaskService;
import tasktracker.util.TaskValidator;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class TaskCli {

    private final Supplier<TaskService> serviceSupplier;

    private TaskService service;

    public TaskCli(Supplier<TaskService> serviceSupplier) {
        this.serviceSupplier = Objects.requireNonNull(
                serviceSupplier,
                "Поставщик сервиса не должен быть null"
        );
    }

    public TaskCli(TaskService service) {
        Objects.requireNonNull(service, "Сервис не должен быть null");

        this.serviceSupplier = () -> service;
        this.service = service;
    }

    public ExitCode run(String[] args) {
        if (args.length == 0) {
            printHelp();

            return ExitCode.SUCCESS;
        }

        Command command = Command.fromValue(args[0]);

        switch (command) {
            case ADD -> handleAdd(args);
            case UPDATE -> handleUpdate(args);
            case DELETE -> handleDelete(args);
            case MARK_TODO -> handleMarkTodo(args);
            case MARK_IN_PROGRESS -> handleMarkInProgress(args);
            case MARK_DONE -> handleMarkDone(args);
            case LIST -> handleList(args);
            case HELP -> handleHelp(args);
        }

        return ExitCode.SUCCESS;
    }

    private TaskService getService() {
        if (service == null) {
            service = Objects.requireNonNull(
                    serviceSupplier.get(),
                    "Поставщик вернул null вместо сервиса"
            );
        }

        return service;
    }

    private void handleAdd(String[] args) {
        validateArgs(args, 2, "add \"description\"");

        String description = TaskValidator.validateDescription(args[1]);

        Task task = getService().addTask(description);

        System.out.println("Задача успешно добавлена (ID: " + task.getId() + ")");
    }

    private void handleUpdate(String[] args) {
        validateArgs(args, 3, "update <id> \"description\"");

        long id = parseId(args[1]);

        String description = TaskValidator.validateDescription(args[2]);

        TaskChangeResult result = getService().updateTask(id, description);

        if (result.changed()) {
            System.out.println("Задача успешно обновлена (ID: " + id + ")");
        } else {
            System.out.println("Описание задачи не изменилось (ID: " + id + ")");
        }
    }

    private void handleDelete(String[] args) {
        validateArgs(args, 2, "delete <id>");

        long id = parseId(args[1]);

        getService().deleteTask(id);

        System.out.println("Задача успешно удалена (ID: " + id + ")");
    }

    private void handleMarkTodo(String[] args) {
        validateArgs(args, 2, "mark-todo <id>");

        long id = parseId(args[1]);

        printStatusChangeResult(getService().markTodo(id));
    }

    private void handleMarkInProgress(String[] args) {
        validateArgs(args, 2, "mark-in-progress <id>");

        long id = parseId(args[1]);

        printStatusChangeResult(getService().markInProgress(id));
    }

    private void handleMarkDone(String[] args) {
        validateArgs(args, 2, "mark-done <id>");

        long id = parseId(args[1]);

        printStatusChangeResult(getService().markDone(id));
    }

    private void handleList(String[] args) {
        TaskFilter filter = TaskFilter.ALL;

        if (args.length != 1) {
            validateArgs(args, 2, "list [all|todo|in-progress|done|not-done]");

            filter = TaskFilter.fromValue(args[1]);
        }

        List<Task> tasks = getService().listTasks(filter);

        System.out.println(TaskTableFormatter.format(tasks));
    }

    private void handleHelp(String[] args) {
        validateArgs(args, 1, "help");

        printHelp();
    }

    private static void printStatusChangeResult(TaskChangeResult result) {
        long id = result.task().getId();

        if (result.changed()) {
            System.out.println("Статус задачи успешно изменён (ID: " + id + ")");
        } else {
            System.out.println("Задача уже имеет указанный статус (ID: " + id + ")");
        }
    }

    private static void validateArgs(String[] args, int expectedCount, String usage) {
        if (args.length != expectedCount) {
            throw new ValidationException("Использование: " + usage);
        }
    }

    private static long parseId(String value) {
        long id;

        try {
            id = Long.parseLong(value);
        } catch (NumberFormatException e) {
            throw new ValidationException(
                    "Некорректный идентификатор: " + value,
                    e
            );
        }

        return TaskValidator.validateId(id);
    }

    private void printHelp() {
        System.out.println("""
                Task Tracker CLI

                Использование:
                  task-cli [--debug] <command> [arguments]

                Глобальные параметры:
                  --debug                  Вывод подробной информации об ошибках

                Доступные команды:
                  add "description"
                  update <id> "description"
                  delete <id>
                  mark-todo <id>
                  mark-in-progress <id>
                  mark-done <id>
                  list
                  list all
                  list todo
                  list in-progress
                  list done
                  list not-done
                  help
                """);
    }
}