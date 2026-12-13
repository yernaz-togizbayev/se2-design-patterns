package task1.task.exception;

/**
 *  Exception thrown when task validation fails.
 */
public class TaskValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public TaskValidationException(String message) {
        super(message);
    }
}
