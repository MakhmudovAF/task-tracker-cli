package tasktracker.model;

public enum TaskStatus {

    TODO("todo"),
    IN_PROGRESS("in-progress"),
    DONE("done");

    private final String value;

    TaskStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static TaskStatus fromValue(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Значение статуса не может быть пустым");
        }

        String normalizedValue = value.strip();

        for (TaskStatus status : values()) {
            if (status.value.equalsIgnoreCase(normalizedValue)) {
                return status;
            }
        }

        throw new IllegalArgumentException("Неизвестный статус: " + value);
    }
}