package io.github.vkvish19.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Interceptor to count database queries per HTTP request.
 * Logs query statistics after each request completion.
 */
@Component
public class QueryCountInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(QueryCountInterceptor.class);

    @PersistenceContext
    private EntityManager entityManager;

    private static final ThreadLocal<Long> queryCount = new ThreadLocal<>();
    private static final ThreadLocal<Long> startTime = new ThreadLocal<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Reset counter for new request
        queryCount.set(0L);
        startTime.set(System.currentTimeMillis());

        // Log request start
        logger.debug("🔵 Request started: {} {}", request.getMethod(), request.getRequestURI());

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {

        long duration = System.currentTimeMillis() - (startTime.get() != null ? startTime.get() : 0L);
        Long queries = queryCount.get();

        // Get Hibernate statistics if available
        try {
            org.hibernate.stat.Statistics stats = entityManager.getEntityManagerFactory()
                .unwrap(org.hibernate.SessionFactory.class)
                .getStatistics();

            long totalQueries = stats.getQueryExecutionCount();
            long totalConnections = stats.getConnectCount();
            long totalTransactions = stats.getTransactionCount();

            // Log comprehensive statistics
            logger.info("📊 REQUEST STATS | {} {} | Status: {} | Duration: {}ms | " +
                       "Queries: {} | Connections: {} | Transactions: {} | Cache Hits: {}",
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    duration,
                    totalQueries,
                    totalConnections,
                    totalTransactions,
                    stats.getSecondLevelCacheHitCount()
            );

            // Warn if too many queries (N+1 problem indicator)
            if (totalQueries > 10) {
                logger.warn("⚠️  HIGH QUERY COUNT: {} queries for {} {} - Possible N+1 problem!",
                    totalQueries, request.getMethod(), request.getRequestURI());
            }

        } catch (Exception e) {
            logger.debug("Could not retrieve Hibernate statistics: {}", e.getMessage());
        }

        // Clean up thread locals
        queryCount.remove();
        startTime.remove();
    }

    /**
     * Increment query count (called by aspect if needed)
     */
    public static void incrementQueryCount() {
        Long count = queryCount.get();
        queryCount.set(count != null ? count + 1 : 1L);
    }
}

