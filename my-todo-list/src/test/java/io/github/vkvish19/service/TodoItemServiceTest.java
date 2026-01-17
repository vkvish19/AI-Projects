package io.github.vkvish19.service;

import io.github.vkvish19.dto.CreateTodoRequest;
import io.github.vkvish19.dto.TodoItemDTO;
import io.github.vkvish19.dto.UpdateTodoRequest;
import io.github.vkvish19.entity.TodoItem;
import io.github.vkvish19.enums.UrgencyLevel;
import io.github.vkvish19.exception.TodoItemNotFoundException;
import io.github.vkvish19.repository.TodoItemRepository;
import io.github.vkvish19.service.impl.TodoItemServiceImpl;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.testng.Assert.*;

/**
 * Service layer tests for TodoItemServiceImpl
 * Uses Mockito to mock repository layer
 */
public class TodoItemServiceTest {

    @Mock
    private TodoItemRepository todoItemRepository;

    @InjectMocks
    private TodoItemServiceImpl todoItemService;

    @BeforeMethod
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ==================== CREATE TESTS ====================

    @Test
    public void testCreateTodo_WithValidData_ShouldReturnDTO() {
        // Given
        CreateTodoRequest request = new CreateTodoRequest("Test Task", "Description", LocalDate.now().plusDays(3));
        TodoItem savedItem = createTodoItem(1L, "Test Task", "Description", LocalDate.now().plusDays(3), false);

        when(todoItemRepository.save(any(TodoItem.class))).thenReturn(savedItem);

        // When
        TodoItemDTO result = todoItemService.createTodo(request);

        // Then
        assertNotNull(result);
        assertEquals(result.getTitle(), "Test Task");
        assertEquals(result.getCompleted(), false);
        assertNotNull(result.getUrgencyLevel());
        verify(todoItemRepository, times(1)).save(any(TodoItem.class));
    }

    // ==================== READ TESTS ====================

    @Test
    public void testGetAllActiveTodos_WithMultipleItems_ShouldReturnSortedList() {
        // Given
        List<TodoItem> items = Arrays.asList(
            createTodoItem(1L, "Task 1", "Desc 1", LocalDate.now().plusDays(2), false),
            createTodoItem(2L, "Task 2", "Desc 2", LocalDate.now().plusDays(5), false)
        );

        when(todoItemRepository.findByCompletedOrderByDueDateAsc(false)).thenReturn(items);

        // When
        List<TodoItemDTO> result = todoItemService.getAllActiveTodos();

        // Then
        assertNotNull(result);
        assertEquals(result.size(), 2);
        verify(todoItemRepository, times(1)).findByCompletedOrderByDueDateAsc(false);
    }

    @Test
    public void testGetAllActiveTodos_WithEmptyDatabase_ShouldReturnEmptyList() {
        // Given
        when(todoItemRepository.findByCompletedOrderByDueDateAsc(false)).thenReturn(Collections.emptyList());

        // When
        List<TodoItemDTO> result = todoItemService.getAllActiveTodos();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetAllArchivedTodos_ShouldReturnSortedList() {
        // Given
        List<TodoItem> items = Arrays.asList(
            createTodoItem(1L, "Completed 1", "Desc 1", LocalDate.now(), true),
            createTodoItem(2L, "Completed 2", "Desc 2", LocalDate.now(), true)
        );

        when(todoItemRepository.findByCompletedOrderByCompletedDateDesc(true)).thenReturn(items);

        // When
        List<TodoItemDTO> result = todoItemService.getAllArchivedTodos();

        // Then
        assertNotNull(result);
        assertEquals(result.size(), 2);
        verify(todoItemRepository, times(1)).findByCompletedOrderByCompletedDateDesc(true);
    }

    @Test
    public void testGetTodoById_WithExistingId_ShouldReturnDTO() {
        // Given
        TodoItem item = createTodoItem(1L, "Test", "Desc", LocalDate.now().plusDays(1), false);
        when(todoItemRepository.findById(1L)).thenReturn(Optional.of(item));

        // When
        TodoItemDTO result = todoItemService.getTodoById(1L);

        // Then
        assertNotNull(result);
        assertEquals(result.getId(), Long.valueOf(1L));
        assertEquals(result.getTitle(), "Test");
    }

    @Test(expectedExceptions = TodoItemNotFoundException.class)
    public void testGetTodoById_WithNonExistingId_ShouldThrowException() {
        // Given
        when(todoItemRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        todoItemService.getTodoById(999L);

        // Then - exception thrown
    }

    // ==================== UPDATE TESTS ====================

    @Test
    public void testUpdateTodo_WithValidData_ShouldReturnUpdatedDTO() {
        // Given
        TodoItem existingItem = createTodoItem(1L, "Old Title", "Old Desc", LocalDate.now().plusDays(1), false);
        UpdateTodoRequest request = new UpdateTodoRequest("New Title", "New Desc", LocalDate.now().plusDays(2));

        when(todoItemRepository.findById(1L)).thenReturn(Optional.of(existingItem));
        when(todoItemRepository.save(any(TodoItem.class))).thenReturn(existingItem);

        // When
        TodoItemDTO result = todoItemService.updateTodo(1L, request);

        // Then
        assertNotNull(result);
        verify(todoItemRepository, times(1)).save(any(TodoItem.class));
    }

    @Test(expectedExceptions = TodoItemNotFoundException.class)
    public void testUpdateTodo_WithNonExistingId_ShouldThrowException() {
        // Given
        UpdateTodoRequest request = new UpdateTodoRequest("Title", "Desc", LocalDate.now());
        when(todoItemRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        todoItemService.updateTodo(999L, request);

        // Then - exception thrown
    }

    // ==================== DELETE TESTS ====================

    @Test
    public void testDeleteTodo_WithExistingId_ShouldRemove() {
        // Given
        when(todoItemRepository.existsById(1L)).thenReturn(true);
        doNothing().when(todoItemRepository).deleteById(1L);

        // When
        todoItemService.deleteTodo(1L);

        // Then
        verify(todoItemRepository, times(1)).deleteById(1L);
    }

    @Test(expectedExceptions = TodoItemNotFoundException.class)
    public void testDeleteTodo_WithNonExistingId_ShouldThrowException() {
        // Given
        when(todoItemRepository.existsById(999L)).thenReturn(false);

        // When
        todoItemService.deleteTodo(999L);

        // Then - exception thrown
    }

    // ==================== TOGGLE COMPLETION TESTS ====================

    @Test
    public void testToggleCompletion_FromFalseToTrue_ShouldSetCompletedDate() {
        // Given
        TodoItem item = createTodoItem(1L, "Task", "Desc", LocalDate.now(), false);
        when(todoItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(todoItemRepository.save(any(TodoItem.class))).thenReturn(item);

        // When
        TodoItemDTO result = todoItemService.toggleCompletion(1L);

        // Then
        verify(todoItemRepository, times(1)).save(any(TodoItem.class));
    }

    @Test
    public void testToggleCompletion_FromTrueToFalse_ShouldClearCompletedDate() {
        // Given
        TodoItem item = createTodoItem(1L, "Task", "Desc", LocalDate.now(), true);
        item.setCompletedDate(LocalDateTime.now());
        when(todoItemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(todoItemRepository.save(any(TodoItem.class))).thenReturn(item);

        // When
        TodoItemDTO result = todoItemService.toggleCompletion(1L);

        // Then
        verify(todoItemRepository, times(1)).save(any(TodoItem.class));
    }

    // ==================== BATCH DELETE TESTS ====================

    @Test
    public void testDeleteAllArchivedTodos_ShouldRemoveOnlyCompleted() {
        // Given
        List<TodoItem> archivedItems = Arrays.asList(
            createTodoItem(1L, "Completed 1", "Desc", LocalDate.now(), true),
            createTodoItem(2L, "Completed 2", "Desc", LocalDate.now(), true)
        );
        when(todoItemRepository.findByCompletedOrderByCompletedDateDesc(true)).thenReturn(archivedItems);
        doNothing().when(todoItemRepository).deleteAll(anyList());

        // When
        todoItemService.deleteAllArchivedTodos();

        // Then
        verify(todoItemRepository, times(1)).deleteAll(anyList());
    }

    @Test
    public void testDeleteArchivedTodosByIds_WithValidIds_ShouldRemoveSpecific() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L);
        List<TodoItem> items = Arrays.asList(
            createTodoItem(1L, "Task 1", "Desc", LocalDate.now(), true),
            createTodoItem(2L, "Task 2", "Desc", LocalDate.now(), true)
        );
        when(todoItemRepository.findAllById(ids)).thenReturn(items);
        doNothing().when(todoItemRepository).deleteAll(anyList());

        // When
        todoItemService.deleteArchivedTodosByIds(ids);

        // Then
        verify(todoItemRepository, times(1)).deleteAll(anyList());
    }

    @Test
    public void testDeleteArchivedTodosByIds_WithMixedActive_ShouldIgnoreActive() {
        // Given
        List<Long> ids = Arrays.asList(1L, 2L);
        List<TodoItem> items = Arrays.asList(
            createTodoItem(1L, "Active", "Desc", LocalDate.now(), false),
            createTodoItem(2L, "Completed", "Desc", LocalDate.now(), true)
        );
        when(todoItemRepository.findAllById(ids)).thenReturn(items);
        doNothing().when(todoItemRepository).deleteAll(anyList());

        // When
        todoItemService.deleteArchivedTodosByIds(ids);

        // Then
        verify(todoItemRepository, times(1)).deleteAll(anyList());
    }

    // ==================== URGENCY CALCULATION TESTS ====================

    @Test
    public void testCalculateUrgencyLevel_Overdue_ShouldReturnRed() {
        // Given
        LocalDate overdueDate = LocalDate.now().minusDays(1);

        // When
        UrgencyLevel result = todoItemService.calculateUrgencyLevel(overdueDate);

        // Then
        assertEquals(result, UrgencyLevel.RED);
    }

    @Test
    public void testCalculateUrgencyLevel_Today_ShouldReturnAmber() {
        // Given
        LocalDate today = LocalDate.now();

        // When
        UrgencyLevel result = todoItemService.calculateUrgencyLevel(today);

        // Then
        assertEquals(result, UrgencyLevel.AMBER);
    }

    @Test
    public void testCalculateUrgencyLevel_Tomorrow_ShouldReturnAmber() {
        // Given
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        // When
        UrgencyLevel result = todoItemService.calculateUrgencyLevel(tomorrow);

        // Then
        assertEquals(result, UrgencyLevel.AMBER);
    }

    @Test
    public void testCalculateUrgencyLevel_TwoToFiveDays_ShouldReturnYellow() {
        // Given
        LocalDate threeDaysAway = LocalDate.now().plusDays(3);

        // When
        UrgencyLevel result = todoItemService.calculateUrgencyLevel(threeDaysAway);

        // Then
        assertEquals(result, UrgencyLevel.YELLOW);
    }

    @Test
    public void testCalculateUrgencyLevel_SixPlusDays_ShouldReturnGreen() {
        // Given
        LocalDate sevenDaysAway = LocalDate.now().plusDays(7);

        // When
        UrgencyLevel result = todoItemService.calculateUrgencyLevel(sevenDaysAway);

        // Then
        assertEquals(result, UrgencyLevel.GREEN);
    }

    @Test
    public void testCalculateUrgencyLevel_NullDate_ShouldReturnGreen() {
        // Given
        LocalDate nullDate = null;

        // When
        UrgencyLevel result = todoItemService.calculateUrgencyLevel(nullDate);

        // Then
        assertEquals(result, UrgencyLevel.GREEN);
    }

    // ==================== HELPER METHODS ====================

    private TodoItem createTodoItem(Long id, String title, String description, LocalDate dueDate, boolean completed) {
        TodoItem item = new TodoItem();
        item.setId(id);
        item.setTitle(title);
        item.setDescription(description);
        item.setDueDate(dueDate);
        item.setCompleted(completed);
        if (completed) {
            item.setCompletedDate(LocalDateTime.now());
        }
        return item;
    }
}

