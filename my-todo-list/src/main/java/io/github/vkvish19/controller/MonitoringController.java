package io.github.vkvish19.controller;

import io.github.vkvish19.config.HibernateStatisticsLogger;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for database query monitoring and statistics.
 * Provides endpoints to view query metrics in real-time.
 */
@RestController
@RequestMapping("/api/monitoring")
@CrossOrigin(origins = "*")
public class MonitoringController {

    @Autowired
    private HibernateStatisticsLogger hibernateStatisticsLogger;

    /**
     * Get current database query statistics
     *
     * @return Map containing query statistics
     */
    @GetMapping("/db-stats")
    public ResponseEntity<Map<String, Object>> getDatabaseStatistics() {
        Statistics stats = hibernateStatisticsLogger.getStatistics();

        Map<String, Object> response = new HashMap<>();

        // Query Statistics
        Map<String, Long> queryStats = new HashMap<>();
        queryStats.put("totalQueriesExecuted", stats.getQueryExecutionCount());
        queryStats.put("queryCacheHits", stats.getQueryCacheHitCount());
        queryStats.put("queryCacheMisses", stats.getQueryCacheMissCount());
        queryStats.put("queryCachePuts", stats.getQueryCachePutCount());
        queryStats.put("maxQueryTime", stats.getQueryExecutionMaxTime());
        response.put("queryStats", queryStats);

        // Connection Statistics
        Map<String, Long> connectionStats = new HashMap<>();
        connectionStats.put("connectionsObtained", stats.getConnectCount());
        connectionStats.put("transactions", stats.getTransactionCount());
        connectionStats.put("successfulTransactions", stats.getSuccessfulTransactionCount());
        connectionStats.put("optimisticLockFailures", stats.getOptimisticFailureCount());
        response.put("connectionStats", connectionStats);

        // Entity Statistics
        Map<String, Long> entityStats = new HashMap<>();
        entityStats.put("entityLoads", stats.getEntityLoadCount());
        entityStats.put("entityInserts", stats.getEntityInsertCount());
        entityStats.put("entityUpdates", stats.getEntityUpdateCount());
        entityStats.put("entityDeletes", stats.getEntityDeleteCount());
        entityStats.put("entityFetches", stats.getEntityFetchCount());
        response.put("entityStats", entityStats);

        // Cache Statistics
        Map<String, Long> cacheStats = new HashMap<>();
        cacheStats.put("secondLevelCacheHits", stats.getSecondLevelCacheHitCount());
        cacheStats.put("secondLevelCacheMisses", stats.getSecondLevelCacheMissCount());
        cacheStats.put("secondLevelCachePuts", stats.getSecondLevelCachePutCount());
        response.put("cacheStats", cacheStats);

        // Performance Metrics
        Map<String, Object> performanceMetrics = new HashMap<>();
        performanceMetrics.put("statisticsEnabled", stats.isStatisticsEnabled());
        performanceMetrics.put("startTime", stats.getStartTime());
        response.put("performanceMetrics", performanceMetrics);

        return ResponseEntity.ok(response);
    }

    /**
     * Reset database statistics
     *
     * @return Success message
     */
    @PostMapping("/db-stats/reset")
    public ResponseEntity<Map<String, String>> resetStatistics() {
        hibernateStatisticsLogger.resetStatistics();

        Map<String, String> response = new HashMap<>();
        response.put("message", "Database statistics have been reset successfully");
        response.put("status", "success");

        return ResponseEntity.ok(response);
    }

    /**
     * Get query statistics summary
     *
     * @return Simplified statistics summary
     */
    @GetMapping("/query-summary")
    public ResponseEntity<Map<String, Object>> getQuerySummary() {
        Statistics stats = hibernateStatisticsLogger.getStatistics();

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalQueries", stats.getQueryExecutionCount());
        summary.put("totalTransactions", stats.getTransactionCount());
        summary.put("totalConnections", stats.getConnectCount());
        summary.put("entityOperations",
            stats.getEntityInsertCount() +
            stats.getEntityUpdateCount() +
            stats.getEntityDeleteCount()
        );
        summary.put("cacheHitRate", calculateCacheHitRate(stats));

        // Performance indicators
        if (stats.getQueryExecutionCount() > 100) {
            summary.put("warning", "High query count detected - consider optimizing queries");
        }

        return ResponseEntity.ok(summary);
    }

    /**
     * Calculate cache hit rate percentage
     */
    private double calculateCacheHitRate(Statistics stats) {
        long hits = stats.getSecondLevelCacheHitCount();
        long misses = stats.getSecondLevelCacheMissCount();
        long total = hits + misses;

        if (total == 0) {
            return 0.0;
        }

        return (double) hits / total * 100;
    }
}

