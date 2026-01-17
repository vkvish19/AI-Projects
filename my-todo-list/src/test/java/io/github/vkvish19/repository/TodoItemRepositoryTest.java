package io.github.vkvish19.repository;

import io.github.vkvish19.entity.TodoItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.util.List;

import static org.testng.Assert.*;

/**
 * Repository tests for TodoItemRepository
 * Uses @DataJpaTest for in-memory database testing
 */
@DataJpaTest
public class TodoItemRepositoryTest extends AbstractTestNGSpringContextTests {

    @Autowired
    private TodoItemRepository todoItemRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeMethod
    public void setUp() {
        // Clean database before each test
        todoItemRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
    }

    /**
     * Test finding active todos ordered by due date ascending
     */
    @Test
    public void testFindByCompletedOrderByDueDateAsc_WithActiveItems_ShouldReturnSortedList() {
        // Given: Multiple active todos with different due dates
        TodoItem todo1 = createTodoItem("Task 1", "Description 1", LocalDate.now().plusDays(5), false);
        TodoItem todo2 = createTodoItem("Task 2", "Description 2", LocalDate.now().plusDays(2), false);
        TodoItem todo3 = createTodoItem("Task 3", "Description 3", LocalDate.now().plusDays(10), false);

        entityManager.persist(todo1);
        entityManager.persist(todo2);
        entityManager.persist(todo3);
        entityManager.flush();

        // When: Finding active todos
        List<TodoItem> result = todoItemRepository.findByCompletedOrderByDueDateAsc(false);

        // Then: Should return 3 items sorted by due date ascending
        assertNotNull(result);
        assertEquals(result.size(), 3);
        assertEquals(result.get(0).getTitle(), "Task 2"); // Due in 2 days (earliest)
        assertEquals(result.get(1).getTitle(), "Task 1"); // Due in 5 days
        assertEquals(result.get(2).getTitle(), "Task 3"); // Due in 10 days (latest)
    }

    /**
     * Test finding active todos when none exist
     */
    @Test
    public void testFindByCompletedOrderByDueDateAsc_WithEmptyResult_ShouldReturnEmptyList() {
        // Given: No todos in database

        // When: Finding active todos
        List<TodoItem> result = todoItemRepository.findByCompletedOrderByDueDateAsc(false);

        // Then: Should return empty list
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * Test finding archived todos ordered by completed date descending
     */
    @Test
    public void testFindByCompletedOrderByCompletedDateDesc_WithArchivedItems_ShouldReturnSortedList() {
        // Given: Multiple archived todos with different completed dates
        TodoItem todo1 = createTodoItem("Task 1", "Description 1", LocalDate.now(), true);
        TodoItem todo2 = createTodoItem("Task 2", "Description 2", LocalDate.now(), true);
        TodoItem todo3 = createTodoItem("Task 3", "Description 3", LocalDate.now(), true);

        entityManager.persist(todo1);
        entityManager.flush();

        // Simulate time passing between completions
        try { Thread.sleep(10); } catch (InterruptedException e) { }

        entityManager.persist(todo2);
        entityManager.flush();

        try { Thread.sleep(10); } catch (InterruptedException e) { }

        entityManager.persist(todo3);
        entityManager.flush();

        // When: Finding archived todos
        List<TodoItem> result = todoItemRepository.findByCompletedOrderByCompletedDateDesc(true);

        // Then: Should return 3 items sorted by completed date descending (most recent first)
        assertNotNull(result);
        assertEquals(result.size(), 3);
        assertEquals(result.get(0).getTitle(), "Task 3"); // Most recently completed
        assertEquals(result.get(2).getTitle(), "Task 1"); // Earliest completed
    }

    /**
     * Test finding archived todos when none exist
     */
    @Test
    public void testFindByCompletedOrderByCompletedDateDesc_WithEmptyResult_ShouldReturnEmptyList() {
        // Given: No archived todos

        // When: Finding archived todos
        List<TodoItem> result = todoItemRepository.findByCompletedOrderByCompletedDateDesc(true);

        // Then: Should return empty list
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /**
     * Test save and findById
     */
    @Test
    public void testSave_WithValidEntity_ShouldPersist() {
        // Given: A valid todo item
        TodoItem todo = createTodoItem("Test Task", "Test Description", LocalDate.now().plusDays(3), false);

        // When: Saving the entity
        TodoItem saved = todoItemRepository.save(todo);
        entityManager.flush();
        entityManager.clear();

        // Then: Should be persisted with generated ID
        assertNotNull(saved.getId());

        // And: Should be retrievable by ID
        TodoItem found = todoItemRepository.findById(saved.getId()).orElse(null);
        assertNotNull(found);
        assertEquals(found.getTitle(), "Test Task");
        assertEquals(found.getDescription(), "Test Description");
        assertEquals(found.getCompleted(), false);
    }

    /**
     * Test findById with non-existing ID
     */
    @Test
    public void testFindById_WithNonExistingId_ShouldReturnEmpty() {
        // Given: No todo with ID 999

        // When: Finding by non-existing ID
        var result = todoItemRepository.findById(999L);

        // Then: Should return empty Optional
        assertFalse(result.isPresent());
    }

    /**
     * Test delete operation
     */
    @Test
    public void testDeleteById_WithExistingId_ShouldRemove() {
        // Given: A persisted todo
        TodoItem todo = createTodoItem("To Delete", "Will be removed", LocalDate.now(), false);
        TodoItem saved = todoItemRepository.save(todo);
        entityManager.flush();
        Long id = saved.getId();

        // When: Deleting by ID
        todoItemRepository.deleteById(id);
        entityManager.flush();

        // Then: Should no longer exist
        var result = todoItemRepository.findById(id);
        assertFalse(result.isPresent());
    }

    /**
     * Test that completed todos are excluded from active list
     */
    @Test
    public void testFindByCompletedOrderByDueDateAsc_OnlyReturnsActiveTodos() {
        // Given: Mix of active and completed todos
        TodoItem active1 = createTodoItem("Active 1", "Active", LocalDate.now().plusDays(1), false);
        TodoItem active2 = createTodoItem("Active 2", "Active", LocalDate.now().plusDays(2), false);
        TodoItem completed = createTodoItem("Completed", "Done", LocalDate.now(), true);

        entityManager.persist(active1);
        entityManager.persist(active2);
        entityManager.persist(completed);
        entityManager.flush();

        // When: Finding active todos
        List<TodoItem> result = todoItemRepository.findByCompletedOrderByDueDateAsc(false);

        // Then: Should only return active todos (not completed)
        assertNotNull(result);
        assertEquals(result.size(), 2);
        assertTrue(result.stream().noneMatch(TodoItem::getCompleted));
    }

    /**
     * Helper method to create a TodoItem for testing
     */
    private TodoItem createTodoItem(String title, String description, LocalDate dueDate, boolean completed) {
        TodoItem todo = new TodoItem();
        todo.setTitle(title);
        todo.setDescription(description);
        todo.setDueDate(dueDate);
        todo.setCompleted(completed);
        if (completed) {
            todo.setCompletedDate(java.time.LocalDateTime.now());
        }
        return todo;
    }
}

