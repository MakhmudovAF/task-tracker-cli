package tasktracker.repository;

import tasktracker.model.Task;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {

    /**
     * Сохраняет новую задачу или обновляет существующую.
     */
    void save(Task task);

    /**
     * Возвращает задачу по идентификатору.
     * Для гарантированного сохранения изменений необходимо явно вызвать save().
     */
    Optional<Task> findById(long id);

    /**
     * Возвращает все задачи.
     */
    List<Task> findAll();

    /**
     * Удаляет задачу по идентификатору.
     *
     * @return true, если задача была удалена
     */
    boolean deleteById(long id);

    /**
     * Проверяет существование задачи.
     */
    boolean existsById(long id);

    /**
     * Резервирует следующий уникальный идентификатор.
     */
    long nextId();
}