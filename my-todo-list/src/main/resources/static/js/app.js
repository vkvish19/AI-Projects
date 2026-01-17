/**
 * Main Application Module
 * Coordinates all application logic and event handlers
 */

import * as api from './api.js';
import * as ui from './ui.js';
import { getTodayDateString } from './dateUtils.js';

// Application state
let currentEditId = null;

/**
 * Initialize the application
 */
async function init() {
    console.log('🚀 Todo List Application starting...');

    // Set minimum date for due date input to today
    document.getElementById('due-date').setAttribute('min', getTodayDateString());

    // Load initial data
    await loadActiveTodos();

    // Setup event listeners
    setupEventListeners();

    console.log('✅ Application initialized successfully');
}

/**
 * Setup all event listeners
 */
function setupEventListeners() {
    // Create todo form submission
    document.getElementById('create-todo-form').addEventListener('submit', handleCreateTodo);

    // Archive toggle
    document.getElementById('toggle-archive').addEventListener('click', handleToggleArchive);

    // Archive actions
    document.getElementById('delete-selected-archived').addEventListener('click', handleDeleteSelected);
    document.getElementById('clear-all-archived').addEventListener('click', handleClearAllArchive);

    // Event delegation for todo items
    document.getElementById('active-todos-container').addEventListener('click', handleTodoAction);
    document.getElementById('archived-todos-container').addEventListener('click', handleArchivedAction);
}

/**
 * Load and render active todos
 */
async function loadActiveTodos() {
    try {
        ui.showLoading();
        const todos = await api.fetchActiveTodos();
        ui.renderActiveTodos(todos);
    } catch (error) {
        console.error('Error loading active todos:', error);
        ui.showError(`Failed to load tasks: ${error.message}`);
    } finally {
        ui.hideLoading();
    }
}

/**
 * Load and render archived todos
 */
async function loadArchivedTodos() {
    try {
        const todos = await api.fetchArchivedTodos();
        ui.renderArchivedTodos(todos);
    } catch (error) {
        console.error('Error loading archived todos:', error);
        ui.showError(`Failed to load archive: ${error.message}`);
    }
}

/**
 * Handle create todo form submission
 */
async function handleCreateTodo(event) {
    event.preventDefault();

    const formData = {
        title: document.getElementById('title').value.trim(),
        description: document.getElementById('description').value.trim(),
        dueDate: document.getElementById('due-date').value
    };

    // Validation
    if (!formData.title) {
        ui.showError('Title is required');
        return;
    }

    if (!formData.dueDate) {
        ui.showError('Due date is required');
        return;
    }

    try {
        ui.showLoading();

        if (currentEditId) {
            // Update existing todo
            await api.updateTodo(currentEditId, formData);
            ui.showSuccess('Task updated successfully!');
            currentEditId = null;
        } else {
            // Create new todo
            await api.createTodo(formData);
            ui.showSuccess('Task created successfully!');
        }

        ui.clearForm();
        await loadActiveTodos();

    } catch (error) {
        console.error('Error saving todo:', error);
        ui.showError(`Failed to save task: ${error.message}`);
    } finally {
        ui.hideLoading();
    }
}

/**
 * Handle todo item actions (checkbox, edit, delete)
 */
async function handleTodoAction(event) {
    const target = event.target;

    // Handle checkbox toggle
    if (target.classList.contains('todo-checkbox')) {
        const id = parseInt(target.dataset.id);
        await handleToggleCompletion(id);
    }

    // Handle edit button
    if (target.classList.contains('edit-btn') || target.closest('.edit-btn')) {
        const button = target.classList.contains('edit-btn') ? target : target.closest('.edit-btn');
        const id = parseInt(button.dataset.id);
        await handleEditTodo(id);
    }

    // Handle delete button
    if (target.classList.contains('delete-btn') || target.closest('.delete-btn')) {
        const button = target.classList.contains('delete-btn') ? target : target.closest('.delete-btn');
        const id = parseInt(button.dataset.id);
        await handleDeleteTodo(id);
    }
}

/**
 * Handle archived todo actions (selection checkboxes)
 */
function handleArchivedAction(event) {
    const target = event.target;

    // Handle selection checkbox
    if (target.classList.contains('archive-checkbox')) {
        ui.updateSelectedCount();
    }
}

/**
 * Toggle completion status of a todo
 */
async function handleToggleCompletion(id) {
    try {
        ui.showLoading();
        await api.toggleCompletion(id);

        // Reload both active and archived
        await loadActiveTodos();

        const archivedContainer = document.getElementById('archived-todos-container');
        if (!archivedContainer.classList.contains('hidden')) {
            await loadArchivedTodos();
        } else {
            // Even if archive is hidden, update the count badge
            const archivedTodos = await api.fetchArchivedTodos();
            document.getElementById('archived-count').textContent = archivedTodos.length;
        }

        ui.showSuccess('Task status updated!');
    } catch (error) {
        console.error('Error toggling completion:', error);
        ui.showError(`Failed to update task: ${error.message}`);
    } finally {
        ui.hideLoading();
    }
}

/**
 * Handle edit todo
 */
async function handleEditTodo(id) {
    try {
        ui.showLoading();
        const todo = await api.fetchTodoById(id);

        // Populate form with todo data
        ui.populateEditForm(todo);

        // Set edit mode
        currentEditId = id;

        // Scroll to form
        document.getElementById('create-section').scrollIntoView({ behavior: 'smooth' });

        // Update button text
        const submitButton = document.querySelector('#create-todo-form button[type="submit"]');
        submitButton.innerHTML = '<span class="btn-icon">💾</span> Update Task';

        ui.showSuccess('Ready to edit task');
    } catch (error) {
        console.error('Error loading todo for edit:', error);
        ui.showError(`Failed to load task: ${error.message}`);
    } finally {
        ui.hideLoading();
    }
}

/**
 * Handle delete todo
 */
async function handleDeleteTodo(id) {
    if (!ui.confirm('Are you sure you want to delete this task?')) {
        return;
    }

    try {
        ui.showLoading();
        await api.deleteTodo(id);
        await loadActiveTodos();
        ui.showSuccess('Task deleted successfully!');
    } catch (error) {
        console.error('Error deleting todo:', error);
        ui.showError(`Failed to delete task: ${error.message}`);
    } finally {
        ui.hideLoading();
    }
}

/**
 * Toggle archive visibility
 */
async function handleToggleArchive() {
    const container = document.getElementById('archived-todos-container');
    const icon = document.getElementById('toggle-icon');
    const text = document.getElementById('toggle-text');

    if (container.classList.contains('hidden')) {
        // Show archive
        await loadArchivedTodos();
        container.classList.remove('hidden');
        icon.textContent = '▲';
        text.textContent = 'Hide Archive';
    } else {
        // Hide archive
        container.classList.add('hidden');
        icon.textContent = '▼';
        text.textContent = 'Show Archive';
    }
}

/**
 * Delete selected archived todos
 */
async function handleDeleteSelected() {
    const ids = ui.getSelectedArchivedIds();

    if (ids.length === 0) {
        return;
    }

    if (!ui.confirm(`Delete ${ids.length} selected task(s) from archive?`)) {
        return;
    }

    try {
        ui.showLoading();
        await api.deleteArchivedByIds(ids);
        await loadArchivedTodos();

        // Reset the selected count after deletion
        ui.updateSelectedCount();

        ui.showSuccess(`${ids.length} task(s) deleted from archive!`);
    } catch (error) {
        console.error('Error deleting selected:', error);
        ui.showError(`Failed to delete tasks: ${error.message}`);
    } finally {
        ui.hideLoading();
    }
}

/**
 * Clear all archived todos
 */
async function handleClearAllArchive() {
    if (!ui.confirm('⚠️ WARNING: This will permanently delete ALL archived tasks. Are you sure?')) {
        return;
    }

    try {
        ui.showLoading();
        await api.deleteAllArchived();
        await loadArchivedTodos();

        // Reset the selected count after clearing all
        ui.updateSelectedCount();

        ui.showSuccess('All archived tasks cleared!');
    } catch (error) {
        console.error('Error clearing archive:', error);
        ui.showError(`Failed to clear archive: ${error.message}`);
    } finally {
        ui.hideLoading();
    }
}

// Initialize app when DOM is ready
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
} else {
    init();
}

