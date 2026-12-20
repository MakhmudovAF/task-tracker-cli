package tasktracker.model;

public record TaskStatistics(
        long total,
        long todo,
        long inProgress,
        long done
) {

    public TaskStatistics {
        if (total < 0 || todo < 0 || inProgress < 0 || done < 0) {
            throw new IllegalArgumentException("Количество задач не может быть отрицательным");
        }

        if (todo > total || inProgress > total - todo || done != total - todo - inProgress) {
            throw new IllegalArgumentException("Некорректная статистика задач");
        }
    }

    public long notDone() {
        return total - done;
    }

    public double completionPercentage() {
        if (total == 0) {
            return 0.0;
        }

        return (double) done / total * 100;
    }
}