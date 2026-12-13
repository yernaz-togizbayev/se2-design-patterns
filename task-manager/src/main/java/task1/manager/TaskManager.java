package task1.manager;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import task1.task.Task;
import task1.task.TaskStatus;
import task1.task.exception.TaskNotFoundException;
import task1.task.exception.TaskValidationException;
import task1.task.validation.TaskValidator;

/**
 * Manages a collection of tasks: add, update, search, list, display and remove.
 */
public class TaskManager {
    private static final Logger LOGGER = Logger.getLogger(TaskManager.class.getName());

    private final Map<Integer, Task> tasks = new HashMap<>();

    /**
     * Adds a new task to the manager.
     * @param name The task name.
     * @param description The task description.
     * @param dueDate The task due date.
     * @return The created Task.
     * @throws TaskValidationException if validation fails.
     */
    public Task addTask(String name, String description, LocalDate dueDate) {
        try {
            Task task = Task.create(name, description, dueDate);
            tasks.put(task.getId(), task);
            LOGGER.log(Level.INFO, () -> "Added task " + task.getId() + " (" + task.getName() + ")");
            return task;
        } catch (TaskValidationException e) {
            LOGGER.log(Level.WARNING, () -> "Rejected new task: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Retrieves a task by its ID.
     * @param id The task ID.
     * @return The Task with the specified ID.
     * @throws TaskNotFoundException if the task is not found.
     */
    public Task getTask(int id) {
        Task task = tasks.get(id);

        if (task == null) {
            LOGGER.log(Level.WARNING, () -> "Task not found: " + id);
            throw new TaskNotFoundException("Task not found: " + id);
        }

        return task;
    }

    /**
     * Updates an existing task's attributes. Any argument passed as null keeps the
     * current value, so this method cannot clear a description; pass an empty
     * string for that. If validation fails no attribute of the task is changed.
     * @param id The task ID.
     * @param newName The new name (null to keep unchanged).
     * @param newDescription The new description (null to keep unchanged).
     * @param newDueDate The new due date (null to keep unchanged).
     * @param newStatus The new status (null to keep unchanged).
     * @throws TaskNotFoundException if the task is not found.
     * @throws TaskValidationException if validation fails.
     */
    public void updateTask(int id, String newName, String newDescription, LocalDate newDueDate, TaskStatus newStatus) {
        Task task = getTask(id);

        // Validate every new value first so a failing one leaves the task untouched.
        try {
            if (newName != null) {
                TaskValidator.validateName(newName);
            }
            if (newDescription != null) {
                TaskValidator.validateDescription(newDescription);
            }
            if (newDueDate != null) {
                TaskValidator.validateDueDate(newDueDate);
            }
        } catch (TaskValidationException e) {
            LOGGER.log(Level.WARNING, () -> "Rejected update of task " + id + ": " + e.getMessage());
            throw e;
        }

        if (newName != null) {
            task.updateName(newName);
        }
        if (newDescription != null) {
            task.updateDescription(newDescription);
        }
        if (newDueDate != null) {
            task.updateDueDate(newDueDate);
        }
        if (newStatus != null) {
            task.setStatus(newStatus);
        }

        LOGGER.log(Level.INFO, () -> "Updated task " + id);
    }

    /**
     * Searches tasks by name substring (case-insensitive).
     * @param substring The substring to search for.
     * @return A list of matching tasks sorted by due date.
     * @throws TaskValidationException if the substring is null.
     */
    public List<Task> searchByName(String substring) {
        if (substring == null) {
            throw new TaskValidationException("Search substring cannot be null");
        }

        String substringToLower = substring.toLowerCase().trim();
        return tasks.values().stream()
                .filter(task -> task.getName().toLowerCase().contains(substringToLower))
                .sorted(Comparator.comparing(Task::getDueDate))
                .collect(Collectors.toList());
    }

    /**
     * Searches tasks by their status.
     * @param status The status to search for.
     * @return A list of matching tasks sorted by due date.
     * @throws TaskValidationException if the status is null.
     */
    public List<Task> searchByStatus(TaskStatus status) {
        if (status == null) {
            throw new TaskValidationException("Status cannot be null");
        }

        return tasks.values().stream()
                .filter(task -> task.getStatus() == status)
                .sorted(Comparator.comparing(Task::getDueDate))
                .collect(Collectors.toList());
    }

    /**
     * Searches tasks due before or on a specific date.
     * @param date The due date to compare.
     * @return A list of matching tasks sorted by due date.
     * @throws TaskValidationException if the date is null.
     */
    public List<Task> searchDueBefore(LocalDate date) {
        if (date == null) {
            throw new TaskValidationException("Date cannot be null");
        }

        return tasks.values().stream()
                .filter(task -> !task.getDueDate().isAfter(date))
                .sorted(Comparator.comparing(Task::getDueDate))
                .collect(Collectors.toList());
    }

    /**
     * Lists all tasks sorted by due date.
     * @return A list of all tasks.
     */
    public List<Task> listAllTasks() {
        return tasks.values().stream()
                .sorted(Comparator.comparing(Task::getDueDate))
                .collect(Collectors.toList());
    }

    /**
     * Builds a human-readable, line-per-task listing of all tasks sorted by due date.
     * @return The formatted listing, or a placeholder text if there are no tasks.
     */
    public String formatAllTasks() {
        List<Task> allTasks = listAllTasks();

        if (allTasks.isEmpty()) {
            return "No tasks.";
        }

        StringBuilder sb = new StringBuilder();
        for (Task task : allTasks) {
            sb.append(String.format("[%s] #%d %-20s due %s  %s%n",
                    task.getStatus() == TaskStatus.COMPLETED ? "x" : " ",
                    task.getId(), task.getName(), task.getDueDate(), task.getDescription()));
        }
        return sb.toString();
    }

    /**
     * Displays all tasks on standard output.
     */
    public void displayTasks() {
        System.out.print(formatAllTasks());
        LOGGER.log(Level.INFO, () -> "Displayed " + tasks.size() + " task(s)");
    }

    /**
     * Marks a task as completed.
     * @param id The task ID.
     * @throws TaskNotFoundException if the task is not found.
     */
    public void markCompleted(int id) {
        Task task = getTask(id);
        task.markCompleted();
        LOGGER.log(Level.INFO, () -> "Marked task completed: " + id);
    }

    /**
     * Removes a task by its ID.
     * @param id The task ID.
     * @return true if the task was removed, false if not found.
     */
    public boolean removeTask(int id) {
        Task removed = tasks.remove(id);

        if (removed != null) {
            LOGGER.log(Level.INFO, () -> "Removed task " + id);
            return true;
        }

        LOGGER.log(Level.WARNING, () -> "Attempted to remove non-existent task " + id);
        return false;
    }

    /**
     * Counts tasks by their status.
     * @param status The status to count.
     * @return The count of tasks with the specified status.
     * @throws TaskValidationException if the status is null.
     */
    public long countByStatus(TaskStatus status) {
        if (status == null) {
            throw new TaskValidationException("Status cannot be null");
        }

        return tasks.values().stream().filter(task -> task.getStatus() == status).count();
    }
}
