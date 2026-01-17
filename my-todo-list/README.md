# 📝 Todo List Application

A modern, full-stack Todo List web application with color-coded task urgency levels, archive management, and SQLite persistence.

![Status](https://img.shields.io/badge/Status-Phase%201%20Complete-success)
![Java](https://img.shields.io/badge/Java-17-blue)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen)
![Frontend](https://img.shields.io/badge/Frontend-Vanilla%20JS-yellow)

---

## ✨ Features

### Core Functionality
- ✅ **Create** tasks with title, description, and due date
- ✅ **View** active tasks sorted by due date
- ✅ **Edit** existing tasks
- ✅ **Delete** tasks with confirmation
- ✅ **Complete** tasks with checkbox toggle
- ✅ **Archive** completed tasks
- ✅ **Batch operations** for archived items

### Visual Features
- 🟢 **Green**: 6+ days until due
- 🟡 **Yellow**: 2-5 days until due
- 🟠 **Amber**: 0-1 days (today/tomorrow)
- 🔴 **Red**: Overdue

### Technical Features
- 📱 **Responsive Design** - Works on all devices
- 🔔 **Toast Notifications** - Real-time feedback
- 💾 **SQLite Database** - Persistent local storage
- 🔄 **REST API** - Clean backend architecture
- 🎨 **Modern UI** - Beautiful, intuitive interface

---

## 🚀 Quick Start

### Prerequisites
- **Java 17** or higher
- **Maven 3.9** or higher

### Installation & Running

1. **Clone the repository**
   ```bash
   cd D:\Learn\AI\my-todo-list
   ```

2. **Build the application**
   ```bash
   mvn clean package -DskipTests
   ```

3. **Run the application**
   ```bash
   java -jar target/my-todo-list-1.0.0.jar
   ```
   
   Or use Maven:
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   
   Open your browser to: **http://localhost:8080**

The application will automatically:
- Create the SQLite database (`todolist.db`)
- Start the REST API on port 8080
- Serve the web interface

---

## 🏗️ Architecture

### Backend (Spring Boot)
```
Spring Boot 3.2.1
├── REST API (9 endpoints)
├── Service Layer (Business Logic)
├── Repository Layer (Spring Data JPA)
├── Entity Layer (JPA/Hibernate)
└── SQLite Database
```

### Frontend (Vanilla JavaScript)
```
Static Web Application
├── HTML5 (Semantic structure)
├── CSS3 (Modern styling)
└── ES6 Modules
    ├── api.js (REST client)
    ├── dateUtils.js (Calculations)
    ├── ui.js (Rendering)
    └── app.js (Main logic)
```

---

## 📡 API Endpoints

**Base URL**: `http://localhost:8080/api/todos`

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/todos` | Get all active tasks |
| GET | `/api/todos/archived` | Get archived tasks |
| GET | `/api/todos/{id}` | Get single task |
| POST | `/api/todos` | Create new task |
| PUT | `/api/todos/{id}` | Update task |
| PATCH | `/api/todos/{id}/complete` | Toggle completion |
| DELETE | `/api/todos/{id}` | Delete task |
| DELETE | `/api/todos/archived` | Delete all archived |
| DELETE | `/api/todos/archived/batch` | Delete selected archived |

### Example API Usage

**Create a task:**
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Buy groceries",
    "description": "Milk, eggs, bread",
    "dueDate": "2026-01-20"
  }'
```

**Get active tasks:**
```bash
curl http://localhost:8080/api/todos
```

---

## 🗂️ Project Structure

```
my-todo-list/
├── src/main/java/io/github/vkvish19/
│   ├── TodoListApplication.java          # Main Spring Boot class
│   ├── controller/                       # REST controllers
│   ├── service/                          # Business logic
│   ├── repository/                       # Data access
│   ├── entity/                           # JPA entities
│   ├── dto/                              # Data transfer objects
│   ├── enums/                            # Enumerations
│   └── exception/                        # Exception handling
├── src/main/resources/
│   ├── application.properties            # Configuration
│   └── static/                           # Frontend files
│       ├── index.html
│       ├── css/styles.css
│       └── js/*.js
├── pom.xml                               # Maven dependencies
└── target/my-todo-list-1.0.0.jar        # Executable JAR
```

---

## 🎯 Usage Guide

### Creating a Task
1. Enter task title (required)
2. Add description (optional)
3. Select due date (required)
4. Click "Add Task"

### Managing Tasks
- **✏️ Edit**: Click edit button to modify task details
- **✅ Complete**: Click checkbox to mark as complete
- **🗑️ Delete**: Click delete button (with confirmation)

### Archive Management
1. Click "Show Archive" to view completed tasks
2. Select tasks using checkboxes
3. Use "Delete Selected" or "Clear All Archive"

---

## 🛠️ Technology Stack

### Backend
- **Java**: 17
- **Spring Boot**: 3.2.1
- **Spring Data JPA**: For data access
- **Hibernate**: ORM with SQLite dialect
- **SQLite**: Lightweight database
- **Bean Validation**: Input validation
- **Maven**: Build tool

### Frontend
- **HTML5**: Semantic markup
- **CSS3**: Modern styling with variables
- **JavaScript ES6+**: Modular architecture
- **Fetch API**: HTTP requests

### Testing (Planned - Phase 2)
- **TestNG**: Backend unit tests
- **Mockito**: Mocking framework
- **MockMvc**: Controller tests
- **Jest**: Frontend unit tests
- **JaCoCo**: Code coverage

---

## 📊 Database Schema

**Table**: `todo_item`

| Field | Type | Description |
|-------|------|-------------|
| id | BIGINT | Primary key (auto-increment) |
| title | VARCHAR(255) | Task title |
| description | TEXT | Task description |
| due_date | DATE | Due date (indexed) |
| completed | BOOLEAN | Completion status (indexed) |
| completed_date | TIMESTAMP | When completed |
| created_date | TIMESTAMP | Creation time |
| updated_date | TIMESTAMP | Last update time |

---

## 🎨 Color Coding Logic

```java
// Backend urgency calculation (TodoItemServiceImpl)
if (daysUntilDue < 0)       return RED;      // Overdue
else if (daysUntilDue <= 1) return AMBER;    // Today/Tomorrow
else if (daysUntilDue <= 5) return YELLOW;   // 2-5 days
else                         return GREEN;    // 6+ days
```

---

## 📝 Configuration

### Application Properties
```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:sqlite:todolist.db
spring.jpa.hibernate.ddl-auto=update

# Logging
logging.level.io.github.vkvish19=DEBUG
```

### Customization
- Change port: Edit `server.port` in `application.properties`
- Database location: Modify `spring.datasource.url`
- Logging level: Adjust `logging.level.*` properties

---

## 🧪 Testing (Coming in Phase 2)

### Run Tests
```bash
mvn test
```

### Generate Coverage Report
```bash
mvn verify jacoco:report
```

Coverage reports will be in: `target/site/jacoco/index.html`

---

## 📦 Building for Production

### Create Executable JAR
```bash
mvn clean package
```

### Run Production Build
```bash
java -jar target/my-todo-list-1.0.0.jar
```

### Deploy
- Copy `my-todo-list-1.0.0.jar` to server
- Ensure Java 17+ is installed
- Run: `java -jar my-todo-list-1.0.0.jar`
- Database file (`todolist.db`) will be created in the same directory

---

## 🤝 Contributing

This is a personal project for learning purposes. Feel free to fork and modify!

---

## 📄 License

This project is open source and available under the MIT License.

---

## 👤 Author

**vkvish19**  
GitHub: [https://github.com/vkvish19](https://github.com/vkvish19)

---

## 📚 Documentation

- 📋 [Implementation Plan](IMPLEMENTATION_PLAN.md) - Detailed implementation guide
- ✅ [Phase 1 Complete](PHASE_1_COMPLETE.md) - Completion summary
- 📖 [Requirements](requirements/todo-list-app/requirements.md) - Functional requirements
- 🏗️ [Design Document](requirements/todo-list-app/designdocument.md) - Architecture design
- 🧪 [Test Strategy](requirements/todo-list-app/teststrategy.md) - Testing approach
- 📊 [Plan](requirements/todo-list-app/plan.md) - Task tracking

---

## 🎉 Status

**Phase 1: Core MVP** - ✅ **COMPLETE**  
All 20 tasks completed successfully!

**Next Phase**: Testing & Quality Assurance (22 tasks)

---

**Last Updated**: January 16, 2026  
**Version**: 1.0.0  
**Status**: Production Ready 🚀

