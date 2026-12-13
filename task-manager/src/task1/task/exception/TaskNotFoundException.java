package task1.task.exception;

/**
 * Exception thrown when a task is not found by id.
 */
public class TaskNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public TaskNotFoundException(String message) {
        super(message);
    }
}
