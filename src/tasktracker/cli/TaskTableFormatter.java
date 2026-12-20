package tasktracker.cli;

import tasktracker.model.Task;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class TaskTableFormatter {

    private static final int MAX_DESCRIPTION_WIDTH = 40;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss", Locale.ROOT)
                    .withZone(ZoneId.systemDefault());

    private TaskTableFormatter() {
    }

    public static String format(List<Task> tasks) {
        Objects.requireNonNull(tasks, "Список задач не должен быть null");

        if (tasks.isEmpty()) {
            return "Задачи не найдены.";
        }

        List<List<String>> rows = tasks.stream()
                .map(TaskTableFormatter::toRow)
                .toList();

        List<String> headers = List.of(
                "ID",
                "Description",
                "Status",
                "Created At",
                "Updated At"
        );

        int[] widths = calculateWidths(headers, rows);

        StringBuilder result = new StringBuilder();

        String separator = createSeparator(widths);

        result.append(separator).append(System.lineSeparator());
        result.append(formatRow(headers, widths)).append(System.lineSeparator());
        result.append(separator).append(System.lineSeparator());

        for (List<String> row : rows) {
            result.append(formatRow(row, widths))
                    .append(System.lineSeparator());
        }

        result.append(separator).append(System.lineSeparator());
        result.append("Всего задач: ").append(tasks.size());

        return result.toString();
    }

    private static List<String> toRow(Task task) {
        return List.of(
                Long.toString(task.getId()),
                truncateDescription(sanitizeDescription(task.getDescription())),
                task.getStatus().getValue(),
                DATE_FORMATTER.format(task.getCreatedAt()),
                DATE_FORMATTER.format(task.getUpdatedAt())
        );
    }

    private static String sanitizeDescription(String description) {
        return description
                .replace("\\", "\\\\")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                .replace("\b", "\\b")
                .replace("\f", "\\f");
    }

    private static int[] calculateWidths(
            List<String> headers,
            List<List<String>> rows
    ) {
        int[] widths = new int[headers.size()];

        for (int i = 0; i < headers.size(); i++) {
            widths[i] = textLength(headers.get(i));
        }

        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                widths[i] = Math.max(widths[i], textLength(row.get(i)));
            }
        }

        return widths;
    }

    private static String createSeparator(int[] widths) {
        StringBuilder separator = new StringBuilder("+");

        for (int width : widths) {
            separator.append("-".repeat(width + 2))
                    .append("+");
        }

        return separator.toString();
    }

    private static String formatRow(List<String> values, int[] widths) {
        StringBuilder row = new StringBuilder("|");

        for (int i = 0; i < values.size(); i++) {
            String value = values.get(i);

            row.append(" ")
                    .append(value)
                    .append(" ".repeat(widths[i] - textLength(value)))
                    .append(" |");
        }

        return row.toString();
    }

    private static String truncateDescription(String description) {
        int length = description.codePointCount(0, description.length());

        if (length <= MAX_DESCRIPTION_WIDTH) {
            return description;
        }

        int endIndex = description.offsetByCodePoints(0, MAX_DESCRIPTION_WIDTH - 3);

        return description.substring(0, endIndex) + "...";
    }

    private static int textLength(String value) {
        return value.codePointCount(0, value.length());
    }
}