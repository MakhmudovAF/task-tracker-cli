package tasktracker.cli;

import tasktracker.exception.ValidationException;

public enum Command {

    ADD("add"),
    UPDATE("update"),
    DELETE("delete"),
    MARK_TODO("mark-todo"),
    MARK_IN_PROGRESS("mark-in-progress"),
    MARK_DONE("mark-done"),
    LIST("list"),
    HELP("help");

    private final String value;

    Command(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Command fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Команда не должна быть пустой");
        }

        String normalizedValue = value.strip();

        for (Command command : values()) {
            if (command.value.equalsIgnoreCase(normalizedValue)) {
                return command;
            }
        }

        throw new ValidationException("Неизвестная команда: " + value);
    }
}