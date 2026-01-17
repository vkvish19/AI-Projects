package io.github.vkvish19.service.impl;

import io.github.vkvish19.dto.CreateTodoRequest;
import io.github.vkvish19.dto.TodoItemDTO;
import io.github.vkvish19.dto.UpdateTodoRequest;
import io.github.vkvish19.entity.TodoItem;
import io.github.vkvish19.enums.UrgencyLevel;
import io.github.vkvish19.exception.TodoItemNotFoundException;
import io.github.vkvish19.repository.TodoItemRepository;
import io.github.vkvish19.service.TodoItemService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of TodoItemService
 * Handles all business logic for todo items
 */
@Service
@Transactional
public class TodoItemServiceImpl implements TodoItemService {

    private final TodoItemRepository todoItemRepository;

    public TodoItemServiceImpl(TodoItemRepository todoItemRepository) {
        this.todoItemRepository = todoItemRepository;
    }

    @Override
    public TodoItemDTO createTodo(CreateTodoRequest request) {
        TodoItem todoItem = new TodoItem();
        todoItem.setTitle(request.getTitle());
        todoItem.setDescription(request.getDescription());
        todoItem.setDueDate(request.getDueDate());
        todoItem.setCompleted(false);

        TodoItem saved = todoItemRepository.save(todoItem);
        return convertToDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TodoItemDTO> getAllActiveTodos() {
        List<TodoItem> activeTodos = todoItemRepository.findByCompletedOrderByDueDateAsc(false);
        return activeTodos.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TodoItemDTO> getAllArchivedTodos() {
        List<TodoItem> archivedTodos = todoItemRepository.findByCompletedOrderByCompletedDateDesc(true);
        return archivedTodos.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TodoItemDTO getTodoById(Long id) {
        TodoItem todoItem = todoItemRepository.findById(id)
                .orElseThrow(() -> new TodoItemNotFoundException(id));
        return convertToDTO(todoItem);
    }

    @Override
    public TodoItemDTO updateTodo(Long id, UpdateTodoRequest request) {
        TodoItem todoItem = todoItemRepository.findById(id)
                .orElseThrow(() -> new TodoItemNotFoundException(id));

        todoItem.setTitle(request.getTitle());
        todoItem.setDescription(request.getDescription());
        todoItem.setDueDate(request.getDueDate());

        TodoItem updated = todoItemRepository.save(todoItem);
        return convertToDTO(updated);
    }

    @Override
    public void deleteTodo(Long id) {
        if (!todoItemRepository.existsById(id)) {
            throw new TodoItemNotFoundException(id);
        }
        todoItemRepository.deleteById(id);
    }

    @Override
    public TodoItemDTO toggleCompletion(Long id) {
        TodoItem todoItem = todoItemRepository.findById(id)
                .orElseThrow(() -> new TodoItemNotFoundException(id));

        // Toggle completion status
        if (Boolean.TRUE.equals(todoItem.getCompleted())) {
            // Mark as incomplete
            todoItem.setCompleted(false);
            todoItem.setCompletedDate(null);
        } else {
            // Mark as complete
            todoItem.setCompleted(true);
            todoItem.setCompletedDate(LocalDateTime.now());
        }

        TodoItem updated = todoItemRepository.save(todoItem);
        return convertToDTO(updated);
    }

    @Override
    public void deleteAllArchivedTodos() {
        List<TodoItem> archivedTodos = todoItemRepository.findByCompletedOrderByCompletedDateDesc(true);
        todoItemRepository.deleteAll(archivedTodos);
    }

    @Override
    public void deleteArchivedTodosByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        // Only delete items that are both: in the ID list AND completed=true
        List<TodoItem> todosToDelete = todoItemRepository.findAllById(ids).stream()
                .filter(todo -> Boolean.TRUE.equals(todo.getCompleted()))
                .collect(Collectors.toList());

        todoItemRepository.deleteAll(todosToDelete);
    }

    @Override
    public UrgencyLevel calculateUrgencyLevel(LocalDate dueDate) {
        if (dueDate == null) {
            return UrgencyLevel.GREEN;
        }

        LocalDate today = LocalDate.now();
        long daysUntilDue = ChronoUnit.DAYS.between(today, dueDate);

        if (daysUntilDue < 0) {
            return UrgencyLevel.RED;      // Overdue
        } else if (daysUntilDue <= 1) {
            return UrgencyLevel.AMBER;    // 0-1 days (today or tomorrow)
        } else if (daysUntilDue <= 5) {
            return UrgencyLevel.YELLOW;   // 2-5 days
        } else {
            return UrgencyLevel.GREEN;    // 6+ days
        }
    }

    /**
     * Convert TodoItem entity to TodoItemDTO with calculated fields
     *
     * @param todoItem the entity to convert
     * @return the DTO with all fields populated
     */
    private TodoItemDTO convertToDTO(TodoItem todoItem) {
        TodoItemDTO dto = new TodoItemDTO();
        dto.setId(todoItem.getId());
        dto.setTitle(todoItem.getTitle());
        dto.setDescription(todoItem.getDescription());
        dto.setDueDate(todoItem.getDueDate());
        dto.setCompleted(todoItem.getCompleted());
        dto.setCompletedDate(todoItem.getCompletedDate());
        dto.setCreatedDate(todoItem.getCreatedDate());
        dto.setUpdatedDate(todoItem.getUpdatedDate());

        // Calculate urgency level
        UrgencyLevel urgency = calculateUrgencyLevel(todoItem.getDueDate());
        dto.setUrgencyLevel(urgency);

        // Calculate days until due
        if (todoItem.getDueDate() != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), todoItem.getDueDate());
            dto.setDaysUntilDue(days);
        }

        return dto;
    }
}

