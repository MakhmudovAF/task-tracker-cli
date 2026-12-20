package tasktracker.cli;

import tasktracker.model.TaskStatus;

public class TaskCli {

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
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
            return 1;
        }

        return 0;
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

        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор должен быть строго больше нуля");
        }

        return id;
    }

    private static String parseDescription(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Описание задачи не должно быть пустым");
        }

        return value.strip();
    }

    private void handleAdd(String[] args) {
        validateArgs(args, 2, "add \"description\"");

        String description = parseDescription(args[1]);

        System.out.println("Добавление задачи: " + description);
    }

    private void handleUpdate(String[] args) {
        validateArgs(args, 3, "update <id> \"description\"");

        long id = parseId(args[1]);
        String description = parseDescription(args[2]);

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

        if ("not-done".equalsIgnoreCase(args[1].strip())) {
            System.out.println("Вывод незавершённых задач");
            return;
        }

        TaskStatus status = TaskStatus.fromValue(args[1]);

        System.out.println("Вывод задач со статусом: " + status.getValue());
    }

    private void handleHelp(String[] args) {
        validateArgs(args, 1, "help");

        printHelp();
    }

    private void printHelp() {
        System.out.println("""
                Task Tracker CLI
                
                Доступные команды:
                
                  add "description"          Добавить задачу
                  update <id> "description"  Обновить задачу
                  delete <id>                Удалить задачу
                  mark-in-progress <id>      Перевести задачу в работу
                  mark-done <id>             Завершить задачу
                  list                       Вывести все задачи
                  list todo                  Вывести новые задачи
                  list in-progress           Вывести задачи в работе
                  list done                  Вывести завершённые задачи
                  list not-done              Вывести незавершённые задачи
                  help                       Показать справку
                """);
    }
}