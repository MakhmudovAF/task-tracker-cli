package tasktracker.model;

public record TaskStatistics(
        long total,
        long todo,
        long inProgress,
        long done
) {
}