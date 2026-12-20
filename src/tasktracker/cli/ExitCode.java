package tasktracker.cli;

public enum ExitCode {

    SUCCESS(0),
    INTERNAL_ERROR(1),
    INVALID_ARGUMENT(2),
    TASK_NOT_FOUND(3),
    STORAGE_ERROR(4),
    ID_EXHAUSTED(5);

    private final int value;

    ExitCode(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }
}