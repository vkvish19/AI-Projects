# Todo List Application - Test Strategy

**Version**: 1.0  
**Date**: 2026-01-16  
**Test Framework**: TestNG (Backend), Jest (Frontend)

---

## 1. Testing Approach

### 1.1 Test-Driven Development (TDD)

**Philosophy**: Write tests FIRST, then implementation

**TDD Cycle** (Red-Green-Refactor):
1. **RED**: Write a failing test
2. **GREEN**: Write minimal code to make test pass
3. **REFACTOR**: Clean up code while maintaining all tests green

**Benefits**:
- Higher code quality
- Better test coverage
- Fewer bugs
- Living documentation
- Confidence in refactoring

### 1.2 Testing Pyramid

```
           ╱╲
          ╱  ╲          E2E Tests (Manual)
         ╱────╲         ~5% of testing effort
        ╱      ╲        
       ╱────────╲       Integration Tests
      ╱          ╲      ~25% of testing effort
     ╱────────────╲     
    ╱              ╲    Unit Tests
   ╱────────────────╲   ~70% of testing effort
```

---

## 2. Backend Testing Strategy

### 2.1 Test Framework & Tools

- **Testing Framework**: TestNG 7.8.0
- **Mocking**: Mockito
- **Test Data**: In-memory H2 database for integration tests
- **Coverage Tool**: JaCoCo
- **Assertions**: TestNG assertions + Hamcrest matchers

### 2.2 Coverage Requirements

| Layer | Minimum Coverage | Target Coverage |
|-------|------------------|-----------------|
| Overall | 80% | 90%+ |
| Service Layer | 90% | 95%+ |
| Controller Layer | 90% | 95%+ |
| Repository Layer | 80% | 85%+ |
| Entity/DTO | 60% | 70%+ |
| Exception Handlers | 100% | 100% |

### 2.3 Unit Tests - Repository Layer

**File**: `TodoItemRepositoryTest.java`

**Test Cases**:

```java
@Test
public void testFindByCompletedOrderByDueDateAsc_WithActiveItemsShouldReturnSortedList()
// Given: Multiple active todos with different due dates
// When: findByCompletedOrderByDueDateAsc(false) is called
// Then: Return list sorted by due date ascending

@Test
public void testFindByCompletedOrderByDueDateAsc_WithEmptyResultShouldReturnEmptyList()
// Given: No active todos in database
// When: findByCompletedOrderByDueDateAsc(false) is called
// Then: Return empty list

@Test
public void testFindByCompletedOrderByCompletedDateDesc_WithArchivedItemsShouldReturnSortedList()
// Given: Multiple archived todos with different completed dates
// When: findByCompletedOrderByCompletedDateDesc(true) is called
// Then: Return list sorted by completed date descending

@Test
public void testFindByCompletedOrderByCompletedDateDesc_WithEmptyResultShouldReturnEmptyList()
// Given: No archived todos in database
// When: findByCompletedOrderByCompletedDateDesc(true) is called
// Then: Return empty list

@Test
public void testSave_WithValidEntityShouldPersist()
// Given: Valid TodoItem entity
// When: save(todoItem) is called
// Then: Entity is persisted and id is generated

@Test
public void testFindById_WithExistingIdShouldReturnEntity()
// Given: TodoItem exists in database
// When: findById(id) is called
// Then: Return Optional containing the entity

@Test
public void testFindById_WithNonExistingIdShouldReturnEmpty()
// Given: TodoItem does not exist
// When: findById(id) is called
// Then: Return empty Optional

@Test
public void testDeleteById_WithExistingIdShouldRemove()
// Given: TodoItem exists in database
// When: deleteById(id) is called
// Then: Entity is removed from database
```

**Setup**:
- Use `@DataJpaTest` for repository tests
- Use in-memory H2 database
- Clean database before each test with `@BeforeMethod`

### 2.4 Unit Tests - Service Layer

**File**: `TodoItemServiceTest.java`

**Test Cases**:

```java
// CREATE OPERATIONS
@Test
public void testCreateTodo_WithValidDataShouldReturnDTO()
// Given: Valid CreateTodoRequest
// When: createTodo(request) is called
// Then: TodoItemDTO is returned with generated id and urgency level

@Test(expectedExceptions = IllegalArgumentException.class)
public void testCreateTodo_WithNullTitleShouldThrowException()
// Given: CreateTodoRequest with null title
// When: createTodo(request) is called
// Then: IllegalArgumentException is thrown

@Test(expectedExceptions = IllegalArgumentException.class)
public void testCreateTodo_WithNullDueDateShouldThrowException()
// Given: CreateTodoRequest with null due date
// When: createTodo(request) is called
// Then: IllegalArgumentException is thrown

// READ OPERATIONS
@Test
public void testGetAllActiveTodos_WithMultipleItemsShouldReturnSortedList()
// Given: Multiple active todos with different due dates
// When: getAllActiveTodos() is called
// Then: Return list sorted by due date ascending with urgency levels

@Test
public void testGetAllActiveTodos_WithEmptyDatabaseShouldReturnEmptyList()
// Given: No todos in database
// When: getAllActiveTodos() is called
// Then: Return empty list

@Test
public void testGetAllArchivedTodos_WithMultipleItemsShouldReturnSortedList()
// Given: Multiple archived todos with different completed dates
// When: getAllArchivedTodos() is called
// Then: Return list sorted by completed date descending

@Test
public void testGetAllArchivedTodos_WithEmptyDatabaseShouldReturnEmptyList()
// Given: No archived todos in database
// When: getAllArchivedTodos() is called
// Then: Return empty list

@Test
public void testGetTodoById_WithExistingIdShouldReturnDTO()
// Given: TodoItem exists in database
// When: getTodoById(id) is called
// Then: Return TodoItemDTO with calculated fields

@Test(expectedExceptions = TodoItemNotFoundException.class)
public void testGetTodoById_WithNonExistingIdShouldThrowException()
// Given: TodoItem does not exist
// When: getTodoById(id) is called
// Then: TodoItemNotFoundException is thrown

// UPDATE OPERATIONS
@Test
public void testUpdateTodo_WithValidDataShouldReturnUpdatedDTO()
// Given: Existing TodoItem and valid UpdateTodoRequest
// When: updateTodo(id, request) is called
// Then: TodoItem is updated and DTO is returned

@Test(expectedExceptions = TodoItemNotFoundException.class)
public void testUpdateTodo_WithNonExistingIdShouldThrowException()
// Given: Non-existing id and UpdateTodoRequest
// When: updateTodo(id, request) is called
// Then: TodoItemNotFoundException is thrown

@Test
public void testUpdateTodo_ShouldRecalculateUrgencyLevel()
// Given: Existing TodoItem with due date changed
// When: updateTodo(id, request) is called
// Then: Urgency level is recalculated based on new due date

// DELETE OPERATIONS
@Test
public void testDeleteTodo_WithExistingIdShouldRemove()
// Given: TodoItem exists in database
// When: deleteTodo(id) is called
// Then: TodoItem is removed

@Test(expectedExceptions = TodoItemNotFoundException.class)
public void testDeleteTodo_WithNonExistingIdShouldThrowException()
// Given: Non-existing id
// When: deleteTodo(id) is called
// Then: TodoItemNotFoundException is thrown

// COMPLETION TOGGLE
@Test
public void testToggleCompletion_FromFalseToTrueShouldSetCompletedDate()
// Given: Active TodoItem (completed = false)
// When: toggleCompletion(id) is called
// Then: completed = true and completedDate is set to current time

@Test
public void testToggleCompletion_FromTrueToFalseShouldClearCompletedDate()
// Given: Completed TodoItem (completed = true)
// When: toggleCompletion(id) is called
// Then: completed = false and completedDate is null

@Test(expectedExceptions = TodoItemNotFoundException.class)
public void testToggleCompletion_WithNonExistingIdShouldThrowException()
// Given: Non-existing id
// When: toggleCompletion(id) is called
// Then: TodoItemNotFoundException is thrown

// BATCH DELETE OPERATIONS
@Test
public void testDeleteAllArchivedTodos_ShouldRemoveOnlyCompleted()
// Given: Mix of active and archived todos
// When: deleteAllArchivedTodos() is called
// Then: Only archived todos are deleted, active todos remain

@Test
public void testDeleteAllArchivedTodos_WithNoArchivedShouldNotFail()
// Given: No archived todos
// When: deleteAllArchivedTodos() is called
// Then: No exception thrown, operation completes successfully

@Test
public void testDeleteArchivedTodosByIds_WithValidIdsShouldRemoveSpecific()
// Given: Multiple archived todos
// When: deleteArchivedTodosByIds([id1, id2]) is called
// Then: Only specified archived todos are deleted

@Test
public void testDeleteArchivedTodosByIds_WithMixedActiveShouldIgnoreActive()
// Given: Mix of active and archived todos in id list
// When: deleteArchivedTodosByIds([activeId, archivedId]) is called
// Then: Only archived todo is deleted, active todo is ignored

// URGENCY CALCULATION
@Test
public void testCalculateUrgencyLevel_WithOverdueDateShouldReturnRed()
// Given: Due date is yesterday
// When: calculateUrgencyLevel(dueDate) is called
// Then: Return UrgencyLevel.RED

@Test
public void testCalculateUrgencyLevel_WithTodayShouldReturnAmber()
// Given: Due date is today
// When: calculateUrgencyLevel(dueDate) is called
// Then: Return UrgencyLevel.AMBER

@Test
public void testCalculateUrgencyLevel_WithTomorrowShouldReturnAmber()
// Given: Due date is tomorrow
// When: calculateUrgencyLevel(dueDate) is called
// Then: Return UrgencyLevel.AMBER

@Test
public void testCalculateUrgencyLevel_With2To5DaysShouldReturnYellow()
// Given: Due date is in 2-5 days
// When: calculateUrgencyLevel(dueDate) is called
// Then: Return UrgencyLevel.YELLOW

@Test
public void testCalculateUrgencyLevel_With6PlusDaysShouldReturnGreen()
// Given: Due date is 6+ days away
// When: calculateUrgencyLevel(dueDate) is called
// Then: Return UrgencyLevel.GREEN

@Test
public void testCalculateUrgencyLevel_AtMidnightBoundaryShouldBeConsistent()
// Given: Due date exactly at midnight boundary
// When: calculateUrgencyLevel(dueDate) is called
// Then: Return consistent urgency level based on ChronoUnit.DAYS calculation
```

**Mocking Strategy**:
- Mock `TodoItemRepository` using Mockito
- Test service logic in isolation
- Verify repository method calls with `verify()`

### 2.5 Integration Tests - Controller Layer

**File**: `TodoItemControllerTest.java`

**Test Cases**:

```java
// POST /api/todos
@Test
public void testCreateTodo_WithValidRequestShouldReturn201()
// Given: Valid CreateTodoRequest JSON
// When: POST /api/todos
// Then: 201 Created with TodoItemDTO in response body

@Test
public void testCreateTodo_WithInvalidTitleShouldReturn400()
// Given: CreateTodoRequest with blank title
// When: POST /api/todos
// Then: 400 Bad Request with validation error messages

@Test
public void testCreateTodo_WithNullDueDateShouldReturn400()
// Given: CreateTodoRequest with null due date
// When: POST /api/todos
// Then: 400 Bad Request with validation error

// GET /api/todos
@Test
public void testGetAllActiveTodos_ShouldReturn200WithList()
// Given: Multiple active todos in database
// When: GET /api/todos
// Then: 200 OK with JSON array of active todos

@Test
public void testGetAllActiveTodos_WithEmptyDatabaseShouldReturn200WithEmptyArray()
// Given: No todos in database
// When: GET /api/todos
// Then: 200 OK with empty JSON array []

// GET /api/todos/archived
@Test
public void testGetAllArchivedTodos_ShouldReturn200WithList()
// Given: Multiple archived todos in database
// When: GET /api/todos/archived
// Then: 200 OK with JSON array of archived todos

@Test
public void testGetAllArchivedTodos_WithEmptyDatabaseShouldReturn200WithEmptyArray()
// Given: No archived todos
// When: GET /api/todos/archived
// Then: 200 OK with empty JSON array []

// GET /api/todos/{id}
@Test
public void testGetTodoById_WithExistingIdShouldReturn200()
// Given: TodoItem with id=1 exists
// When: GET /api/todos/1
// Then: 200 OK with TodoItemDTO JSON

@Test
public void testGetTodoById_WithNonExistingIdShouldReturn404()
// Given: TodoItem with id=999 does not exist
// When: GET /api/todos/999
// Then: 404 Not Found with error message

// PUT /api/todos/{id}
@Test
public void testUpdateTodo_WithValidRequestShouldReturn200()
// Given: Existing todo and valid UpdateTodoRequest
// When: PUT /api/todos/1
// Then: 200 OK with updated TodoItemDTO

@Test
public void testUpdateTodo_WithNonExistingIdShouldReturn404()
// Given: Non-existing id and UpdateTodoRequest
// When: PUT /api/todos/999
// Then: 404 Not Found

@Test
public void testUpdateTodo_WithInvalidDataShouldReturn400()
// Given: Existing id and invalid UpdateTodoRequest
// When: PUT /api/todos/1
// Then: 400 Bad Request with validation errors

// PATCH /api/todos/{id}/complete
@Test
public void testToggleCompletion_WithExistingIdShouldReturn200()
// Given: Existing active todo
// When: PATCH /api/todos/1/complete
// Then: 200 OK with updated TodoItemDTO (completed=true)

@Test
public void testToggleCompletion_WithNonExistingIdShouldReturn404()
// Given: Non-existing id
// When: PATCH /api/todos/999/complete
// Then: 404 Not Found

// DELETE /api/todos/{id}
@Test
public void testDeleteTodo_WithExistingIdShouldReturn204()
// Given: Existing todo
// When: DELETE /api/todos/1
// Then: 204 No Content

@Test
public void testDeleteTodo_WithNonExistingIdShouldReturn404()
// Given: Non-existing id
// When: DELETE /api/todos/999
// Then: 404 Not Found

// DELETE /api/todos/archived
@Test
public void testDeleteAllArchivedShouldReturn204()
// Given: Multiple archived todos exist
// When: DELETE /api/todos/archived
// Then: 204 No Content and all archived deleted

@Test
public void testDeleteAllArchived_WithNoArchivedShouldReturn204()
// Given: No archived todos
// When: DELETE /api/todos/archived
// Then: 204 No Content

// DELETE /api/todos/archived/batch
@Test
public void testDeleteArchivedByIds_WithValidIdsShouldReturn204()
// Given: Valid list of archived todo ids
// When: DELETE /api/todos/archived/batch with [1, 2, 3]
// Then: 204 No Content and specified todos deleted

@Test
public void testDeleteArchivedByIds_WithEmptyListShouldReturn204()
// Given: Empty list of ids
// When: DELETE /api/todos/archived/batch with []
// Then: 204 No Content
```

**Testing Approach**:
- Use `@WebMvcTest(TodoItemController.class)` for focused controller tests
- Use `MockMvc` to simulate HTTP requests
- Mock `TodoItemService` to isolate controller logic
- Verify JSON serialization/deserialization
- Test HTTP status codes and response bodies

---

## 3. Frontend Testing Strategy

### 3.1 Test Framework & Tools

- **Testing Framework**: Jest 29.7.0
- **DOM Environment**: jsdom
- **Testing Library**: @testing-library/dom
- **Coverage Tool**: Jest built-in coverage

### 3.2 Coverage Requirements

| Component | Minimum Coverage | Target Coverage |
|-----------|------------------|-----------------|
| Overall | 70% | 80%+ |
| Utility Functions | 90% | 95%+ |
| API Client | 80% | 90%+ |
| UI Rendering | 70% | 80%+ |
| App Logic | 75% | 85%+ |

### 3.3 Unit Tests - Date Utilities

**File**: `dateUtils.test.js`

**Test Cases**:

```javascript
describe('calculateDaysUntilDue', () => {
    test('should return positive number for future date', () => {
        // Given: Due date is 10 days in future
        // When: calculateDaysUntilDue(futureDate)
        // Then: Return 10
    });
    
    test('should return negative number for past date', () => {
        // Given: Due date was 5 days ago
        // When: calculateDaysUntilDue(pastDate)
        // Then: Return -5
    });
    
    test('should return 0 for today', () => {
        // Given: Due date is today
        // When: calculateDaysUntilDue(today)
        // Then: Return 0
    });
    
    test('should handle leap year correctly', () => {
        // Given: Date range crossing leap year
        // When: calculateDaysUntilDue(date)
        // Then: Return correct day count
    });
});

describe('getUrgencyLevel', () => {
    test('should return RED for overdue (past date)', () => {
        // Given: Due date was yesterday
        // When: getUrgencyLevel(yesterday)
        // Then: Return 'RED'
    });
    
    test('should return AMBER for today', () => {
        // Given: Due date is today
        // When: getUrgencyLevel(today)
        // Then: Return 'AMBER'
    });
    
    test('should return AMBER for tomorrow', () => {
        // Given: Due date is tomorrow
        // When: getUrgencyLevel(tomorrow)
        // Then: Return 'AMBER'
    });
    
    test('should return YELLOW for 2-5 days away', () => {
        // Given: Due date is in 3 days
        // When: getUrgencyLevel(date)
        // Then: Return 'YELLOW'
    });
    
    test('should return GREEN for 6+ days away', () => {
        // Given: Due date is in 10 days
        // When: getUrgencyLevel(date)
        // Then: Return 'GREEN'
    });
    
    test('should handle boundary at 2 days (should be YELLOW)', () => {
        // Given: Due date is exactly 2 days away
        // When: getUrgencyLevel(date)
        // Then: Return 'YELLOW'
    });
    
    test('should handle boundary at 5 days (should be YELLOW)', () => {
        // Given: Due date is exactly 5 days away
        // When: getUrgencyLevel(date)
        // Then: Return 'YELLOW'
    });
    
    test('should handle boundary at 6 days (should be GREEN)', () => {
        // Given: Due date is exactly 6 days away
        // When: getUrgencyLevel(date)
        // Then: Return 'GREEN'
    });
});

describe('formatDate', () => {
    test('should format date in YYYY-MM-DD format', () => {
        // Given: Date object
        // When: formatDate(date)
        // Then: Return '2026-01-16'
    });
    
    test('should handle single-digit month and day', () => {
        // Given: Date with month=3, day=5
        // When: formatDate(date)
        // Then: Return '2026-03-05'
    });
});
```

### 3.4 Unit Tests - API Client

**File**: `api.test.js`

**Test Cases**:

```javascript
describe('fetchActiveTodos', () => {
    test('should call GET /api/todos and return data', async () => {
        // Given: Mock fetch returns successful response
        // When: fetchActiveTodos()
        // Then: Return parsed JSON data
    });
    
    test('should throw error on failed request', async () => {
        // Given: Mock fetch returns 500 error
        // When: fetchActiveTodos()
        // Then: Throw error with message
    });
});

describe('createTodo', () => {
    test('should call POST /api/todos with data', async () => {
        // Given: Valid todo data
        // When: createTodo(data)
        // Then: POST request with JSON body
    });
    
    test('should return created todo from response', async () => {
        // Given: Mock fetch returns 201 with created todo
        // When: createTodo(data)
        // Then: Return created todo object
    });
    
    test('should throw error on validation failure', async () => {
        // Given: Mock fetch returns 400
        // When: createTodo(invalidData)
        // Then: Throw error
    });
});

describe('updateTodo', () => {
    test('should call PUT /api/todos/{id} with data', async () => {
        // Given: Valid id and update data
        // When: updateTodo(id, data)
        // Then: PUT request to correct endpoint
    });
    
    test('should throw error for non-existing id', async () => {
        // Given: Mock fetch returns 404
        // When: updateTodo(999, data)
        // Then: Throw error
    });
});

describe('deleteTodo', () => {
    test('should call DELETE /api/todos/{id}', async () => {
        // Given: Valid id
        // When: deleteTodo(id)
        // Then: DELETE request to correct endpoint
    });
});

describe('toggleCompletion', () => {
    test('should call PATCH /api/todos/{id}/complete', async () => {
        // Given: Valid id
        // When: toggleCompletion(id)
        // Then: PATCH request to correct endpoint
    });
});
```

### 3.5 Unit Tests - UI Rendering

**File**: `ui.test.js`

**Test Cases**:

```javascript
describe('renderTodoItem', () => {
    test('should create todo item with correct structure', () => {
        // Given: Todo object
        // When: renderTodoItem(todo)
        // Then: Return DOM element with correct HTML structure
    });
    
    test('should apply urgency color class', () => {
        // Given: Todo with urgency level GREEN
        // When: renderTodoItem(todo)
        // Then: Element has 'urgency-green' class
    });
    
    test('should check checkbox for completed item', () => {
        // Given: Todo with completed=true
        // When: renderTodoItem(todo)
        // Then: Checkbox is checked
    });
    
    test('should escape HTML in title and description', () => {
        // Given: Todo with HTML in title ('<script>alert("xss")</script>')
        // When: renderTodoItem(todo)
        // Then: HTML is escaped (not executed)
    });
});

describe('applyUrgencyColor', () => {
    test('should add correct CSS class for each urgency level', () => {
        // Given: DOM element and urgency level
        // When: applyUrgencyColor(element, 'RED')
        // Then: Element has 'urgency-red' class
    });
});

describe('showError', () => {
    test('should display error toast message', () => {
        // Given: Error message string
        // When: showError('Failed to save')
        // Then: Toast appears in DOM with message
    });
    
    test('should auto-dismiss after timeout', () => {
        // Given: Error toast displayed
        // When: Wait 3 seconds
        // Then: Toast is removed from DOM
    });
});

describe('showSuccess', () => {
    test('should display success toast message', () => {
        // Given: Success message string
        // When: showSuccess('Todo created')
        // Then: Toast appears with success styling
    });
});
```

### 3.6 Integration Tests - App Logic

**File**: `app.test.js`

**Test Cases**:

```javascript
describe('Form submission', () => {
    test('should create todo and refresh list on valid submission', async () => {
        // Given: Valid form data
        // When: Form is submitted
        // Then: API is called and todo list is refreshed
    });
    
    test('should show error on empty title', async () => {
        // Given: Form with empty title
        // When: Form is submitted
        // Then: Error message is displayed
    });
    
    test('should clear form after successful submission', async () => {
        // Given: Valid form data
        // When: Form is submitted successfully
        // Then: Form fields are cleared
    });
});

describe('Delete confirmation', () => {
    test('should prompt confirmation before deleting', () => {
        // Given: Delete button clicked
        // When: User interaction
        // Then: Confirmation dialog appears
    });
    
    test('should delete on confirmation', async () => {
        // Given: User confirms deletion
        // When: Confirmation accepted
        // Then: API is called and item is removed
    });
    
    test('should not delete on cancellation', async () => {
        // Given: User cancels deletion
        // When: Confirmation cancelled
        // Then: API is not called, item remains
    });
});

describe('Completion toggle', () => {
    test('should toggle completion on checkbox click', async () => {
        // Given: Active todo
        // When: Checkbox is clicked
        // Then: API is called and todo moves to archive
    });
});

describe('Archive management', () => {
    test('should show archived todos on toggle', async () => {
        // Given: Archived todos exist
        // When: Toggle archive button clicked
        // Then: Archived section becomes visible
    });
    
    test('should delete selected archived items', async () => {
        // Given: Multiple archived items selected
        // When: Delete selected button clicked
        // Then: API is called with selected ids
    });
    
    test('should clear all archived on confirmation', async () => {
        // Given: Clear all button clicked
        // When: User confirms
        // Then: API is called to delete all archived
    });
});
```

---

## 4. Manual Testing Checklist

### 4.1 Functional Testing

**Create Todo**:
- [ ] Can create todo with title, description, due date
- [ ] Cannot create todo with empty title
- [ ] Cannot create todo with empty due date
- [ ] Form is cleared after successful creation
- [ ] Success message is displayed

**View Todos**:
- [ ] Active todos are displayed in due date order
- [ ] Archived todos are hidden by default
- [ ] Can toggle archive visibility
- [ ] Urgency colors are displayed correctly (GREEN, YELLOW, AMBER, RED)
- [ ] Empty state messages appear when appropriate

**Edit Todo**:
- [ ] Can edit title, description, due date
- [ ] Urgency level updates after date change
- [ ] Cannot save with empty title
- [ ] Success message after edit

**Delete Todo**:
- [ ] Confirmation prompt appears before deletion
- [ ] Todo is removed after confirmation
- [ ] No deletion on cancellation
- [ ] Success message after deletion

**Complete/Uncomplete Todo**:
- [ ] Checkbox toggles completion status
- [ ] Completed todo moves to archive
- [ ] Uncompleted todo moves back to active
- [ ] Completed date is set/cleared appropriately

**Archive Management**:
- [ ] Can select multiple archived items
- [ ] Delete selected button shows count
- [ ] Confirmation appears before batch delete
- [ ] Clear all archive prompts strong confirmation
- [ ] Archived items are grayed out

### 4.2 Non-Functional Testing

**Responsive Design**:
- [ ] Works on desktop (1920x1080)
- [ ] Works on tablet (768x1024)
- [ ] Works on mobile (375x667)
- [ ] Touch targets are 44x44px minimum
- [ ] Text is readable at all sizes

**Accessibility**:
- [ ] Can navigate entire app with keyboard only
- [ ] Tab order is logical
- [ ] Focus indicators are visible
- [ ] Screen reader announces changes
- [ ] Color contrast meets WCAG AA
- [ ] Alternative text for urgency levels (not just color)

**Performance**:
- [ ] Page loads in < 2 seconds
- [ ] CRUD operations respond in < 200ms
- [ ] Smooth scrolling with 100+ todos
- [ ] No memory leaks after prolonged use

**Error Handling**:
- [ ] Offline state is detected
- [ ] Network errors show user-friendly messages
- [ ] Invalid data shows validation errors
- [ ] 404 errors are handled gracefully
- [ ] 500 errors are handled gracefully

---

## 5. Test Execution Strategy

### 5.1 Backend Test Execution

**Commands**:
```bash
# Compile tests
mvn test-compile

# Run specific test class
mvn test -Dtest=TodoItemServiceTest

# Run all unit tests
mvn test

# Run all tests + integration tests
mvn verify

# Generate coverage report
mvn verify jacoco:report

# View coverage report
# Open: target/site/jacoco/index.html
```

**Expected Results**:
- All tests pass (100%)
- Coverage ≥80% overall
- Coverage ≥90% for service/controller layers

### 5.2 Frontend Test Execution

**Setup**:
```bash
cd src/test/resources/static
npm install
```

**Commands**:
```bash
# Run all tests
npm test

# Run tests in watch mode
npm run test:watch

# Generate coverage report
npm run test:coverage

# View coverage report
# Open: coverage/index.html
```

**Expected Results**:
- All tests pass (100%)
- Coverage ≥70% overall
- No console errors or warnings

### 5.3 Comprehensive Verification

**Full Test Suite** (Backend + Frontend):
```bash
# Backend
mvn clean verify jacoco:report

# Frontend (in separate terminal)
cd src/test/resources/static
npm test -- --coverage
```

**Quality Gate** (Must meet before marking phase complete):
- ✅ All backend tests pass (0 failures)
- ✅ All frontend tests pass (0 failures)
- ✅ Backend coverage ≥80%
- ✅ Frontend coverage ≥70%
- ✅ No high-severity code quality issues
- ✅ All files committed to version control

---

## 6. Test Data Management

### 6.1 Test Data Strategy

**Backend**:
- Use `@BeforeMethod` to set up fresh test data
- Use builder pattern for creating test entities
- Define test data constants (e.g., TEST_TITLE, TEST_DUE_DATE)
- Clean database after each test

**Frontend**:
- Mock API responses with realistic data
- Use fixture files for complex test data
- Define test data factories

### 6.2 Test Data Examples

**Java Test Data**:
```java
public class TestDataBuilder {
    public static TodoItem createTestTodoItem() {
        TodoItem item = new TodoItem();
        item.setTitle("Test Todo");
        item.setDescription("Test Description");
        item.setDueDate(LocalDate.now().plusDays(3));
        item.setCompleted(false);
        return item;
    }
    
    public static CreateTodoRequest createValidRequest() {
        CreateTodoRequest request = new CreateTodoRequest();
        request.setTitle("New Todo");
        request.setDescription("Description");
        request.setDueDate(LocalDate.now().plusDays(5));
        return request;
    }
}
```

**JavaScript Test Data**:
```javascript
export const mockTodoItem = {
    id: 1,
    title: 'Test Todo',
    description: 'Test Description',
    dueDate: '2026-01-20',
    completed: false,
    completedDate: null,
    urgencyLevel: 'YELLOW',
    daysUntilDue: 4,
    createdDate: '2026-01-16T10:00:00',
    updatedDate: '2026-01-16T10:00:00'
};

export const mockArchivedTodoItem = {
    ...mockTodoItem,
    id: 2,
    completed: true,
    completedDate: '2026-01-15T14:30:00'
};
```

---

## 7. Continuous Testing

### 7.1 Pre-Commit Checks

Before committing code:
1. Run all unit tests: `mvn test`
2. Verify no compilation errors
3. Format code according to standards
4. Review coverage report

### 7.2 Pre-Push Checks

Before pushing to repository:
1. Run comprehensive verification: `mvn clean verify jacoco:report`
2. Run frontend tests: `npm test`
3. Verify coverage thresholds met
4. Check for regressions

### 7.3 CI/CD Integration (Future)

**Recommended Pipeline**:
```yaml
build:
  - mvn clean compile
  
test:
  - mvn test
  - npm test
  
coverage:
  - mvn jacoco:report
  - npm run test:coverage
  - Verify coverage ≥80% backend, ≥70% frontend
  
package:
  - mvn package
  
deploy:
  - Deploy to environment
```

---

**Document Status**: Complete and Ready for Implementation  
**Last Updated**: 2026-01-16

