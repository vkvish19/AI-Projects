package io.github.vkvish19.repository;

import io.github.vkvish19.entity.TodoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for TodoItem entity
 * Provides CRUD operations and custom query methods
 */
@Repository
public interface TodoItemRepository extends JpaRepository<TodoItem, Long> {

    /**
     * Find all todos by completion status, ordered by due date ascending
     * Used for getting active todos sorted by due date
     *
     * @param completed the completion status (false for active, true for archived)
     * @return list of todos sorted by due date ascending
     */
    List<TodoItem> findByCompletedOrderByDueDateAsc(Boolean completed);

    /**
     * Find all todos by completion status, ordered by completed date descending
     * Used for getting archived todos sorted by completion date (most recent first)
     *
     * @param completed the completion status (should be true for archived items)
     * @return list of todos sorted by completed date descending
     */
    List<TodoItem> findByCompletedOrderByCompletedDateDesc(Boolean completed);
}

