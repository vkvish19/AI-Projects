package io.github.vkvish19.config;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Component to enable and periodically log Hibernate statistics.
 * Provides real-time monitoring of database query performance.
 */
@Component
@EnableScheduling
public class HibernateStatisticsLogger {

    private static final Logger logger = LoggerFactory.getLogger(HibernateStatisticsLogger.class);

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    private Statistics statistics;

    @PostConstruct
    public void init() {
        // Enable Hibernate statistics
        SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
        statistics = sessionFactory.getStatistics();
        statistics.setStatisticsEnabled(true);

        logger.info("✅ Hibernate Statistics Enabled - Query monitoring is active");
        logger.info("📊 Access metrics at: http://localhost:8080/actuator/metrics");
    }

    /**
     * Log statistics summary every 5 minutes
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    public void logStatisticsSummary() {
        if (statistics != null && statistics.isStatisticsEnabled()) {
            logger.info("\n" +
                "╔══════════════════════════════════════════════════════════════╗\n" +
                "║           HIBERNATE STATISTICS (Last 5 minutes)              ║\n" +
                "╠══════════════════════════════════════════════════════════════╣\n" +
                "║ 📊 Query Statistics:                                         ║\n" +
                "║    • Total Queries Executed:     {:10}                  ║\n" +
                "║    • Query Cache Hits:           {:10}                  ║\n" +
                "║    • Query Cache Misses:         {:10}                  ║\n" +
                "║    • Query Cache Put Count:      {:10}                  ║\n" +
                "║                                                              ║\n" +
                "║ 🔗 Connection Statistics:                                    ║\n" +
                "║    • Connections Obtained:       {:10}                  ║\n" +
                "║    • Transactions:               {:10}                  ║\n" +
                "║    • Successful Transactions:    {:10}                  ║\n" +
                "║    • Optimistic Lock Failures:   {:10}                  ║\n" +
                "║                                                              ║\n" +
                "║ 🗂️  Entity Statistics:                                       ║\n" +
                "║    • Entity Loads:               {:10}                  ║\n" +
                "║    • Entity Inserts:             {:10}                  ║\n" +
                "║    • Entity Updates:             {:10}                  ║\n" +
                "║    • Entity Deletes:             {:10}                  ║\n" +
                "║    • Entity Fetches:             {:10}                  ║\n" +
                "║                                                              ║\n" +
                "║ 💾 2nd Level Cache:                                          ║\n" +
                "║    • Cache Hits:                 {:10}                  ║\n" +
                "║    • Cache Misses:               {:10}                  ║\n" +
                "║    • Cache Puts:                 {:10}                  ║\n" +
                "╚══════════════════════════════════════════════════════════════╝\n",
                statistics.getQueryExecutionCount(),
                statistics.getQueryCacheHitCount(),
                statistics.getQueryCacheMissCount(),
                statistics.getQueryCachePutCount(),
                statistics.getConnectCount(),
                statistics.getTransactionCount(),
                statistics.getSuccessfulTransactionCount(),
                statistics.getOptimisticFailureCount(),
                statistics.getEntityLoadCount(),
                statistics.getEntityInsertCount(),
                statistics.getEntityUpdateCount(),
                statistics.getEntityDeleteCount(),
                statistics.getEntityFetchCount(),
                statistics.getSecondLevelCacheHitCount(),
                statistics.getSecondLevelCacheMissCount(),
                statistics.getSecondLevelCachePutCount()
            );
        }
    }

    /**
     * Reset statistics (useful for testing or periodic reset)
     */
    public void resetStatistics() {
        if (statistics != null) {
            statistics.clear();
            logger.info("🔄 Hibernate statistics have been reset");
        }
    }

    /**
     * Get current statistics object
     */
    public Statistics getStatistics() {
        return statistics;
    }
}

