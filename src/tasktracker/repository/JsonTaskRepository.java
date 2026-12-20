package tasktracker.repository;

import tasktracker.exception.IdExhaustedException;
import tasktracker.exception.StorageCorruptedException;
import tasktracker.exception.StorageReadException;
import tasktracker.exception.StorageWriteException;
import tasktracker.exception.ValidationException;
import tasktracker.model.Task;
import tasktracker.model.TaskStorage;
import tasktracker.util.JsonMapper;
import tasktracker.util.TaskValidator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JsonTaskRepository implements TaskRepository {

    private final Path filePath;

    private final JsonMapper mapper;

    public JsonTaskRepository(Path filePath) {
        this(filePath, new JsonMapper());
    }

    public JsonTaskRepository(Path filePath, JsonMapper mapper) {
        this.filePath = Objects.requireNonNull(
                filePath,
                "Путь не должен быть null"
        ).toAbsolutePath().normalize();

        this.mapper = Objects.requireNonNull(
                mapper,
                "JsonMapper не должен быть null"
        );

        initializeStorage();
    }

    private void initializeStorage() {
        Path parent = filePath.getParent();

        if (parent == null) {
            throw new StorageWriteException(
                    "Некорректный путь к файлу хранилища: " + filePath
            );
        }

        try {
            Files.createDirectories(parent);
        } catch (IOException | SecurityException e) {
            throw new StorageWriteException(
                    "Не удалось создать директорию хранилища: " + parent,
                    e
            );
        }

        boolean storageMissing;

        try {
            storageMissing = Files.notExists(filePath);
        } catch (SecurityException e) {
            throw new StorageReadException(
                    "Не удалось проверить существование хранилища: " + filePath,
                    e
            );
        }

        if (storageMissing) {
            writeStorage(TaskStorage.empty());
        }

        readStorage();
    }

    @Override
    public void save(Task task) {
        Objects.requireNonNull(task, "Задача не должна быть null");

        TaskStorage storage = readStorage();

        List<Task> tasks = new ArrayList<>(storage.tasks());

        int index = findTaskIndex(tasks, task.getId());

        if (index >= 0) {
            tasks.set(index, task);
        } else {
            tasks.add(task);
        }

        long nextId = calculateNextId(storage.nextId(), task.getId());

        writeStorage(new TaskStorage(nextId, tasks));
    }

    @Override
    public Optional<Task> findById(long id) {
        TaskValidator.validateId(id);

        return readStorage().tasks().stream()
                .filter(task -> task.getId() == id)
                .findFirst();
    }

    @Override
    public List<Task> findAll() {
        return readStorage().tasks();
    }

    @Override
    public boolean deleteById(long id) {
        TaskValidator.validateId(id);

        TaskStorage storage = readStorage();

        List<Task> tasks = new ArrayList<>(storage.tasks());

        boolean deleted = tasks.removeIf(task -> task.getId() == id);

        if (deleted) {
            writeStorage(new TaskStorage(storage.nextId(), tasks));
        }

        return deleted;
    }

    @Override
    public boolean existsById(long id) {
        return findById(id).isPresent();
    }

    @Override
    public long nextId() {
        TaskStorage storage = readStorage();

        long nextId = storage.nextId();

        if (nextId == Long.MAX_VALUE) {
            throw new IdExhaustedException();
        }

        writeStorage(new TaskStorage(nextId + 1, storage.tasks()));

        return nextId;
    }

    private TaskStorage readStorage() {
        String json;

        try {
            json = Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException | SecurityException e) {
            throw new StorageReadException(
                    "Не удалось прочитать хранилище: " + filePath,
                    e
            );
        }

        try {
            return mapper.fromJson(json);
        } catch (IllegalArgumentException | ValidationException e) {
            throw new StorageCorruptedException(
                    "Хранилище содержит некорректные данные: " + filePath,
                    e
            );
        }
    }

    private void writeStorage(TaskStorage storage) {
        String json = mapper.toJson(storage);

        Path tempFile = null;

        try {
            tempFile = Files.createTempFile(
                    filePath.getParent(),
                    "tasktracker-",
                    ".tmp"
            );

            Files.writeString(
                    tempFile,
                    json,
                    StandardCharsets.UTF_8
            );

            replaceStorage(tempFile);
        } catch (IOException | SecurityException e) {
            throw new StorageWriteException(
                    "Не удалось сохранить хранилище: " + filePath,
                    e
            );
        } finally {
            deleteTempFile(tempFile);
        }
    }

    private void replaceStorage(Path tempFile) throws IOException {
        try {
            Files.move(
                    tempFile,
                    filePath,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(
                    tempFile,
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    private static void deleteTempFile(Path tempFile) {
        if (tempFile == null) {
            return;
        }

        try {
            Files.deleteIfExists(tempFile);
        } catch (IOException | SecurityException e) {
            System.err.println(
                    "Предупреждение: не удалось удалить временный файл: " + tempFile
            );
        }
    }

    private static int findTaskIndex(List<Task> tasks, long id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).getId() == id) {
                return i;
            }
        }

        return -1;
    }

    private static long calculateNextId(long currentNextId, long taskId) {
        if (taskId == Long.MAX_VALUE) {
            return Long.MAX_VALUE;
        }

        return Math.max(currentNextId, taskId + 1);
    }
}