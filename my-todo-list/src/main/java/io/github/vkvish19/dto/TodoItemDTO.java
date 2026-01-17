package io.github.vkvish19.dto;

import io.github.vkvish19.enums.UrgencyLevel;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data Transfer Object for TodoItem
 * Used for API responses, includes calculated fields like urgencyLevel and daysUntilDue
 */
public class TodoItemDTO {

    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private Boolean completed;
    private LocalDateTime completedDate;
    private UrgencyLevel urgencyLevel;  // Calculated field
    private Long daysUntilDue;           // Calculated field
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    // Constructors

    public TodoItemDTO() {
    }

    public TodoItemDTO(Long id, String title, String description, LocalDate dueDate,
                       Boolean completed, LocalDateTime completedDate,
                       UrgencyLevel urgencyLevel, Long daysUntilDue,
                       LocalDateTime createdDate, LocalDateTime updatedDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.completed = completed;
        this.completedDate = completedDate;
        this.urgencyLevel = urgencyLevel;
        this.daysUntilDue = daysUntilDue;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDateTime completedDate) {
        this.completedDate = completedDate;
    }

    public UrgencyLevel getUrgencyLevel() {
        return urgencyLevel;
    }

    public void setUrgencyLevel(UrgencyLevel urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }

    public Long getDaysUntilDue() {
        return daysUntilDue;
    }

    public void setDaysUntilDue(Long daysUntilDue) {
        this.daysUntilDue = daysUntilDue;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }

    // equals, hashCode, toString

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TodoItemDTO that = (TodoItemDTO) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TodoItemDTO{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", dueDate=" + dueDate +
                ", completed=" + completed +
                ", urgencyLevel=" + urgencyLevel +
                ", daysUntilDue=" + daysUntilDue +
                '}';
    }
}

