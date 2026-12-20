package tasktracker.exception;

public class IdExhaustedException extends TaskTrackerException {

    public IdExhaustedException() {
        super("Достигнут предел идентификаторов задач");
    }
}