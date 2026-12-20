package tasktracker.util;

public final class TaskValidator {

    private TaskValidator() {
    }

    public static long validateId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Идентификатор должен быть строго больше нуля");
        }

        return id;
    }

    public static String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание задачи не должно быть пустым");
        }

        return description.strip();
    }
}