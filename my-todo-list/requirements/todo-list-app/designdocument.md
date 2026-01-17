# Todo List Application - Design Document

**Version**: 1.0  
**Date**: 2026-01-16  
**Status**: Active

---

## 1. Architecture Overview

### 1.1 System Architecture

**Architecture Pattern**: Layered Architecture (3-tier)

```
┌─────────────────────────────────────────┐
│         Frontend (Presentation)         │
│   HTML5 + CSS3 + Vanilla JavaScript     │
│   (Static files served by Spring Boot)  │
└──────────────┬──────────────────────────┘
               │ REST API (JSON)
               │ HTTP/HTTPS
┌──────────────▼──────────────────────────┐
│         Backend (Spring Boot)            │
│  ┌──────────────────────────────────┐   │
│  │   Controller Layer (REST API)    │   │
│  └───────────┬──────────────────────┘   │
│              │                           │
│  ┌───────────▼──────────────────────┐   │
│  │      Service Layer (Business)    │   │
│  └───────────┬──────────────────────┘   │
│              │                           │
│  ┌───────────▼──────────────────────┐   │
│  │   Repository Layer (Data Access) │   │
│  └───────────┬──────────────────────┘   │
└──────────────┼──────────────────────────┘
               │ JDBC
┌──────────────▼──────────────────────────┐
│      SQLite Database (Persistence)       │
│            (todolist.db file)            │
└──────────────────────────────────────────┘
```

### 1.2 Technology Stack

**Backend**:
- Java 17
- Spring Boot 3.2.x
- Spring Data JPA
- Hibernate (with community dialects for SQLite)
- SQLite JDBC Driver
- TestNG (Testing)

**Frontend**:
- HTML5
- CSS3 (with responsive design)
- Vanilla JavaScript ES6+ (no frameworks)
- Jest (Testing)

**Database**:
- SQLite 3.x

**Build & Package**:
- Maven 3.9+

---

## 2. Database Design

### 2.1 Entity Relationship Diagram

```
┌─────────────────────────────────────────┐
│             TodoItem                     │
├─────────────────────────────────────────┤
│ PK  id               BIGINT             │
│     title            VARCHAR(255)        │
│     description      TEXT                │
│     due_date         DATE                │
│     completed        BOOLEAN             │
│     completed_date   TIMESTAMP           │
│     created_date     TIMESTAMP           │
│     updated_date     TIMESTAMP           │
└─────────────────────────────────────────┘

Indexes:
- PRIMARY KEY: id
- INDEX: due_date (for sorting active items)
- INDEX: completed (for filtering active vs archived)
```

### 2.2 Table Schema

**Table: todo_item**

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Unique identifier |
| title | VARCHAR(255) | NOT NULL | Todo item title |
| description | TEXT | NULL | Detailed description |
| due_date | DATE | NOT NULL | Due date for the task |
| completed | BOOLEAN | NOT NULL, DEFAULT FALSE | Completion status |
| completed_date | TIMESTAMP | NULL | When item was marked complete |
| created_date | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Creation timestamp |
| updated_date | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | Last update timestamp |

**DDL (Created automatically by Hibernate)**:
```sql
CREATE TABLE todo_item (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    completed BOOLEAN DEFAULT 0 NOT NULL,
    completed_date TIMESTAMP,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX idx_due_date ON todo_item(due_date);
CREATE INDEX idx_completed ON todo_item(completed);
```

---

## 3. Backend Design

### 3.1 Package Structure

```
io.github.vkvish19/
├── TodoListApplication.java          (Main Spring Boot app)
├── config/
│   └── WebConfig.java                (Web MVC configuration if needed)
├── entity/
│   └── TodoItem.java                 (JPA Entity)
├── repository/
│   └── TodoItemRepository.java       (Spring Data JPA Repository)
├── service/
│   ├── TodoItemService.java          (Service Interface)
│   └── impl/
│       └── TodoItemServiceImpl.java  (Service Implementation)
├── controller/
│   └── TodoItemController.java       (REST Controller)
├── dto/
│   ├── TodoItemDTO.java              (Response DTO)
│   ├── CreateTodoRequest.java        (Create Request DTO)
│   └── UpdateTodoRequest.java        (Update Request DTO)
├── enums/
│   └── UrgencyLevel.java             (Urgency level enumeration)
└── exception/
    ├── TodoItemNotFoundException.java (Custom exception)
    └── GlobalExceptionHandler.java    (Global exception handler)
```

### 3.2 Entity Design

**TodoItem.java**:
```java
package io.github.vkvish19.entity;

@Entity
@Table(name = "todo_item")
public class TodoItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 255)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    
    @Column(nullable = false)
    private Boolean completed = false;
    
    @Column(name = "completed_date")
    private LocalDateTime completedDate;
    
    @Column(name = "created_date", nullable = false, updatable = false)
    private LocalDateTime createdDate;
    
    @Column(name = "updated_date", nullable = false)
    private LocalDateTime updatedDate;
    
    @PrePersist
    protected void onCreate() {
        createdDate = LocalDateTime.now();
        updatedDate = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedDate = LocalDateTime.now();
    }
    
    // Getters, setters, constructors
}
```

### 3.3 Repository Design

**TodoItemRepository.java**:
```java
package io.github.vkvish19.repository;

public interface TodoItemRepository extends JpaRepository<TodoItem, Long> {
    List<TodoItem> findByCompletedOrderByDueDateAsc(Boolean completed);
    List<TodoItem> findByCompletedOrderByCompletedDateDesc(Boolean completed);
}
```

### 3.4 Service Layer Design

**TodoItemService.java** (Interface):
```java
package io.github.vkvish19.service;

public interface TodoItemService {
    TodoItemDTO createTodo(CreateTodoRequest request);
    List<TodoItemDTO> getAllActiveTodos();
    List<TodoItemDTO> getAllArchivedTodos();
    TodoItemDTO getTodoById(Long id);
    TodoItemDTO updateTodo(Long id, UpdateTodoRequest request);
    void deleteTodo(Long id);
    TodoItemDTO toggleCompletion(Long id);
    void deleteAllArchivedTodos();
    void deleteArchivedTodosByIds(List<Long> ids);
    UrgencyLevel calculateUrgencyLevel(LocalDate dueDate);
}
```

**Urgency Calculation Logic**:
```java
public UrgencyLevel calculateUrgencyLevel(LocalDate dueDate) {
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
```

### 3.5 DTO Design

**TodoItemDTO.java** (Response):
```java
package io.github.vkvish19.dto;

public class TodoItemDTO {
    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private Boolean completed;
    private LocalDateTime completedDate;
    private UrgencyLevel urgencyLevel;  // Calculated field
    private Long daysUntilDue;          // Calculated field
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    
    // Getters, setters, constructors
}
```

**CreateTodoRequest.java**:
```java
package io.github.vkvish19.dto;

public class CreateTodoRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;
    
    @NotNull(message = "Due date is required")
    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;
    
    // Getters, setters, constructors
}
```

**UpdateTodoRequest.java**:
```java
package io.github.vkvish19.dto;

public class UpdateTodoRequest {
    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;
    
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;
    
    @NotNull(message = "Due date is required")
    private LocalDate dueDate;
    
    // Getters, setters, constructors
}
```

### 3.6 Controller Design

**TodoItemController.java**:
```java
package io.github.vkvish19.controller;

@RestController
@RequestMapping("/api/todos")
public class TodoItemController {
    
    private final TodoItemService todoItemService;
    
    // POST /api/todos - Create new todo
    @PostMapping
    public ResponseEntity<TodoItemDTO> createTodo(@Valid @RequestBody CreateTodoRequest request) {
        TodoItemDTO created = todoItemService.createTodo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    // GET /api/todos - Get all active todos
    @GetMapping
    public ResponseEntity<List<TodoItemDTO>> getAllActiveTodos() {
        List<TodoItemDTO> todos = todoItemService.getAllActiveTodos();
        return ResponseEntity.ok(todos);
    }
    
    // GET /api/todos/archived - Get all archived todos
    @GetMapping("/archived")
    public ResponseEntity<List<TodoItemDTO>> getAllArchivedTodos() {
        List<TodoItemDTO> todos = todoItemService.getAllArchivedTodos();
        return ResponseEntity.ok(todos);
    }
    
    // GET /api/todos/{id} - Get single todo
    @GetMapping("/{id}")
    public ResponseEntity<TodoItemDTO> getTodoById(@PathVariable Long id) {
        TodoItemDTO todo = todoItemService.getTodoById(id);
        return ResponseEntity.ok(todo);
    }
    
    // PUT /api/todos/{id} - Update todo
    @PutMapping("/{id}")
    public ResponseEntity<TodoItemDTO> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTodoRequest request) {
        TodoItemDTO updated = todoItemService.updateTodo(id, request);
        return ResponseEntity.ok(updated);
    }
    
    // PATCH /api/todos/{id}/complete - Toggle completion
    @PatchMapping("/{id}/complete")
    public ResponseEntity<TodoItemDTO> toggleCompletion(@PathVariable Long id) {
        TodoItemDTO updated = todoItemService.toggleCompletion(id);
        return ResponseEntity.ok(updated);
    }
    
    // DELETE /api/todos/{id} - Delete single todo
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoItemService.deleteTodo(id);
        return ResponseEntity.noContent().build();
    }
    
    // DELETE /api/todos/archived - Delete all archived
    @DeleteMapping("/archived")
    public ResponseEntity<Void> deleteAllArchived() {
        todoItemService.deleteAllArchivedTodos();
        return ResponseEntity.noContent().build();
    }
    
    // DELETE /api/todos/archived/batch - Delete selected archived
    @DeleteMapping("/archived/batch")
    public ResponseEntity<Void> deleteArchivedByIds(@RequestBody List<Long> ids) {
        todoItemService.deleteArchivedTodosByIds(ids);
        return ResponseEntity.noContent().build();
    }
}
```

### 3.7 Exception Handling

**TodoItemNotFoundException.java**:
```java
package io.github.vkvish19.exception;

public class TodoItemNotFoundException extends RuntimeException {
    public TodoItemNotFoundException(Long id) {
        super("Todo item not found with id: " + id);
    }
}
```

**GlobalExceptionHandler.java**:
```java
package io.github.vkvish19.exception;

@ControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(TodoItemNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(TodoItemNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(404, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(FieldError::getDefaultMessage)
            .collect(Collectors.toList());
        ErrorResponse error = new ErrorResponse(400, "Validation failed", errors);
        return ResponseEntity.badRequest().body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericError(Exception ex) {
        ErrorResponse error = new ErrorResponse(500, "Internal server error");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

---

## 4. API Contract

### 4.1 Base URL

```
http://localhost:8080/api/todos
```

### 4.2 Endpoints

| Method | Endpoint | Description | Request Body | Response Code |
|--------|----------|-------------|--------------|---------------|
| POST | /api/todos | Create new todo | CreateTodoRequest | 201 Created |
| GET | /api/todos | Get all active todos | - | 200 OK |
| GET | /api/todos/archived | Get all archived todos | - | 200 OK |
| GET | /api/todos/{id} | Get single todo | - | 200 OK / 404 Not Found |
| PUT | /api/todos/{id} | Update todo | UpdateTodoRequest | 200 OK / 404 Not Found |
| PATCH | /api/todos/{id}/complete | Toggle completion | - | 200 OK / 404 Not Found |
| DELETE | /api/todos/{id} | Delete single todo | - | 204 No Content / 404 Not Found |
| DELETE | /api/todos/archived | Delete all archived | - | 204 No Content |
| DELETE | /api/todos/archived/batch | Delete selected archived | List<Long> | 204 No Content |

### 4.3 Request/Response Examples

**POST /api/todos - Create Todo**

Request:
```json
{
  "title": "Complete project documentation",
  "description": "Write comprehensive docs for the API",
  "dueDate": "2026-01-25"
}
```

Response (201 Created):
```json
{
  "id": 1,
  "title": "Complete project documentation",
  "description": "Write comprehensive docs for the API",
  "dueDate": "2026-01-25",
  "completed": false,
  "completedDate": null,
  "urgencyLevel": "YELLOW",
  "daysUntilDue": 9,
  "createdDate": "2026-01-16T10:30:00",
  "updatedDate": "2026-01-16T10:30:00"
}
```

**GET /api/todos - Get Active Todos**

Response (200 OK):
```json
[
  {
    "id": 1,
    "title": "Complete project documentation",
    "description": "Write comprehensive docs for the API",
    "dueDate": "2026-01-25",
    "completed": false,
    "completedDate": null,
    "urgencyLevel": "YELLOW",
    "daysUntilDue": 9,
    "createdDate": "2026-01-16T10:30:00",
    "updatedDate": "2026-01-16T10:30:00"
  }
]
```

**Error Response (404 Not Found)**:
```json
{
  "status": 404,
  "message": "Todo item not found with id: 999",
  "timestamp": "2026-01-16T10:30:00"
}
```

---

## 5. Frontend Design

### 5.1 File Structure

```
src/main/resources/static/
├── index.html                  (Main HTML page)
├── css/
│   ├── styles.css              (Main styles)
│   └── responsive.css          (Responsive breakpoints)
└── js/
    ├── app.js                  (Main application logic)
    ├── api.js                  (API client)
    ├── ui.js                   (DOM manipulation & rendering)
    ├── dateUtils.js            (Date calculations)
    └── constants.js            (Constants & configuration)
```

### 5.2 HTML Structure

**index.html**:
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Todo List</title>
    <link rel="stylesheet" href="css/styles.css">
    <link rel="stylesheet" href="css/responsive.css">
</head>
<body>
    <header>
        <h1>My Todo List</h1>
    </header>
    
    <main>
        <!-- Create Todo Form -->
        <section id="create-section">
            <h2>Add New Todo</h2>
            <form id="create-todo-form">
                <input type="text" id="title" placeholder="Title" required maxlength="255">
                <textarea id="description" placeholder="Description" maxlength="5000"></textarea>
                <input type="date" id="due-date" required>
                <button type="submit">Add Todo</button>
            </form>
        </section>
        
        <!-- Active Todos -->
        <section id="active-section">
            <h2>Active Tasks</h2>
            <div id="active-todos-container"></div>
        </section>
        
        <!-- Archive Section -->
        <section id="archive-section" class="hidden">
            <h2>Archived Tasks</h2>
            <button id="toggle-archive">Show Archive</button>
            <div id="archived-todos-container"></div>
            <div id="archive-actions">
                <button id="delete-selected-archived">Delete Selected</button>
                <button id="clear-all-archived">Clear All</button>
            </div>
        </section>
    </main>
    
    <div id="toast-container"></div>
    
    <script type="module" src="js/app.js"></script>
</body>
</html>
```

### 5.3 CSS Design

**Color Scheme (Urgency Levels)**:
```css
/* Urgency Colors */
.urgency-green {
    border-left: 5px solid #28a745;  /* Green - 6+ days */
}

.urgency-yellow {
    border-left: 5px solid #ffc107;  /* Yellow - 2-5 days */
}

.urgency-amber {
    border-left: 5px solid #ff9800;  /* Amber - 0-1 days */
}

.urgency-red {
    border-left: 5px solid #dc3545;  /* Red - Overdue */
}

/* Archive Styling */
.archived {
    opacity: 0.6;
    background-color: #f8f9fa;
}
```

### 5.4 JavaScript Architecture

**Module Pattern**:
- Each JavaScript file is an ES6 module
- Clear separation of concerns
- No global namespace pollution

**api.js** (API Client):
```javascript
const BASE_URL = '/api/todos';

export async function fetchActiveTodos() {
    const response = await fetch(BASE_URL);
    if (!response.ok) throw new Error('Failed to fetch active todos');
    return await response.json();
}

export async function createTodo(data) {
    const response = await fetch(BASE_URL, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(data)
    });
    if (!response.ok) throw new Error('Failed to create todo');
    return await response.json();
}

// ... other API methods
```

**dateUtils.js** (Date Utilities):
```javascript
export function calculateDaysUntilDue(dueDate) {
    const today = new Date();
    const due = new Date(dueDate);
    const diffTime = due - today;
    return Math.ceil(diffTime / (1000 * 60 * 60 * 24));
}

export function getUrgencyLevel(dueDate) {
    const days = calculateDaysUntilDue(dueDate);
    if (days < 0) return 'RED';
    if (days <= 1) return 'AMBER';
    if (days <= 5) return 'YELLOW';
    return 'GREEN';
}
```

**ui.js** (UI Rendering):
```javascript
export function renderTodoItem(todo) {
    const item = document.createElement('div');
    item.className = `todo-item urgency-${todo.urgencyLevel.toLowerCase()}`;
    item.innerHTML = `
        <input type="checkbox" ${todo.completed ? 'checked' : ''}>
        <div class="todo-content">
            <h3>${escapeHtml(todo.title)}</h3>
            <p>${escapeHtml(todo.description)}</p>
            <span class="due-date">Due: ${formatDate(todo.dueDate)}</span>
        </div>
        <div class="todo-actions">
            <button class="edit-btn" data-id="${todo.id}">Edit</button>
            <button class="delete-btn" data-id="${todo.id}">Delete</button>
        </div>
    `;
    return item;
}
```

---

## 6. Configuration

### 6.1 application.properties

```properties
# Application
spring.application.name=todo-list-app
server.port=8080

# SQLite Database
spring.datasource.url=jdbc:sqlite:todolist.db
spring.datasource.driver-class-name=org.sqlite.JDBC
spring.datasource.username=
spring.datasource.password=

# JPA/Hibernate
spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Static Resources
spring.web.resources.static-locations=classpath:/static/
spring.mvc.static-path-pattern=/**

# Logging
logging.level.io.github.vkvish19=DEBUG
logging.level.org.springframework.web=INFO
logging.level.org.hibernate.SQL=DEBUG
```

---

## 7. Design Decisions

### 7.1 Why Layered Architecture?
- Clear separation of concerns
- Easier to test each layer independently
- Scalable and maintainable
- Standard pattern for Spring Boot applications

### 7.2 Why SQLite?
- Lightweight, no separate server needed
- Perfect for single-user applications
- File-based, easy backup
- Zero configuration

### 7.3 Why Vanilla JavaScript?
- No build step complexity
- Fast load times
- No framework dependencies
- Sufficient for application complexity

### 7.4 Why Backend Calculates Urgency?
- Single source of truth
- Consistency across clients
- Handles timezone issues properly
- Easier to test

### 7.5 Why Separate DTOs from Entities?
- Decouples API contract from database schema
- Allows calculated fields (urgencyLevel, daysUntilDue)
- Better validation control
- API versioning flexibility

---

## 8. Non-Functional Requirements

### 8.1 Performance
- Response time: < 200ms for CRUD operations
- Page load time: < 2 seconds
- Support up to 10,000 todo items without pagination

### 8.2 Security
- Input validation on all user inputs
- XSS prevention through HTML escaping
- SQL injection prevention through JPA (parameterized queries)
- No authentication required (single-user local application)

### 8.3 Accessibility
- WCAG 2.1 AA compliance
- Keyboard navigation support
- Screen reader compatibility
- Color contrast minimum 4.5:1

### 8.4 Browser Compatibility
- Chrome 90+
- Firefox 88+
- Edge 90+
- Safari 14+

---

**Document Status**: Complete and Ready for Implementation  
**Last Updated**: 2026-01-16

