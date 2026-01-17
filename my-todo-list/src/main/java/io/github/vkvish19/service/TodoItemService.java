package io.github.vkvish19.service;

import io.github.vkvish19.dto.CreateTodoRequest;
import io.github.vkvish19.dto.TodoItemDTO;
import io.github.vkvish19.dto.UpdateTodoRequest;
import io.github.vkvish19.enums.UrgencyLevel;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for TodoItem business logic
 * Defines all operations for managing todo items
 */
public interface TodoItemService {

    /**
     * Create a new todo item
     *
     * @param request the create request containing todo details
     * @return the created todo item as DTO
     */
    TodoItemDTO createTodo(CreateTodoRequest request);

    /**
     * Get all active (non-completed) todo items sorted by due date ascending
     *
     * @return list of active todo items
     */
    List<TodoItemDTO> getAllActiveTodos();

    /**
     * Get all archived (completed) todo items sorted by completed date descending
     *
     * @return list of archived todo items
     */
    List<TodoItemDTO> getAllArchivedTodos();

    /**
     * Get a single todo item by ID
     *
     * @param id the todo item ID
     * @return the todo item as DTO
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found
     */
    TodoItemDTO getTodoById(Long id);

    /**
     * Update an existing todo item
     *
     * @param id the todo item ID
     * @param request the update request containing new details
     * @return the updated todo item as DTO
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found
     */
    TodoItemDTO updateTodo(Long id, UpdateTodoRequest request);

    /**
     * Delete a todo item
     *
     * @param id the todo item ID
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found
     */
    void deleteTodo(Long id);

    /**
     * Toggle the completion status of a todo item
     * Sets completed=true and completedDate=now if currently false
     * Sets completed=false and completedDate=null if currently true
     *
     * @param id the todo item ID
     * @return the updated todo item as DTO
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found
     */
    TodoItemDTO toggleCompletion(Long id);

    /**
     * Delete all archived (completed) todo items
     */
    void deleteAllArchivedTodos();

    /**
     * Delete specific archived todo items by IDs
     * Only deletes items that are both: in the ID list AND completed=true
     *
     * @param ids list of todo item IDs to delete
     */
    void deleteArchivedTodosByIds(List<Long> ids);

    /**
     * Calculate the urgency level based on due date
     *
     * @param dueDate the due date to evaluate
     * @return the urgency level (GREEN, YELLOW, AMBER, RED)
     */
    UrgencyLevel calculateUrgencyLevel(LocalDate dueDate);
}

