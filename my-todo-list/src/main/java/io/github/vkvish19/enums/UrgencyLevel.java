package io.github.vkvish19.enums;

/**
 * Enum representing the urgency level of a todo item based on its due date
 * 
 * Color coding:
 * - GREEN: 6+ days until due date
 * - YELLOW: 2-5 days until due date
 * - AMBER: 0-1 days until due date (today or tomorrow)
 * - RED: Overdue (past due date)
 */
public enum UrgencyLevel {
    /**
     * Task is due in 6 or more days
     * Color: Green
     */
    GREEN,
    
    /**
     * Task is due in 2-5 days
     * Color: Yellow
     */
    YELLOW,
    
    /**
     * Task is due in 0-1 days (today or tomorrow)
     * Color: Amber/Orange
     */
    AMBER,
    
    /**
     * Task is overdue (past due date)
     * Color: Red
     */
    RED
}

