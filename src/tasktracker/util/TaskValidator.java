package tasktracker.util;

import tasktracker.exception.ValidationException;

public final class TaskValidator {

    private TaskValidator() {
    }

    public static long validateId(long id) {
        if (id <= 0) {
            throw new ValidationException(
                    "Идентификатор должен быть строго больше нуля"
            );
        }

        return id;
    }

    public static String validateDescription(String description) {
        if (description == null || description.isBlank()) {
            throw new ValidationException(
                    "Описание задачи не должно быть пустым"
            );
        }

        return description.strip();
    }
}