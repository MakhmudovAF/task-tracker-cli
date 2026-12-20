package tasktracker.exception;

public class TaskNotFoundException extends RuntimeException {

    private final long taskId;

    public TaskNotFoundException(long taskId) {
        super("Задача с ID " + taskId + " не найдена");

        this.taskId = taskId;
    }

    public long getTaskId() {
        return taskId;
    }
}