package tasktracker.cli;

import tasktracker.model.Task;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class TaskTableFormatter {

    private static final int MAX_DESCRIPTION_LENGTH = 50;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm:ss", Locale.ROOT)
            .withZone(ZoneId.systemDefault());

    private static final List<String> HEADERS = List.of(
            "ID",
            "Description",
            "Status",
            "Created At",
            "Updated At"
    );

    private TaskTableFormatter() {
    }

    public static String format(List<Task> tasks) {
        Objects.requireNonNull(tasks, "Список задач не должен быть null");

        if (tasks.isEmpty()) {
            return "Задачи не найдены.";
        }

        List<List<String>> rows = new ArrayList<>();

        for (Task task : tasks) {
            rows.add(toRow(task));
        }

        int[] widths = calculateWidths(rows);

        String separator = createSeparator(widths);

        StringBuilder result = new StringBuilder();

        result.append(separator).append('\n');

        result.append(formatRow(HEADERS, widths)).append('\n');

        result.append(separator).append('\n');

        for (List<String> row : rows) {
            result.append(formatRow(row, widths)).append('\n');
        }

        result.append(separator).append('\n');

        result.append("Всего задач: ").append(tasks.size());

        return result.toString();
    }

    private static List<String> toRow(Task task) {
        return List.of(
                String.valueOf(task.getId()),
                formatDescription(task.getDescription()),
                task.getStatus().getValue(),
                DATE_FORMATTER.format(task.getCreatedAt()),
                DATE_FORMATTER.format(task.getUpdatedAt())
        );
    }

    private static String formatDescription(String description) {
        String normalized = description.replaceAll("\\p{Cntrl}", " ");

        int length = normalized.codePointCount(0, normalized.length());

        if (length <= MAX_DESCRIPTION_LENGTH) {
            return normalized;
        }

        int endIndex = normalized.offsetByCodePoints(0, MAX_DESCRIPTION_LENGTH - 3);

        return normalized.substring(0, endIndex) + "...";
    }

    private static int[] calculateWidths(List<List<String>> rows) {
        int[] widths = new int[HEADERS.size()];

        for (int i = 0; i < HEADERS.size(); i++) {
            widths[i] = HEADERS.get(i).length();
        }

        for (List<String> row : rows) {
            for (int i = 0; i < row.size(); i++) {
                widths[i] = Math.max(widths[i], row.get(i).length());
            }
        }

        return widths;
    }

    private static String createSeparator(int[] widths) {
        StringBuilder result = new StringBuilder("+");

        for (int width : widths) {
            result.append("-".repeat(width + 2));
            result.append('+');
        }

        return result.toString();
    }

    private static String formatRow(List<String> row, int[] widths) {
        StringBuilder result = new StringBuilder("|");

        for (int i = 0; i < row.size(); i++) {
            String value = row.get(i);

            result.append(' ');
            result.append(value);
            result.append(" ".repeat(widths[i] - value.length()));
            result.append(" |");
        }

        return result.toString();
    }
}