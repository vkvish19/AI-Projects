/**
 * UI Module
 * Handles DOM manipulation and rendering
 */

import { formatDate, getUrgencyText } from './dateUtils.js';

/**
 * Escape HTML to prevent XSS
 */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Render active todos
 * @param {Array} todos - Array of todo items
 */
export function renderActiveTodos(todos) {
    const container = document.getElementById('active-todos-container');
    const emptyState = document.getElementById('active-empty');
    const countBadge = document.getElementById('active-count');

    countBadge.textContent = todos.length;

    if (todos.length === 0) {
        container.classList.add('hidden');
        emptyState.classList.remove('hidden');
        return;
    }

    container.classList.remove('hidden');
    emptyState.classList.add('hidden');

    container.innerHTML = todos.map(todo => renderTodoItem(todo, false)).join('');
}

/**
 * Render archived todos
 * @param {Array} todos - Array of archived todo items
 */
export function renderArchivedTodos(todos) {
    const container = document.getElementById('archived-todos-container');
    const emptyState = document.getElementById('archive-empty');
    const countBadge = document.getElementById('archived-count');
    const actions = document.getElementById('archive-actions');

    countBadge.textContent = todos.length;

    if (todos.length === 0) {
        emptyState.classList.remove('hidden');
        actions.classList.add('hidden');
        container.innerHTML = '';
        return;
    }

    emptyState.classList.add('hidden');
    actions.classList.remove('hidden');

    container.innerHTML = todos.map(todo => renderTodoItem(todo, true)).join('');
}

/**
 * Render a single todo item
 * @param {Object} todo - Todo item object
 * @param {boolean} isArchived - Whether the item is archived
 * @returns {string} HTML string
 */
function renderTodoItem(todo, isArchived) {
    const urgencyClass = `urgency-${todo.urgencyLevel.toLowerCase()}`;
    const archivedClass = isArchived ? 'archived' : '';
    const checkedAttr = todo.completed ? 'checked' : '';
    const urgencyText = getUrgencyText(todo.daysUntilDue);

    const selectCheckbox = isArchived ?
        `<input type="checkbox" class="archive-checkbox" data-id="${todo.id}">` : '';

    return `
        <div class="todo-item ${urgencyClass} ${archivedClass}" data-id="${todo.id}">
            ${selectCheckbox}
            <input
                type="checkbox"
                class="todo-checkbox"
                data-id="${todo.id}"
                ${checkedAttr}
                ${isArchived ? 'disabled' : ''}>
            <div class="todo-content">
                <div class="todo-title">${escapeHtml(todo.title)}</div>
                ${todo.description ? `<div class="todo-description">${escapeHtml(todo.description)}</div>` : ''}
                <div class="todo-meta">
                    <span class="todo-due-date">📅 ${formatDate(todo.dueDate)}</span>
                    <span class="todo-urgency">⚠️ ${urgencyText}</span>
                </div>
            </div>
            ${!isArchived ? `
            <div class="todo-actions">
                <button class="btn btn-primary btn-sm edit-btn" data-id="${todo.id}">
                    ✏️ Edit
                </button>
                <button class="btn btn-danger btn-sm delete-btn" data-id="${todo.id}">
                    🗑️ Delete
                </button>
            </div>
            ` : ''}
        </div>
    `;
}

/**
 * Show success toast notification
 * @param {string} message - Success message
 */
export function showSuccess(message) {
    showToast(message, 'success');
}

/**
 * Show error toast notification
 * @param {string} message - Error message
 */
export function showError(message) {
    showToast(message, 'error');
}

/**
 * Show toast notification
 * @param {string} message - Message to display
 * @param {string} type - Type: 'success' or 'error'
 */
function showToast(message, type) {
    const container = document.getElementById('toast-container');
    const icon = type === 'success' ? '✅' : '❌';

    const toast = document.createElement('div');
    toast.className = `toast toast-${type}`;
    toast.innerHTML = `
        <span class="toast-icon">${icon}</span>
        <span class="toast-message">${escapeHtml(message)}</span>
        <button class="toast-close">×</button>
    `;

    container.appendChild(toast);

    // Auto-dismiss after 3 seconds
    setTimeout(() => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 300);
    }, 3000);

    // Close button
    toast.querySelector('.toast-close').addEventListener('click', () => {
        toast.style.opacity = '0';
        setTimeout(() => toast.remove(), 300);
    });
}

/**
 * Show loading overlay
 */
export function showLoading() {
    document.getElementById('loading-overlay').classList.remove('hidden');
}

/**
 * Hide loading overlay
 */
export function hideLoading() {
    document.getElementById('loading-overlay').classList.add('hidden');
}

/**
 * Clear the create todo form
 */
export function clearForm() {
    document.getElementById('create-todo-form').reset();
}

/**
 * Populate edit form
 * @param {Object} todo - Todo item to edit
 */
export function populateEditForm(todo) {
    document.getElementById('title').value = todo.title;
    document.getElementById('description').value = todo.description || '';
    document.getElementById('due-date').value = todo.dueDate;
}

/**
 * Update selected count in archive section
 */
export function updateSelectedCount() {
    const checkboxes = document.querySelectorAll('.archive-checkbox:checked');
    const count = checkboxes.length;
    document.getElementById('selected-count').textContent = count;
    document.getElementById('delete-selected-archived').disabled = count === 0;
}

/**
 * Get selected archived todo IDs
 * @returns {Array<number>} Array of selected IDs
 */
export function getSelectedArchivedIds() {
    const checkboxes = document.querySelectorAll('.archive-checkbox:checked');
    return Array.from(checkboxes).map(cb => parseInt(cb.dataset.id));
}

/**
 * Show confirmation dialog
 * @param {string} message - Confirmation message
 * @returns {boolean} True if confirmed
 */
export function confirm(message) {
    return window.confirm(message);
}

