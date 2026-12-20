package tasktracker.util;

import tasktracker.model.Task;
import tasktracker.model.TaskStatus;
import tasktracker.model.TaskStorage;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class JsonMapper {

    public String toJson(TaskStorage storage) {
        String tasksJson = storage.tasks().stream()
                .map(JsonMapper::taskToJson)
                .map(json -> json.indent(8).stripTrailing())
                .collect(Collectors.joining(",\n"));

        if (tasksJson.isEmpty()) {
            return String.format(Locale.ROOT, """
                    {
                        "nextId": %d,
                        "tasks": []
                    }
                    """, storage.nextId());
        }

        return String.format(Locale.ROOT, """
                {
                    "nextId": %d,
                    "tasks": [
                %s
                    ]
                }
                """, storage.nextId(), tasksJson);
    }

    public TaskStorage fromJson(String json) {
        Object parsed = new JsonParser(json).parse();

        Map<?, ?> root = requireObject(parsed);

        long nextId = requireLong(root, "nextId");

        List<?> taskValues = requireArray(root.get("tasks"));

        List<Task> tasks = new ArrayList<>();

        for (Object value : taskValues) {
            tasks.add(parseTask(requireObject(value)));
        }

        return new TaskStorage(nextId, tasks);
    }

    private static String taskToJson(Task task) {
        return String.format(Locale.ROOT, """
                        {
                            "id": %d,
                            "description": "%s",
                            "status": "%s",
                            "createdAt": "%s",
                            "updatedAt": "%s"
                        }
                        """,
                task.getId(),
                escape(task.getDescription()),
                task.getStatus().getValue(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    private static Task parseTask(Map<?, ?> data) {
        long id = requireLong(data, "id");

        String description = requireString(data, "description");

        TaskStatus status = TaskStatus.fromValue(requireString(data, "status"));

        Instant createdAt = requireInstant(data, "createdAt");

        Instant updatedAt = requireInstant(data, "updatedAt");

        return Task.restore(id, description, status, createdAt, updatedAt);
    }

    private static Map<?, ?> requireObject(Object value) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }

        throw new IllegalArgumentException("Ожидался JSON-объект");
    }

    private static List<?> requireArray(Object value) {
        if (value instanceof List<?> list) {
            return list;
        }

        throw new IllegalArgumentException("Ожидался JSON-массив");
    }

    private static String requireString(Map<?, ?> data, String key) {
        if (data.get(key) instanceof String value) {
            return value;
        }

        throw new IllegalArgumentException("Поле " + key + " должно быть строкой");
    }

    private static long requireLong(Map<?, ?> data, String key) {
        if (data.get(key) instanceof Long value) {
            return value;
        }

        throw new IllegalArgumentException("Поле " + key + " должно быть целым числом");
    }

    private static Instant requireInstant(Map<?, ?> data, String key) {
        String value = requireString(data, key);

        try {
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Некорректная дата в поле " + key, e);
        }
    }

    private static String escape(String value) {
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);

            switch (ch) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");

                default -> {
                    if (ch < 0x20 || Character.isSurrogate(ch)) {
                        result.append(String.format(Locale.ROOT, "\\u%04x", (int) ch));
                    } else {
                        result.append(ch);
                    }
                }
            }
        }

        return result.toString();
    }
}