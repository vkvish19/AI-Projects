package io.github.vkvish19.controller;

import io.github.vkvish19.dto.CreateTodoRequest;
import io.github.vkvish19.dto.TodoItemDTO;
import io.github.vkvish19.dto.UpdateTodoRequest;
import io.github.vkvish19.service.TodoItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for TodoItem operations
 * Base path: /api/todos
 */
@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*")
public class TodoItemController {

    private final TodoItemService todoItemService;

    public TodoItemController(TodoItemService todoItemService) {
        this.todoItemService = todoItemService;
    }

    /**
     * Create a new todo item
     * POST /api/todos
     *
     * @param request the create request with todo details
     * @return the created todo item with 201 Created status
     */
    @PostMapping
    public ResponseEntity<TodoItemDTO> createTodo(@Valid @RequestBody CreateTodoRequest request) {
        TodoItemDTO created = todoItemService.createTodo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Get all active (non-completed) todo items sorted by due date
     * GET /api/todos
     *
     * @return list of active todo items with 200 OK status
     */
    @GetMapping
    public ResponseEntity<List<TodoItemDTO>> getAllActiveTodos() {
        List<TodoItemDTO> todos = todoItemService.getAllActiveTodos();
        return ResponseEntity.ok(todos);
    }

    /**
     * Get all archived (completed) todo items sorted by completed date descending
     * GET /api/todos/archived
     *
     * @return list of archived todo items with 200 OK status
     */
    @GetMapping("/archived")
    public ResponseEntity<List<TodoItemDTO>> getAllArchivedTodos() {
        List<TodoItemDTO> todos = todoItemService.getAllArchivedTodos();
        return ResponseEntity.ok(todos);
    }

    /**
     * Get a single todo item by ID
     * GET /api/todos/{id}
     *
     * @param id the todo item ID
     * @return the todo item with 200 OK status
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found (404)
     */
    @GetMapping("/{id}")
    public ResponseEntity<TodoItemDTO> getTodoById(@PathVariable Long id) {
        TodoItemDTO todo = todoItemService.getTodoById(id);
        return ResponseEntity.ok(todo);
    }

    /**
     * Update an existing todo item
     * PUT /api/todos/{id}
     *
     * @param id the todo item ID
     * @param request the update request with new details
     * @return the updated todo item with 200 OK status
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found (404)
     */
    @PutMapping("/{id}")
    public ResponseEntity<TodoItemDTO> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTodoRequest request) {
        TodoItemDTO updated = todoItemService.updateTodo(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * Toggle the completion status of a todo item
     * PATCH /api/todos/{id}/complete
     *
     * @param id the todo item ID
     * @return the updated todo item with 200 OK status
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found (404)
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<TodoItemDTO> toggleCompletion(@PathVariable Long id) {
        TodoItemDTO updated = todoItemService.toggleCompletion(id);
        return ResponseEntity.ok(updated);
    }

    /**
     * Delete a single todo item
     * DELETE /api/todos/{id}
     *
     * @param id the todo item ID
     * @return 204 No Content status
     * @throws io.github.vkvish19.exception.TodoItemNotFoundException if not found (404)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoItemService.deleteTodo(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Delete all archived (completed) todo items
     * DELETE /api/todos/archived
     *
     * @return 204 No Content status
     */
    @DeleteMapping("/archived")
    public ResponseEntity<Void> deleteAllArchived() {
        todoItemService.deleteAllArchivedTodos();
        return ResponseEntity.noContent().build();
    }

    /**
     * Delete specific archived todo items by IDs
     * DELETE /api/todos/archived/batch
     *
     * @param ids list of todo item IDs to delete
     * @return 204 No Content status
     */
    @DeleteMapping("/archived/batch")
    public ResponseEntity<Void> deleteArchivedByIds(@RequestBody List<Long> ids) {
        todoItemService.deleteArchivedTodosByIds(ids);
        return ResponseEntity.noContent().build();
    }
}

