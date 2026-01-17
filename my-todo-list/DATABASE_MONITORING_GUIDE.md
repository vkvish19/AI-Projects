# 📊 Database Query Monitoring Guide

## Overview

This application now includes comprehensive database query monitoring and logging to help you track database performance and identify potential optimization opportunities.

## Features Implemented

### 1. 🔍 **Real-time Query Logging**
- All SQL queries are logged with formatting
- Query parameters are shown (bind variables)
- Execution time is tracked

### 2. 📊 **Hibernate Statistics**
- Automatic statistics collection
- Query count tracking per request
- Connection pool monitoring
- Entity operation tracking
- Cache hit/miss rates

### 3. 🌐 **Web Dashboard**
- Real-time statistics visualization
- Auto-refresh capability
- Reset statistics functionality
- Performance warnings

### 4. 🔌 **REST API Endpoints**
- `/api/monitoring/db-stats` - Full statistics
- `/api/monitoring/query-summary` - Quick summary
- `/api/monitoring/db-stats/reset` - Reset statistics

### 5. 📈 **Spring Boot Actuator**
- `/actuator/metrics` - System metrics
- `/actuator/health` - Health checks

---

## How to Use

### 1. Start the Application

```bash
cd /d/Learn/AI/my-todo-list
mvn clean package -DskipTests
java -jar target/my-todo-list-1.0.0.jar
```

### 2. Access the Monitoring Dashboard

Open your browser to: **http://localhost:8080/monitor.html**

This provides a visual dashboard with:
- Total queries executed
- Cache hit/miss rates
- Connection statistics
- Entity operations (inserts, updates, deletes)
- Performance metrics

### 3. View Logs

When you perform CRUD operations in the UI, you'll see detailed logs in the console:

#### Example Log Output:

```
📊 REQUEST STATS | GET /api/todos/active | Status: 200 | Duration: 45ms | 
Queries: 1 | Connections: 1 | Transactions: 1 | Cache Hits: 0

Hibernate: 
    select
        todoitem0_.id as id1_0_,
        todoitem0_.completed as complete2_0_,
        todoitem0_.completed_date as complete3_0_,
        todoitem0_.created_date as created_4_0_,
        todoitem0_.description as descript5_0_,
        todoitem0_.due_date as due_date6_0_,
        todoitem0_.title as title7_0_,
        todoitem0_.updated_date as updated_8_0_ 
    from
        todo_item todoitem0_ 
    where
        todoitem0_.completed=?

⚠️  HIGH QUERY COUNT: 15 queries for POST /api/todos - Possible N+1 problem!
```

### 4. Use REST API

#### Get Full Statistics:
```bash
curl http://localhost:8080/api/monitoring/db-stats
```

Response:
```json
{
  "queryStats": {
    "totalQueriesExecuted": 42,
    "queryCacheHits": 5,
    "queryCacheMisses": 37,
    "maxQueryTime": 156
  },
  "connectionStats": {
    "connectionsObtained": 15,
    "transactions": 42,
    "successfulTransactions": 42,
    "optimisticLockFailures": 0
  },
  "entityStats": {
    "entityLoads": 20,
    "entityInserts": 5,
    "entityUpdates": 8,
    "entityDeletes": 2
  }
}
```

#### Get Quick Summary:
```bash
curl http://localhost:8080/api/monitoring/query-summary
```

#### Reset Statistics:
```bash
curl -X POST http://localhost:8080/api/monitoring/db-stats/reset
```

### 5. Spring Boot Actuator Metrics

Access: **http://localhost:8080/actuator/metrics**

View specific metrics:
- `http://localhost:8080/actuator/metrics/hikaricp.connections.active`
- `http://localhost:8080/actuator/metrics/jvm.memory.used`
- `http://localhost:8080/actuator/metrics/system.cpu.usage`

---

## Understanding the Logs

### Per-Request Query Logging

Every API request shows:
- **Request Method & URI**: What operation was performed
- **Status Code**: HTTP response code
- **Duration**: How long the request took
- **Queries**: Number of database queries executed
- **Connections**: Database connections used
- **Transactions**: Number of transactions
- **Cache Hits**: Second-level cache hits

### Warning Indicators

- **⚠️ HIGH QUERY COUNT**: More than 10 queries per request
  - Could indicate N+1 query problem
  - Consider using `@EntityGraph` or fetch joins
  - Review lazy loading strategy

### Statistics Summary (Every 5 Minutes)

A comprehensive summary is logged every 5 minutes showing:
- Total queries executed
- Query cache performance
- Connection pool usage
- Entity operation counts
- Cache effectiveness

---

## Configuration

All settings are in `application.properties`:

```properties
# Enable Hibernate Statistics
spring.jpa.properties.hibernate.generate_statistics=true
spring.jpa.properties.hibernate.use_sql_comments=true

# Show SQL queries
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Show bind parameters
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
logging.level.org.hibernate.stat=DEBUG

# Actuator endpoints
management.endpoints.web.exposure.include=health,metrics,info,httptrace
management.endpoint.health.show-details=always
```

---

## Performance Tips

### Based on Query Count:

1. **1-3 queries**: ✅ Excellent - Well optimized
2. **4-10 queries**: ⚠️ Good - Consider optimization
3. **10+ queries**: 🔴 Poor - Needs optimization (N+1 problem)

### Optimization Strategies:

#### 1. Use Fetch Joins
```java
@Query("SELECT t FROM TodoItem t LEFT JOIN FETCH t.relatedEntity WHERE t.id = :id")
TodoItem findByIdWithRelations(@Param("id") Long id);
```

#### 2. Use Entity Graphs
```java
@EntityGraph(attributePaths = {"relatedEntity"})
List<TodoItem> findAll();
```

#### 3. Enable Second-Level Cache
```java
@Entity
@Cacheable
@org.hibernate.annotations.Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class TodoItem {
    // ...
}
```

#### 4. Batch Operations
```properties
spring.jpa.properties.hibernate.jdbc.batch_size=20
spring.jpa.properties.hibernate.order_inserts=true
spring.jpa.properties.hibernate.order_updates=true
```

---

## Troubleshooting

### High Query Count

**Symptom**: Seeing warnings like "HIGH QUERY COUNT: 15 queries"

**Diagnosis**:
1. Check logs for repeated similar queries
2. Look for lazy loading in loops
3. Review entity relationships

**Solution**:
- Use `@EntityGraph` or fetch joins
- Enable batch fetching
- Consider DTO projections instead of full entities

### Slow Queries

**Symptom**: High `maxQueryTime` in statistics

**Diagnosis**:
1. Check database indexes
2. Review query complexity
3. Check data volume

**Solution**:
- Add database indexes
- Optimize WHERE clauses
- Use pagination for large datasets
- Consider query result caching

### Memory Issues

**Symptom**: High memory usage, slow performance

**Diagnosis**:
1. Check cache statistics
2. Review entity fetch strategies
3. Monitor connection pool

**Solution**:
- Tune cache size limits
- Use pagination
- Optimize connection pool settings

---

## Monitoring in Production

### Best Practices:

1. **Regular Monitoring**: Check dashboard daily
2. **Set Alerts**: Monitor for query count > 10
3. **Periodic Reviews**: Analyze statistics weekly
4. **Performance Testing**: Load test before deployment

### Recommended Thresholds:

- **Queries per request**: < 5
- **Cache hit rate**: > 80%
- **Average response time**: < 200ms
- **Max query time**: < 100ms

---

## Example: Monitoring a CRUD Operation

### Create Todo Item

**Request**: `POST /api/todos`

**Expected Logs**:
```
📊 REQUEST STATS | POST /api/todos | Status: 201 | Duration: 23ms | 
Queries: 1 | Connections: 1 | Transactions: 1

Hibernate: 
    insert into todo_item (completed, completed_date, created_date, description, 
                          due_date, title, updated_date, id) 
    values (?, ?, ?, ?, ?, ?, ?, ?)
```

**Good**: 1 query (INSERT) ✅

### Get All Todos

**Request**: `GET /api/todos/active`

**Expected Logs**:
```
📊 REQUEST STATS | GET /api/todos/active | Status: 200 | Duration: 18ms | 
Queries: 1 | Connections: 1 | Transactions: 1

Hibernate: 
    select * from todo_item where completed = ?
```

**Good**: 1 query (SELECT) ✅

### Update Todo

**Request**: `PUT /api/todos/1`

**Expected Logs**:
```
📊 REQUEST STATS | PUT /api/todos/1 | Status: 200 | Duration: 25ms | 
Queries: 2 | Connections: 1 | Transactions: 1

Hibernate: 
    select * from todo_item where id = ?
    
Hibernate: 
    update todo_item set title=?, description=?, due_date=?, 
                        updated_date=? where id=?
```

**Good**: 2 queries (SELECT + UPDATE) ✅

---

## Additional Resources

- **Hibernate Statistics**: [Hibernate Docs](https://docs.jboss.org/hibernate/orm/current/userguide/html_single/Hibernate_User_Guide.html#statistics)
- **Spring Boot Actuator**: [Spring Docs](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
- **N+1 Query Problem**: [Hibernate Best Practices](https://vladmihalcea.com/n-plus-1-query-problem/)

---

## Summary

You now have:
- ✅ Real-time query logging in console
- ✅ Per-request query count tracking
- ✅ Web dashboard for visualization
- ✅ REST API for programmatic access
- ✅ Automatic performance warnings
- ✅ Spring Boot Actuator metrics
- ✅ Periodic statistics summaries

**Access Points**:
- **Main App**: http://localhost:8080
- **Monitor Dashboard**: http://localhost:8080/monitor.html
- **Actuator Metrics**: http://localhost:8080/actuator/metrics
- **DB Stats API**: http://localhost:8080/api/monitoring/db-stats

Enjoy monitoring your database performance! 📊🚀

