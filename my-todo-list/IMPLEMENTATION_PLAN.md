# To-Do List Web Application - Implementation Plan

**Date**: January 16, 2026  
**Technology Stack**: Java 17, Spring Boot, SQLite, Spring Data JPA, Vanilla JavaScript, HTML/CSS, TestNG, Jest

---

## 1. Technology Stack Overview

### Backend
- **Framework**: Spring Boot 3.x
- **Language**: Java 17
- **Database**: SQLite with JDBC driver
- **ORM**: Spring Data JPA with Hibernate
- **Testing**: TestNG
- **Build Tool**: Maven

### Frontend
- **Languages**: Vanilla JavaScript (ES6+), HTML5, CSS3
- **Testing**: Jest
- **No frameworks**: Pure JavaScript for simplicity

### API
- **Protocol**: REST API
- **Format**: JSON
- **HTTP Methods**: GET, POST, PUT, PATCH, DELETE

---

## 2. Project Structure

```
my-todo-list/
├── pom.xml
├── IMPLEMENTATION_PLAN.md
├── requirements/
│   └── todo-list-app/
│       └── requirements.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── io/
│   │   │       └── github/
│   │   │           └── vkvish19/
│   │   │               ├── TodoListApplication.java (Main Spring Boot App)
│   │   │               ├── config/
│   │   │               │   └── WebConfig.java
│   │   │               ├── entity/
│   │   │               │   └── TodoItem.java
│   │   │               ├── repository/
│   │   │               │   └── TodoItemRepository.java
│   │   │               ├── service/
│   │   │               │   ├── TodoItemService.java
│   │   │               │   └── impl/
│   │   │               │       └── TodoItemServiceImpl.java
│   │   │               ├── controller/
│   │   │               │   └── TodoItemController.java
│   │   │               ├── dto/
│   │   │               │   ├── TodoItemDTO.java
│   │   │               │   ├── CreateTodoRequest.java
│   │   │               │   └── UpdateTodoRequest.java
│   │   │               ├── enums/
│   │   │               │   └── UrgencyLevel.java
│   │   │               └── exception/
│   │   │                   ├── TodoItemNotFoundException.java
│   │   │                   └── GlobalExceptionHandler.java
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── application-dev.properties
│   │       └── static/
│   │           ├── index.html
│   │           ├── css/
│   │           │   ├── styles.css
│   │           │   └── responsive.css
│   │           └── js/
│   │               ├── app.js (Main application logic)
│   │               ├── api.js (API client)
│   │               ├── ui.js (DOM manipulation)
│   │               ├── dateUtils.js (Date calculations)
│   │               └── constants.js (Constants & config)
│   └── test/
│       ├── java/
│       │   └── io/
│       │       └── github/
│       │           └── vkvish19/
│       │               ├── service/
│       │               │   └── TodoItemServiceTest.java
│       │               ├── controller/
│       │               │   └── TodoItemControllerTest.java
│       │               └── repository/
│       │                   └── TodoItemRepositoryTest.java
│       └── resources/
│           └── static/
│               ├── package.json (Jest config)
│               ├── jest.config.js
│               └── __tests__/
│                   ├── app.test.js
│                   ├── api.test.js
│                   ├── ui.test.js
│                   └── dateUtils.test.js
```

---

## 3. Database Schema

### TodoItem Table
```sql
CREATE TABLE todo_item (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    due_date DATE NOT NULL,
    completed BOOLEAN DEFAULT FALSE,
    completed_date TIMESTAMP,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_due_date ON todo_item(due_date);
CREATE INDEX idx_completed ON todo_item(completed);
```

### Entity Design (JPA)
```java
@Entity
@Table(name = "todo_item")
public class TodoItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    
    @Column(nullable = false)
    private Boolean completed = false;
    
    @Column(name = "completed_date")
    private LocalDateTime completedDate;
    
    @Column(name = "created_date", updatable = false)
    private LocalDateTime createdDate;
    
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
    
    // Getters, setters, constructors
}
```

---

## 4. REST API Endpoints

### Base URL: `/api/todos`

| Method | Endpoint | Description | Request Body | Response |
|--------|----------|-------------|--------------|----------|
| GET | `/api/todos` | Get all active (non-completed) todos | - | `List<TodoItemDTO>` |
| GET | `/api/todos/archived` | Get all archived (completed) todos | - | `List<TodoItemDTO>` |
| GET | `/api/todos/{id}` | Get single todo by ID | - | `TodoItemDTO` |
| POST | `/api/todos` | Create new todo | `CreateTodoRequest` | `TodoItemDTO` |
| PUT | `/api/todos/{id}` | Update existing todo | `UpdateTodoRequest` | `TodoItemDTO` |
| PATCH | `/api/todos/{id}/complete` | Toggle completion status | - | `TodoItemDTO` |
| DELETE | `/api/todos/{id}` | Delete single todo | - | `204 No Content` |
| DELETE | `/api/todos/archived` | Delete all archived todos | - | `204 No Content` |
| DELETE | `/api/todos/archived/batch` | Delete selected archived todos | `List<Long>` (IDs) | `204 No Content` |

### Request/Response Examples

#### CreateTodoRequest
```json
{
  "title": "Complete project documentation",
  "description": "Write comprehensive docs for the API",
  "dueDate": "2026-01-25"
}
```

#### TodoItemDTO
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

### Urgency Levels
```java
public enum UrgencyLevel {
    GREEN,   // 6+ days away
    YELLOW,  // 2-5 days away
    AMBER,   // 0-1 days away (today or tomorrow)
    RED      // Overdue (past due date)
}
```

---

## 5. Implementation Phases

### Phase 1: Core MVP (Backend Foundation + Basic Frontend)
**Goal**: Create a working prototype with create, view, delete functionality

#### Step 1.1: Setup Dependencies (pom.xml)
- Add Spring Boot starter parent (3.2.x)
- Add spring-boot-starter-web
- Add spring-boot-starter-data-jpa
- Add SQLite JDBC driver (org.xerial:sqlite-jdbc)
- Add hibernate-community-dialects for SQLite support
- Add TestNG for testing
- Configure maven-surefire-plugin

#### Step 1.2: Configure Application
- Create `application.properties`:
  - Database URL: `jdbc:sqlite:todolist.db`
  - JPA/Hibernate settings
  - Server port (default 8080)
  - Static resource locations

#### Step 1.3: Create Entity Layer
- Create `TodoItem` entity with JPA annotations
- Add validation annotations (@NotNull, @NotBlank)
- Add @PrePersist and @PreUpdate for timestamps

#### Step 1.4: Create Repository Layer
- Create `TodoItemRepository` interface extending `JpaRepository`
- Add custom query methods:
  - `findByCompletedOrderByDueDateAsc(Boolean completed)`
  - `findByCompletedOrderByCompletedDateDesc(Boolean completed)`

#### Step 1.5: Create Service Layer
- Create `TodoItemService` interface
- Create `TodoItemServiceImpl` with business logic:
  - CRUD operations
  - Urgency level calculation method
  - Sort by due date logic
- Add @Transactional annotations

#### Step 1.6: Create Controller Layer
- Create `TodoItemController` with REST endpoints
- Implement endpoints: POST, GET, DELETE
- Add request validation
- Return appropriate HTTP status codes

#### Step 1.7: Create DTOs and Mappers
- Create `TodoItemDTO` with urgency level and days until due
- Create `CreateTodoRequest` and `UpdateTodoRequest`
- Create mapper methods to convert Entity ↔ DTO

#### Step 1.8: Exception Handling
- Create `TodoItemNotFoundException`
- Create `GlobalExceptionHandler` with @ControllerAdvice
- Return proper error responses

#### Step 1.9: Update Main Application Class
- Replace `App.java` with `TodoListApplication.java`
- Add @SpringBootApplication annotation
- Add main method with SpringApplication.run()

#### Step 1.10: Basic Frontend HTML Structure
- Create `index.html` with:
  - Header with app title
  - Create todo form (title, description, due date)
  - Active todos section (empty div for rendering)
  - Archive section (collapsible/hidden by default)

#### Step 1.11: CSS Styling
- Create `styles.css` with:
  - Urgency color classes (green, yellow, amber, red)
  - Layout styles
  - Form styles
  - Card/list item styles
  - Archive grayed-out styles

#### Step 1.12: Frontend JavaScript API Client
- Create `api.js` with fetch-based functions:
  - `fetchActiveTodos()`
  - `fetchArchivedTodos()`
  - `createTodo(data)`
  - `deleteTodo(id)`
  - Error handling wrapper

#### Step 1.13: Date Utilities
- Create `dateUtils.js` with:
  - `calculateDaysUntilDue(dueDate)`
  - `getUrgencyLevel(dueDate)`
  - `formatDate(date)` helper

#### Step 1.14: UI Rendering Logic
- Create `ui.js` with:
  - `renderActiveTodos(todos)` - creates DOM elements
  - `renderTodoItem(todo)` - single item renderer
  - `applyUrgencyColor(element, urgencyLevel)`
  - `showError(message)` and `showSuccess(message)`

#### Step 1.15: Main Application Logic
- Create `app.js` with:
  - Initialize on DOMContentLoaded
  - Form submit handler for creating todos
  - Delete button click handlers with confirmation
  - Load active todos on startup

**Deliverable**: Users can create, view (sorted by due date with color coding), and delete active todos. Data persists in SQLite.

---

### Phase 2: Task Completion & Archive
**Goal**: Add completion tracking and archive management

#### Step 2.1: Backend - Complete/Uncomplete Endpoint
- Add PATCH `/api/todos/{id}/complete` endpoint
- Toggle `completed` field
- Set `completedDate` when marking complete
- Clear `completedDate` when unmarking

#### Step 2.2: Backend - Archived Todos Endpoint
- Implement GET `/api/todos/archived`
- Return completed todos sorted by completedDate DESC

#### Step 2.3: Backend - Delete Archived Item
- DELETE endpoint already handles both active/archived
- Ensure proper filtering

#### Step 2.4: Frontend - Checkbox for Completion
- Add checkbox to each todo item in `renderTodoItem()`
- Bind click event to checkbox
- Call API to toggle completion

#### Step 2.5: Frontend - Archive Section
- Add archive toggle button in HTML
- Implement `renderArchivedTodos(todos)` in ui.js
- Apply grayed-out styling to archived items
- Load archived todos when archive is opened

#### Step 2.6: Frontend - Move to Archive Animation
- Add smooth transition when item is marked complete
- Remove from active list
- Update archive count badge (optional)

**Deliverable**: Users can mark todos complete via checkbox. Completed items move to archive section with grayed-out appearance.

---

### Phase 3: Enhanced Management
**Goal**: Add editing and bulk operations

#### Step 3.1: Backend - Update Endpoint
- Implement PUT `/api/todos/{id}`
- Validate input
- Update entity fields
- Recalculate urgency if due date changed

#### Step 3.2: Backend - Batch Delete Archived
- Implement DELETE `/api/todos/archived` (delete all)
- Implement DELETE `/api/todos/archived/batch` (delete selected)
- Accept list of IDs in request body

#### Step 3.3: Frontend - Edit Functionality
- Add edit button to each todo item
- Implement inline editing or modal form
- Pre-populate form with existing data
- Call update API on save
- Refresh list on success

#### Step 3.4: Frontend - Multi-Select in Archive
- Add checkboxes to archived items
- Track selected items in state/array
- Show "Delete Selected" button when items selected
- Display count of selected items

#### Step 3.5: Frontend - Delete Selected Handler
- Implement delete selected button click
- Show confirmation with count
- Call batch delete API
- Refresh archive list

#### Step 3.6: Frontend - Clear All Archive
- Add "Clear All Archive" button
- Show strong confirmation warning
- Call delete all archived API
- Clear archive section

**Deliverable**: Users can edit todos, delete selected archived items, and clear entire archive.

---

### Phase 4: Testing, Polish & Non-Functional Requirements
**Goal**: Ensure quality, responsiveness, and reliability

#### Step 4.1: Backend Unit Tests (TestNG)
- Create `TodoItemServiceTest.java`:
  - Test CRUD operations
  - Test urgency calculation logic
  - Test completion toggle
  - Test sorting
  - Mock repository with Mockito

#### Step 4.2: Backend Integration Tests
- Create `TodoItemControllerTest.java`:
  - Use Spring MockMvc
  - Test all REST endpoints
  - Test validation
  - Test error responses

#### Step 4.3: Backend Repository Tests
- Create `TodoItemRepositoryTest.java`:
  - Test custom query methods
  - Use in-memory database for tests

#### Step 4.4: Frontend Setup Jest
- Create `package.json` in `src/test/resources/static/`
- Install Jest: `npm install --save-dev jest`
- Create `jest.config.js`

#### Step 4.5: Frontend Unit Tests
- Create `__tests__/dateUtils.test.js`:
  - Test urgency calculation
  - Test date formatting
  - Edge cases (leap years, etc.)

#### Step 4.6: Frontend UI Tests
- Create `__tests__/ui.test.js`:
  - Test rendering functions
  - Test color application
  - Mock DOM environment (jsdom)

#### Step 4.7: Frontend Integration Tests
- Create `__tests__/app.test.js`:
  - Test form validation
  - Test user workflows
  - Mock API calls

#### Step 4.8: Responsive Design
- Create `responsive.css`:
  - Mobile breakpoints (320px, 480px, 768px)
  - Touch-friendly button sizes (min 44x44px)
  - Flexible layouts
  - Stack form fields on mobile

#### Step 4.9: Accessibility Improvements
- Add ARIA labels to interactive elements
- Ensure keyboard navigation (Tab, Enter, Escape)
- Add focus indicators
- Use semantic HTML
- Ensure color contrast meets WCAG AA
- Add icons in addition to colors for urgency

#### Step 4.10: Error Handling & User Feedback
- Add loading spinners during API calls
- Implement toast notifications for success/error
- Add empty state messages
- Handle network errors gracefully
- Add retry mechanism for failed requests

#### Step 4.11: Performance Optimization
- Add pagination if todo list grows large
- Implement debouncing for search (if added)
- Minimize DOM manipulations
- Add caching for static assets

#### Step 4.12: Final Polish
- Add favicon
- Improve form validation with real-time feedback
- Add smooth animations and transitions
- Ensure consistent spacing and typography
- Add helpful placeholder text
- Add tooltips for actions

**Deliverable**: Fully tested, responsive, accessible application with excellent user experience.

---

## 6. Maven Dependencies (pom.xml)

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.1</version>
        <relativePath/>
    </parent>

    <groupId>io.github.vkvish19</groupId>
    <artifactId>my-todo-list</artifactId>
    <version>1.0.0</version>
    <name>Todo List Application</name>
    <description>Simple web-based personal To-Do List application</description>

    <properties>
        <java.version>17</java.version>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring Boot Data JPA -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>

        <!-- SQLite JDBC Driver -->
        <dependency>
            <groupId>org.xerial</groupId>
            <artifactId>sqlite-jdbc</artifactId>
            <version>3.45.0.0</version>
        </dependency>

        <!-- Hibernate Community Dialects for SQLite -->
        <dependency>
            <groupId>org.hibernate.orm</groupId>
            <artifactId>hibernate-community-dialects</artifactId>
        </dependency>

        <!-- Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Spring Boot DevTools (optional, for development) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>

        <!-- TestNG -->
        <dependency>
            <groupId>org.testng</groupId>
            <artifactId>testng</artifactId>
            <version>7.8.0</version>
            <scope>test</scope>
        </dependency>

        <!-- Spring Boot Test (includes MockMvc) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
            <exclusions>
                <exclusion>
                    <groupId>org.junit.jupiter</groupId>
                    <artifactId>junit-jupiter</artifactId>
                </exclusion>
            </exclusions>
        </dependency>

        <!-- Mockito for mocking -->
        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>

            <!-- Maven Surefire Plugin for TestNG -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.3</version>
                <configuration>
                    <suiteXmlFiles>
                        <suiteXmlFile>src/test/resources/testng.xml</suiteXmlFile>
                    </suiteXmlFiles>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

---

## 7. Configuration Files

### application.properties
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

### testng.xml (src/test/resources/)
```xml
<!DOCTYPE suite SYSTEM "https://testng.org/testng-1.0.dtd" >
<suite name="TodoListTestSuite" verbose="1">
    <test name="ServiceTests">
        <classes>
            <class name="io.github.vkvish19.service.TodoItemServiceTest"/>
        </classes>
    </test>
    <test name="ControllerTests">
        <classes>
            <class name="io.github.vkvish19.controller.TodoItemControllerTest"/>
        </classes>
    </test>
    <test name="RepositoryTests">
        <classes>
            <class name="io.github.vkvish19.repository.TodoItemRepositoryTest"/>
        </classes>
    </test>
</suite>
```

### package.json (src/test/resources/static/)
```json
{
  "name": "todo-list-frontend-tests",
  "version": "1.0.0",
  "description": "Frontend tests for Todo List application",
  "scripts": {
    "test": "jest",
    "test:watch": "jest --watch",
    "test:coverage": "jest --coverage"
  },
  "devDependencies": {
    "jest": "^29.7.0",
    "jest-environment-jsdom": "^29.7.0",
    "@testing-library/dom": "^9.3.4"
  },
  "jest": {
    "testEnvironment": "jsdom",
    "testMatch": ["**/__tests__/**/*.test.js"],
    "collectCoverageFrom": [
      "../../../main/resources/static/js/**/*.js"
    ]
  }
}
```

### jest.config.js (src/test/resources/static/)
```javascript
module.exports = {
  testEnvironment: 'jsdom',
  testMatch: ['**/__tests__/**/*.test.js'],
  collectCoverageFrom: [
    '../../../main/resources/static/js/**/*.js',
    '!**/node_modules/**'
  ],
  coverageThreshold: {
    global: {
      branches: 70,
      functions: 70,
      lines: 70,
      statements: 70
    }
  }
};
```

---

## 8. Development Workflow

### Initial Setup
```bash
# 1. Verify Java 17 is installed
java -version

# 2. Build the project
mvn clean install

# 3. Run the application
mvn spring-boot:run

# 4. Access the application
# Open browser to http://localhost:8080
```

### Backend Development
```bash
# Run backend tests
mvn test

# Run specific test class
mvn test -Dtest=TodoItemServiceTest

# Package application
mvn package

# Run packaged JAR
java -jar target/my-todo-list-1.0.0.jar
```

### Frontend Development
```bash
# Navigate to frontend test directory
cd src/test/resources/static

# Install Jest and dependencies
npm install

# Run frontend tests
npm test

# Run tests in watch mode
npm run test:watch

# Generate coverage report
npm run test:coverage
```

---

## 9. Testing Strategy

### Backend Testing Layers

#### Unit Tests (Service Layer)
- Test business logic in isolation
- Mock repository dependencies
- Focus on:
  - Urgency calculation accuracy
  - Date comparison logic
  - Validation rules
  - Edge cases (null dates, past dates, etc.)

#### Integration Tests (Controller Layer)
- Test REST API endpoints end-to-end
- Use MockMvc to simulate HTTP requests
- Verify:
  - Correct HTTP status codes
  - Response body structure
  - Request validation
  - Error handling

#### Repository Tests
- Test custom query methods
- Use in-memory H2 database for tests (faster than SQLite)
- Verify data persistence and retrieval

### Frontend Testing Layers

#### Unit Tests
- Test individual functions in isolation
- Mock external dependencies (API calls)
- Focus on:
  - Date calculations
  - Urgency level determination
  - Data formatting

#### Component Tests
- Test UI rendering logic
- Mock DOM environment with jsdom
- Verify:
  - Correct HTML structure
  - CSS classes applied
  - Event handlers attached

#### Integration Tests
- Test complete user workflows
- Mock fetch API
- Simulate user interactions
- Verify state changes

---

## 10. Deployment Considerations

### Local Deployment (MVP)
- Run as standalone Spring Boot application
- Database file (todolist.db) created in app directory
- Access via localhost:8080
- No authentication required (single-user)

### Production Considerations (Future)
- Package as executable JAR
- Consider containerization with Docker
- Add HTTPS for security
- Implement backup strategy for SQLite database
- Add logging and monitoring
- Consider moving to PostgreSQL for better concurrency

---

## 11. Future Enhancements (Out of Scope for MVP)

Based on requirements.md Section 7, these are explicitly out of scope but documented for future reference:

1. Multi-user support with authentication
2. Task categories/tags
3. Priority levels
4. Recurring tasks
5. Subtasks
6. File attachments
7. Notifications/reminders
8. Cloud synchronization
9. Mobile native apps
10. Export/import (CSV, JSON)
11. Search and filtering
12. Task comments/notes
13. Audit log
14. Collaboration features
15. Third-party integrations

---

## 12. Key Design Decisions

### Why SQLite?
- Lightweight, no separate server needed
- Perfect for single-user applications
- File-based, easy backup
- Sufficient for expected data volume
- Zero configuration

### Why Vanilla JavaScript?
- No build step complexity
- Fast load times
- Learning opportunity
- No framework lock-in
- Sufficient for app complexity

### Why Spring Boot?
- Rapid development
- Embedded web server
- Excellent JPA support
- Rich ecosystem
- Production-ready features (logging, metrics)

### Why TestNG over JUnit?
- Requested by user
- Flexible test configuration
- Good Spring support
- Parallel test execution
- Rich assertions

### Backend Calculates Urgency
- Ensures consistency across clients
- Single source of truth
- Handles timezone issues
- Easier to test
- Reduces client-side logic

---

## 13. Success Criteria

The implementation is complete when:

1. ✅ All Phase 1-4 steps are implemented
2. ✅ All REST API endpoints work correctly
3. ✅ All backend tests pass (target: >80% coverage)
4. ✅ All frontend tests pass (target: >70% coverage)
5. ✅ Application runs without errors
6. ✅ Data persists across restarts
7. ✅ UI is responsive on mobile and desktop
8. ✅ All color-coding rules work correctly
9. ✅ Archive functionality complete
10. ✅ All CRUD operations functional
11. ✅ Requirements.md acceptance criteria met

---

## 14. Risk Mitigation

### Technical Risks

| Risk | Impact | Mitigation |
|------|--------|------------|
| SQLite concurrency issues | Low | Single-user app, minimal risk |
| Browser compatibility | Medium | Test on Chrome, Firefox, Edge; use standard JS |
| Data loss | High | Implement backup reminder, add export feature |
| Performance with large datasets | Medium | Implement pagination if >100 items |
| Date/timezone issues | Medium | Use LocalDate (no time zones), backend calculation |

### Development Risks

| Risk | Impact | Mitigation |
|------|--------|------------|
| Scope creep | High | Strictly follow phased approach, defer enhancements |
| Testing coverage gaps | Medium | Set coverage thresholds, fail build if not met |
| Incomplete requirements | Low | Requirements.md is comprehensive |

---

## 15. Quick Start Checklist

Before starting development, ensure:

- [ ] Java 17 installed and configured
- [ ] Maven installed (3.6+ recommended)
- [ ] Node.js and npm installed (for Jest)
- [ ] IDE configured (IntelliJ IDEA recommended)
- [ ] Git repository initialized
- [ ] Requirements.md reviewed and understood
- [ ] This implementation plan reviewed

### First Sprint Tasks (Phase 1)
1. [ ] Update pom.xml with dependencies
2. [ ] Create application.properties
3. [ ] Create TodoItem entity
4. [ ] Create TodoItemRepository
5. [ ] Create TodoItemService and implementation
6. [ ] Create TodoItemController with basic endpoints
7. [ ] Create TodoListApplication main class
8. [ ] Test backend with Postman/curl
9. [ ] Create index.html with basic structure
10. [ ] Create styles.css with color schemes
11. [ ] Create JavaScript modules (api.js, ui.js, app.js)
12. [ ] Test full create-read-delete workflow

---

**Next Steps**: Begin with Phase 1, Step 1.1 - Update pom.xml with Spring Boot dependencies.

---

**Document Version**: 1.0  
**Status**: Ready for Implementation  
**Estimated Development Time**: 4-6 weeks (1-2 weeks per phase)

