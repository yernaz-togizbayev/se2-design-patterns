package task1.task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

import task1.task.exception.TaskValidationException;
import task1.task.validation.TaskValidator;

/**
 * Represents a task with attributes id, name, description, due date, status and timestamp.
 */
public class Task {
    private static final AtomicInteger count = new AtomicInteger(0);
    private final int id;
    private String name;
    private String description;
    private LocalDate dueDate;
    private TaskStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Private constructor. It never throws: all validation happens in {@link #create}
     * before the object is built, so a Task can only exist in a valid state.
     */
    private Task(int id, String name, String description, LocalDate dueDate) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.dueDate = dueDate;
        this.status = TaskStatus.TODO;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Factory method to create a new Task instance after validating inputs.
     * @param name The task name.
     * @param description The task description.
     * @param dueDate The task due date.
     * @return A new Task instance.
     * @throws TaskValidationException if validation fails.
     */
    public static Task create(String name, String description, LocalDate dueDate) {
        TaskValidator.validateName(name);
        TaskValidator.validateDescription(description);
        TaskValidator.validateDueDate(dueDate);
        int nextId = count.incrementAndGet();
        return new Task(nextId, name.trim(), description == null ? "" : description.trim(), dueDate);
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDate getDueDate() { return dueDate; }
    public TaskStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    /**
     * Updates the task name after validation.
     * @param newName The new task name.
     */
    public void updateName(String newName) {
        TaskValidator.validateName(newName);
        this.name = newName.trim();
        updateLastModified();
    }

    /**
     * Updates the task description after validation.
     * @param newDescription The new task description.
     */
    public void updateDescription(String newDescription) {
        TaskValidator.validateDescription(newDescription);
        this.description = newDescription == null ? "" : newDescription.trim();
        updateLastModified();
    }

    /**
     * Updates the task due date after validation.
     * @param newDueDate The new task due date.
     */
    public void updateDueDate(LocalDate newDueDate) {
        TaskValidator.validateDueDate(newDueDate);
        this.dueDate = newDueDate;
        updateLastModified();
    }

    /**
     * Sets the task status.
     * @param newStatus The new task status.
     */
    public void setStatus(TaskStatus newStatus) {
        if (newStatus == null) {
            throw new TaskValidationException("Status cannot be null");
        }

        this.status = newStatus;
        updateLastModified();
    }

    /**
     * Marks the task as completed.
     */
    public void markCompleted() {
        this.status = TaskStatus.COMPLETED;
        updateLastModified();
    }

    /**
     * Updates the updatedAt timestamp to the current time.
     */
    private void updateLastModified() { this.updatedAt = LocalDateTime.now(); }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", dueDate=" + dueDate +
                ", status=" + status +
                '}';
    }
}
