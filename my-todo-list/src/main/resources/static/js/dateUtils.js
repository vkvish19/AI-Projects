/**
 * Date Utilities Module
 * Handles date calculations and formatting
 */

/**
 * Calculate days until due date
 * @param {string} dueDate - Due date in YYYY-MM-DD format
 * @returns {number} Number of days until due (negative if overdue)
 */
export function calculateDaysUntilDue(dueDate) {
    const today = new Date();
    today.setHours(0, 0, 0, 0); // Reset time to midnight

    const due = new Date(dueDate);
    due.setHours(0, 0, 0, 0);

    const diffTime = due - today;
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));

    return diffDays;
}

/**
 * Get urgency level based on due date
 * Matches backend logic:
 * - RED: overdue (< 0 days)
 * - AMBER: 0-1 days away
 * - YELLOW: 2-5 days away
 * - GREEN: 6+ days away
 *
 * @param {string} dueDate - Due date in YYYY-MM-DD format
 * @returns {string} Urgency level: 'RED', 'AMBER', 'YELLOW', or 'GREEN'
 */
export function getUrgencyLevel(dueDate) {
    const days = calculateDaysUntilDue(dueDate);

    if (days < 0) {
        return 'RED';      // Overdue
    } else if (days <= 1) {
        return 'AMBER';    // 0-1 days (today or tomorrow)
    } else if (days <= 5) {
        return 'YELLOW';   // 2-5 days
    } else {
        return 'GREEN';    // 6+ days
    }
}

/**
 * Format date for display
 * @param {string} dateString - Date string to format
 * @returns {string} Formatted date (e.g., "Jan 16, 2026")
 */
export function formatDate(dateString) {
    const date = new Date(dateString);
    return date.toLocaleDateString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric'
    });
}

/**
 * Format date for input field (YYYY-MM-DD)
 * @param {Date} date - Date object
 * @returns {string} Formatted date string
 */
export function formatDateForInput(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
}

/**
 * Get today's date in YYYY-MM-DD format
 * @returns {string} Today's date
 */
export function getTodayDateString() {
    return formatDateForInput(new Date());
}

/**
 * Get human-readable time ago
 * @param {string} dateTimeString - DateTime string
 * @returns {string} Human-readable time (e.g., "2 hours ago")
 */
export function getTimeAgo(dateTimeString) {
    const date = new Date(dateTimeString);
    const now = new Date();
    const diffMs = now - date;
    const diffSecs = Math.floor(diffMs / 1000);
    const diffMins = Math.floor(diffSecs / 60);
    const diffHours = Math.floor(diffMins / 60);
    const diffDays = Math.floor(diffHours / 24);

    if (diffDays > 0) {
        return `${diffDays} day${diffDays > 1 ? 's' : ''} ago`;
    } else if (diffHours > 0) {
        return `${diffHours} hour${diffHours > 1 ? 's' : ''} ago`;
    } else if (diffMins > 0) {
        return `${diffMins} minute${diffMins > 1 ? 's' : ''} ago`;
    } else {
        return 'just now';
    }
}

/**
 * Get urgency text description
 * @param {number} daysUntilDue - Days until due date
 * @returns {string} Description text
 */
export function getUrgencyText(daysUntilDue) {
    if (daysUntilDue < 0) {
        const overdueDays = Math.abs(daysUntilDue);
        return `Overdue by ${overdueDays} day${overdueDays > 1 ? 's' : ''}`;
    } else if (daysUntilDue === 0) {
        return 'Due today';
    } else if (daysUntilDue === 1) {
        return 'Due tomorrow';
    } else {
        return `${daysUntilDue} days remaining`;
    }
}

