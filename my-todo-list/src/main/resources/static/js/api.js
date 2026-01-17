/**
 * API Client Module
 * Handles all HTTP requests to the backend REST API
 */

const BASE_URL = '/api/todos';

/**
 * Generic error handler for fetch requests
 */
async function handleResponse(response) {
    if (!response.ok) {
        const error = await response.json().catch(() => ({ message: 'An error occurred' }));
        throw new Error(error.message || `HTTP ${response.status}: ${response.statusText}`);
    }

    // Handle 204 No Content
    if (response.status === 204) {
        return null;
    }

    return response.json();
}

/**
 * Fetch all active (non-completed) todos
 * @returns {Promise<Array>} Array of active todo items
 */
export async function fetchActiveTodos() {
    const response = await fetch(BASE_URL);
    return handleResponse(response);
}

/**
 * Fetch all archived (completed) todos
 * @returns {Promise<Array>} Array of archived todo items
 */
export async function fetchArchivedTodos() {
    const response = await fetch(`${BASE_URL}/archived`);
    return handleResponse(response);
}

/**
 * Fetch a single todo by ID
 * @param {number} id - The todo item ID
 * @returns {Promise<Object>} The todo item
 */
export async function fetchTodoById(id) {
    const response = await fetch(`${BASE_URL}/${id}`);
    return handleResponse(response);
}

/**
 * Create a new todo item
 * @param {Object} data - The todo data {title, description, dueDate}
 * @returns {Promise<Object>} The created todo item
 */
export async function createTodo(data) {
    const response = await fetch(BASE_URL, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(data),
    });
    return handleResponse(response);
}

/**
 * Update an existing todo item
 * @param {number} id - The todo item ID
 * @param {Object} data - The updated data {title, description, dueDate}
 * @returns {Promise<Object>} The updated todo item
 */
export async function updateTodo(id, data) {
    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(data),
    });
    return handleResponse(response);
}

/**
 * Delete a todo item
 * @param {number} id - The todo item ID
 * @returns {Promise<null>}
 */
export async function deleteTodo(id) {
    const response = await fetch(`${BASE_URL}/${id}`, {
        method: 'DELETE',
    });
    return handleResponse(response);
}

/**
 * Toggle the completion status of a todo item
 * @param {number} id - The todo item ID
 * @returns {Promise<Object>} The updated todo item
 */
export async function toggleCompletion(id) {
    const response = await fetch(`${BASE_URL}/${id}/complete`, {
        method: 'PATCH',
    });
    return handleResponse(response);
}

/**
 * Delete all archived todos
 * @returns {Promise<null>}
 */
export async function deleteAllArchived() {
    const response = await fetch(`${BASE_URL}/archived`, {
        method: 'DELETE',
    });
    return handleResponse(response);
}

/**
 * Delete specific archived todos by IDs
 * @param {Array<number>} ids - Array of todo item IDs to delete
 * @returns {Promise<null>}
 */
export async function deleteArchivedByIds(ids) {
    const response = await fetch(`${BASE_URL}/archived/batch`, {
        method: 'DELETE',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(ids),
    });
    return handleResponse(response);
}

