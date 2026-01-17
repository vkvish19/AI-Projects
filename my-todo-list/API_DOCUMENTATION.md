# 📡 Todo List API Documentation

**Version**: 1.0.0  
**Base URL**: `http://localhost:8080/api/todos`  
**Content-Type**: `application/json`

---

## Table of Contents
- [Authentication](#authentication)
- [Endpoints](#endpoints)
- [Data Models](#data-models)
- [Error Handling](#error-handling)
- [Examples](#examples)

---

## Authentication

This is a single-user application. No authentication is required.

---

## Endpoints

### 1. Create Todo

Create a new todo item.

**Endpoint**: `POST /api/todos`

**Request Body**:
```json
{
  "title": "string (required, max 255 chars)",
  "description": "string (optional, max 5000 chars)",
  "dueDate": "string (required, format: YYYY-MM-DD)"
}
```

**Response**: `201 Created`
```json
{
  "id": 1,
  "title": "Buy groceries",
  "description": "Milk, eggs, bread",
  "dueDate": "2026-01-20",
  "completed": false,
  "completedDate": null,
  "urgencyLevel": "YELLOW",
  "daysUntilDue": 4,
  "createdDate": "2026-01-16T14:30:00",
  "updatedDate": "2026-01-16T14:30:00"
}
```

**Validation Errors**: `400 Bad Request`
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-16T14:30:00",
  "path": "uri=/api/todos",
  "errors": {
    "title": "Title is required",
    "dueDate": "Due date is required"
  }
}
```

---

### 2. Get All Active Todos

Retrieve all active (non-completed) todos sorted by due date ascending.

**Endpoint**: `GET /api/todos`

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "title": "Task 1",
    "description": "Description",
    "dueDate": "2026-01-18",
    "completed": false,
    "completedDate": null,
    "urgencyLevel": "YELLOW",
    "daysUntilDue": 2,
    "createdDate": "2026-01-16T10:00:00",
    "updatedDate": "2026-01-16T10:00:00"
  },
  {
    "id": 2,
    "title": "Task 2",
    "description": "Description",
    "dueDate": "2026-01-25",
    "completed": false,
    "completedDate": null,
    "urgencyLevel": "GREEN",
    "daysUntilDue": 9,
    "createdDate": "2026-01-16T11:00:00",
    "updatedDate": "2026-01-16T11:00:00"
  }
]
```

---

### 3. Get All Archived Todos

Retrieve all archived (completed) todos sorted by completed date descending.

**Endpoint**: `GET /api/todos/archived`

**Response**: `200 OK`
```json
[
  {
    "id": 3,
    "title": "Completed Task",
    "description": "Done!",
    "dueDate": "2026-01-15",
    "completed": true,
    "completedDate": "2026-01-16T09:30:00",
    "urgencyLevel": "RED",
    "daysUntilDue": -1,
    "createdDate": "2026-01-15T10:00:00",
    "updatedDate": "2026-01-16T09:30:00"
  }
]
```

---

### 4. Get Single Todo

Retrieve a specific todo by ID.

**Endpoint**: `GET /api/todos/{id}`

**Path Parameters**:
- `id` (Long, required): The todo item ID

**Response**: `200 OK`
```json
{
  "id": 1,
  "title": "Task Title",
  "description": "Task Description",
  "dueDate": "2026-01-20",
  "completed": false,
  "completedDate": null,
  "urgencyLevel": "YELLOW",
  "daysUntilDue": 4,
  "createdDate": "2026-01-16T10:00:00",
  "updatedDate": "2026-01-16T10:00:00"
}
```

**Error**: `404 Not Found`
```json
{
  "status": 404,
  "message": "Todo item not found with id: 999",
  "timestamp": "2026-01-16T14:30:00",
  "path": "uri=/api/todos/999"
}
```

---

### 5. Update Todo

Update an existing todo item.

**Endpoint**: `PUT /api/todos/{id}`

**Path Parameters**:
- `id` (Long, required): The todo item ID

**Request Body**:
```json
{
  "title": "string (required, max 255 chars)",
  "description": "string (optional, max 5000 chars)",
  "dueDate": "string (required, format: YYYY-MM-DD)"
}
```

**Response**: `200 OK`
```json
{
  "id": 1,
  "title": "Updated Title",
  "description": "Updated Description",
  "dueDate": "2026-01-25",
  "completed": false,
  "completedDate": null,
  "urgencyLevel": "GREEN",
  "daysUntilDue": 9,
  "createdDate": "2026-01-16T10:00:00",
  "updatedDate": "2026-01-16T14:35:00"
}
```

**Errors**:
- `404 Not Found`: Todo not found
- `400 Bad Request`: Validation failed

---

### 6. Toggle Completion

Toggle the completion status of a todo item.

**Endpoint**: `PATCH /api/todos/{id}/complete`

**Path Parameters**:
- `id` (Long, required): The todo item ID

**Response**: `200 OK`
```json
{
  "id": 1,
  "title": "Task Title",
  "description": "Description",
  "dueDate": "2026-01-20",
  "completed": true,
  "completedDate": "2026-01-16T14:40:00",
  "urgencyLevel": "YELLOW",
  "daysUntilDue": 4,
  "createdDate": "2026-01-16T10:00:00",
  "updatedDate": "2026-01-16T14:40:00"
}
```

**Behavior**:
- If `completed = false`: Sets `completed = true` and `completedDate = now()`
- If `completed = true`: Sets `completed = false` and `completedDate = null`

---

### 7. Delete Todo

Delete a single todo item.

**Endpoint**: `DELETE /api/todos/{id}`

**Path Parameters**:
- `id` (Long, required): The todo item ID

**Response**: `204 No Content`

**Error**: `404 Not Found`

---

### 8. Delete All Archived

Delete all archived (completed) todo items.

**Endpoint**: `DELETE /api/todos/archived`

**Response**: `204 No Content`

---

### 9. Delete Selected Archived

Delete specific archived todo items by IDs.

**Endpoint**: `DELETE /api/todos/archived/batch`

**Request Body**:
```json
[1, 2, 3]
```

**Response**: `204 No Content`

**Behavior**:
- Only deletes items that are both: in the ID list AND `completed = true`
- Ignores active items even if their IDs are in the list

---

## Data Models

### TodoItemDTO

| Field | Type | Description |
|-------|------|-------------|
| id | Long | Unique identifier |
| title | String | Task title (max 255 chars) |
| description | String | Task description (max 5000 chars) |
| dueDate | LocalDate | Due date (YYYY-MM-DD) |
| completed | Boolean | Completion status |
| completedDate | LocalDateTime | When completed (null if not) |
| urgencyLevel | String | GREEN, YELLOW, AMBER, or RED |
| daysUntilDue | Long | Days until due (negative if overdue) |
| createdDate | LocalDateTime | Creation timestamp |
| updatedDate | LocalDateTime | Last update timestamp |

### CreateTodoRequest

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| title | String | Yes | Not blank, max 255 chars |
| description | String | No | Max 5000 chars |
| dueDate | LocalDate | Yes | Format: YYYY-MM-DD |

### UpdateTodoRequest

| Field | Type | Required | Constraints |
|-------|------|----------|-------------|
| title | String | Yes | Not blank, max 255 chars |
| description | String | No | Max 5000 chars |
| dueDate | LocalDate | Yes | Format: YYYY-MM-DD |

---

## Urgency Level Calculation

| Days Until Due | Urgency Level | Color |
|----------------|---------------|-------|
| < 0 (overdue) | RED | 🔴 |
| 0-1 (today/tomorrow) | AMBER | 🟠 |
| 2-5 | YELLOW | 🟡 |
| 6+ | GREEN | 🟢 |

**Formula**:
```java
long daysUntilDue = ChronoUnit.DAYS.between(LocalDate.now(), dueDate);

if (daysUntilDue < 0)       return RED;
else if (daysUntilDue <= 1) return AMBER;
else if (daysUntilDue <= 5) return YELLOW;
else                         return GREEN;
```

---

## Error Handling

### Error Response Format

```json
{
  "status": 404,
  "message": "Error message",
  "timestamp": "2026-01-16T14:30:00",
  "path": "uri=/api/todos/999"
}
```

### Validation Error Format

```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-16T14:30:00",
  "path": "uri=/api/todos",
  "errors": {
    "fieldName": "Error message"
  }
}
```

### HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 OK | Success (GET, PUT, PATCH) |
| 201 Created | Resource created (POST) |
| 204 No Content | Success with no body (DELETE) |
| 400 Bad Request | Validation error |
| 404 Not Found | Resource not found |
| 500 Internal Server Error | Server error |

---

## Examples

### cURL Examples

**Create a todo**:
```bash
curl -X POST http://localhost:8080/api/todos \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Buy groceries",
    "description": "Milk, eggs, bread",
    "dueDate": "2026-01-20"
  }'
```

**Get all active todos**:
```bash
curl http://localhost:8080/api/todos
```

**Update a todo**:
```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Title",
    "description": "Updated Description",
    "dueDate": "2026-01-25"
  }'
```

**Toggle completion**:
```bash
curl -X PATCH http://localhost:8080/api/todos/1/complete
```

**Delete a todo**:
```bash
curl -X DELETE http://localhost:8080/api/todos/1
```

**Delete all archived**:
```bash
curl -X DELETE http://localhost:8080/api/todos/archived
```

**Delete selected archived**:
```bash
curl -X DELETE http://localhost:8080/api/todos/archived/batch \
  -H "Content-Type: application/json" \
  -d '[1, 2, 3]'
```

---

### JavaScript Fetch Examples

**Create a todo**:
```javascript
const response = await fetch('/api/todos', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    title: 'Buy groceries',
    description: 'Milk, eggs, bread',
    dueDate: '2026-01-20'
  })
});
const todo = await response.json();
```

**Get all active todos**:
```javascript
const response = await fetch('/api/todos');
const todos = await response.json();
```

**Toggle completion**:
```javascript
const response = await fetch(`/api/todos/${id}/complete`, {
  method: 'PATCH'
});
const updatedTodo = await response.json();
```

---

## Rate Limiting

No rate limiting is currently implemented.

---

## Versioning

Current version: `v1.0.0`  
No API versioning in URL. Breaking changes will be communicated in release notes.

---

## Support

For issues or questions, please refer to the project README or create an issue on GitHub.

---

**Last Updated**: January 16, 2026  
**API Version**: 1.0.0

