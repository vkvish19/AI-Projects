package io.github.vkvish19;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot Application class for Todo List application
 *
 * This application provides a REST API for managing todo items
 * with features like:
 * - Create, read, update, delete todo items
 * - Mark items as complete/incomplete
 * - Archive management
 * - Color-coded urgency levels based on due dates
 * - Persistent storage with SQLite database
 */
@SpringBootApplication
public class TodoListApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoListApplication.class, args);
    }
}

