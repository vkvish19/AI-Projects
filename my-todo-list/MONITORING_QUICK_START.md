# 🚀 Quick Start: Database Query Monitoring

## What's New?

Your Todo List application now tracks and logs **every database query** with comprehensive monitoring!

---

## ✅ How to Use (3 Easy Steps)

### Step 1: Rebuild the Application

Stop the running application (Ctrl+C in terminal), then:

```bash
cd /d/Learn/AI/my-todo-list
mvn clean package -DskipTests
```

### Step 2: Start the Application

```bash
java -jar target/my-todo-list-1.0.0.jar
```

### Step 3: Monitor Your Queries

You now have **3 ways** to monitor database queries:

---

## 📊 Method 1: Console Logs (Automatic)

**What you'll see**: Every time you perform an action in the UI, detailed logs appear:

```
📊 REQUEST STATS | POST /api/todos | Status: 201 | Duration: 23ms | 
Queries: 1 | Connections: 1 | Transactions: 1 | Cache Hits: 0

Hibernate: 
    insert into todo_item 
    (completed, created_date, description, due_date, title, id) 
    values (?, ?, ?, ?, ?, ?)

2026-01-16 15:30:45 TRACE org.hibernate.type.descriptor.sql.BasicBinder - binding parameter [1] as [BOOLEAN] - [false]
2026-01-16 15:30:45 TRACE org.hibernate.type.descriptor.sql.BasicBinder - binding parameter [2] as [TIMESTAMP] - [2026-01-16T15:30:45]
```

**What it tells you**:
- ✅ How many queries each request executes
- ✅ The actual SQL statements
- ✅ Parameter values being passed
- ✅ Request duration

---

## 🌐 Method 2: Visual Dashboard

**Access**: http://localhost:8080/monitor.html

**Features**:
- 📈 Real-time statistics display
- 🔄 Auto-refresh every 5 seconds (optional)
- 🎯 Performance warnings
- 🗑️ Reset statistics button

**What you can see**:
- Total queries executed
- Cache hit/miss rates
- Connection pool usage
- Entity operations (INSERT, UPDATE, DELETE)
- Performance metrics

---

## 🔌 Method 3: REST API

### Get Statistics:
```bash
curl http://localhost:8080/api/monitoring/db-stats
```

### Get Quick Summary:
```bash
curl http://localhost:8080/api/monitoring/query-summary
```

### Reset Statistics:
```bash
curl -X POST http://localhost:8080/api/monitoring/db-stats/reset
```

---

## 🎯 What to Look For

### ✅ Good Performance:
```
📊 REQUEST STATS | GET /api/todos/active | Status: 200 | Duration: 18ms | 
Queries: 1 | Connections: 1 | Transactions: 1
```
- **1-3 queries per request** = Excellent!
- **Duration < 100ms** = Fast!

### ⚠️ Needs Attention:
```
📊 REQUEST STATS | GET /api/todos | Status: 200 | Duration: 250ms | 
Queries: 15 | Connections: 5 | Transactions: 1

⚠️  HIGH QUERY COUNT: 15 queries for GET /api/todos - Possible N+1 problem!
```
- **10+ queries per request** = N+1 query problem
- **Duration > 200ms** = Slow performance

---

## 🧪 Try It Now!

1. Start the application
2. Open http://localhost:8080
3. Create a new todo item
4. Check the console logs - you'll see:
   - The INSERT query
   - Query parameters
   - Execution time

5. Open http://localhost:8080/monitor.html
6. See the statistics update in real-time!

---

## 📊 Example: Creating a Todo

**Action**: Click "Add New" and create a todo item

**Console Output**:
```
🔵 Request started: POST /api/todos

Hibernate: 
    insert into todo_item 
    (completed, completed_date, created_date, description, due_date, title, updated_date, id) 
    values (?, ?, ?, ?, ?, ?, ?, ?)

📊 REQUEST STATS | POST /api/todos | Status: 201 | Duration: 23ms | 
Queries: 1 | Connections: 1 | Transactions: 1 | Cache Hits: 0
```

**Dashboard**: 
- Entity Inserts: **1** ⬆️
- Total Queries: **1** ⬆️

---

## 🔔 Automatic Alerts

The system will **automatically warn you** if:
- A single request executes **more than 10 queries** (N+1 problem)
- Query execution time is high
- Too many connections are being used

---

## 📚 Full Documentation

For detailed information, see: **DATABASE_MONITORING_GUIDE.md**

---

## ⚡ Performance Tips

### Current Performance (Your App):
- **Creating a todo**: 1 query ✅
- **Getting all todos**: 1 query ✅  
- **Updating a todo**: 2 queries ✅ (SELECT + UPDATE)
- **Deleting a todo**: 2 queries ✅ (SELECT + DELETE)

Your app is **already well-optimized!** 🎉

---

## 🆘 Troubleshooting

**Q: I don't see any logs**  
A: Make sure the application restarted after rebuilding

**Q: Monitor dashboard shows 0 for everything**  
A: Perform some CRUD operations in the UI first

**Q: Can't access /actuator/metrics**  
A: It's available at http://localhost:8080/actuator/metrics

---

## 🎉 Summary

You now have:
- ✅ **Automatic query logging** in console
- ✅ **Visual monitoring dashboard** at /monitor.html
- ✅ **REST API** for programmatic access
- ✅ **Performance warnings** for optimization
- ✅ **Real-time statistics** tracking

**Enjoy monitoring your database queries!** 📊🚀

