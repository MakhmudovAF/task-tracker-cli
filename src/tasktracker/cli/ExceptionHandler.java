package tasktracker.cli;

import tasktracker.exception.IdExhaustedException;
import tasktracker.exception.RepositoryException;
import tasktracker.exception.TaskNotFoundException;
import tasktracker.exception.ValidationException;

import java.io.PrintStream;
import java.util.Objects;

public final class ExceptionHandler {

    private ExceptionHandler() {
    }

    public static ExitCode handle(
            RuntimeException exception,
            PrintStream errorStream,
            boolean debug
    ) {
        Objects.requireNonNull(exception, "Исключение не должно быть null");
        Objects.requireNonNull(errorStream, "Поток вывода не должен быть null");

        ExitCode exitCode = resolveExitCode(exception);

        String message = exitCode == ExitCode.INTERNAL_ERROR
                ? "Произошла непредвиденная ошибка приложения"
                : exception.getMessage();

        errorStream.println("Ошибка: " + message);

        if (debug) {
            exception.printStackTrace(errorStream);
        }

        return exitCode;
    }

    private static ExitCode resolveExitCode(RuntimeException exception) {
        return switch (exception) {
            case ValidationException e -> ExitCode.INVALID_ARGUMENT;
            case TaskNotFoundException e -> ExitCode.TASK_NOT_FOUND;
            case RepositoryException e -> ExitCode.STORAGE_ERROR;
            case IdExhaustedException e -> ExitCode.ID_EXHAUSTED;
            default -> ExitCode.INTERNAL_ERROR;
        };
    }
}