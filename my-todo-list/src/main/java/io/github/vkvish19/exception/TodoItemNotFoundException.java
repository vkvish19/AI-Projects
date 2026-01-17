package io.github.vkvish19.exception;

/**
 * Exception thrown when a TodoItem is not found by its ID
 * This is a RuntimeException that will be handled by the GlobalExceptionHandler
 */
public class TodoItemNotFoundException extends RuntimeException {
    
    /**
     * Constructor with todo item ID
     * 
     * @param id the ID of the todo item that was not found
     */
    public TodoItemNotFoundException(Long id) {
        super("Todo item not found with id: " + id);
    }
    
    /**
     * Constructor with custom message
     * 
     * @param message the custom error message
     */
    public TodoItemNotFoundException(String message) {
        super(message);
    }
    
    /**
     * Constructor with message and cause
     * 
     * @param message the error message
     * @param cause the cause of the exception
     */
    public TodoItemNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}

