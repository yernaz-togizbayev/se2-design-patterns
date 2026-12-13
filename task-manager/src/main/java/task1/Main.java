package task1;

import java.time.LocalDate;
import java.util.logging.Level;
import java.util.logging.Logger;

import task1.manager.TaskManager;
import task1.task.Task;
import task1.task.TaskStatus;
import task1.task.exception.TaskNotFoundException;
import task1.task.exception.TaskValidationException;

/**
 * Small demonstration entry point showing normal use of the TaskManager
 * and graceful handling of every validation rule and of missing tasks.
 */
public final class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {}

    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        LocalDate today = LocalDate.now();

        // 1. Normal use: five valid tasks, two of them completed.
        Task groceries = manager.addTask("Buy groceries", "Milk, bread, eggs", today.plusDays(1));
        Task report = manager.addTask("Write report", "SE2 worksheet, tasks 1 and 2", today.plusDays(7));
        manager.addTask("Call Dr. Smith", "Ask about results (blood test) and costs 10-20%", today.plusDays(2));
        manager.addTask("Pay rent", "", today.plusDays(3));
        manager.addTask("Plan weekend trip", "Check train times and book hotel", today.plusDays(10));
        manager.markCompleted(groceries.getId());
        manager.updateTask(report.getId(), null, null, null, TaskStatus.COMPLETED);

        // 2. Every validation rule, each rejected with TaskValidationException.
        expectRejected("name null", () -> manager.addTask(null, "", today));
        expectRejected("name blank", () -> manager.addTask("   ", "", today));
        expectRejected("name too long", () -> manager.addTask("A".repeat(51), "", today));
        expectRejected("name XSS", () -> manager.addTask("<script>alert(1)</script>", "", today));
        expectRejected("name SQL injection", () -> manager.addTask("x'; DROP TABLE tasks; --", "", today));
        expectRejected("name starts with punctuation", () -> manager.addTask("-Task", "", today));

        expectRejected("description too long", () -> manager.addTask("Task", "A".repeat(1001), today));
        expectRejected("description control chars", () -> manager.addTask("Task", "bad\u0007text", today));
        expectRejected("description forbidden chars", () -> manager.addTask("Task", "1' OR '1'='1", today));
        expectRejected("description HTML tag", () -> manager.addTask("Task", "<img src=x onerror=alert(1)>", today));
        expectRejected("description SQL comment", () -> manager.addTask("Task", "harmless -- comment", today));
        expectRejected("description javascript URI", () -> manager.addTask("Task", "see JavaScript:alert(1)", today));

        expectRejected("due date null", () -> manager.addTask("Task", "", null));
        expectRejected("due date in the past", () -> manager.addTask("Task", "", today.minusDays(1)));

        expectRejected("update with blank name", () -> manager.updateTask(groceries.getId(), " ", null, null, null));
        expectRejected("update with past due date", () -> manager.updateTask(groceries.getId(), null, null, today.minusDays(1), null));
        expectRejected("search with null substring", () -> manager.searchByName(null));
        expectRejected("search with null status", () -> manager.searchByStatus(null));

        // 3. Access to non-existent tasks is handled gracefully as well.
        try {
            manager.markCompleted(9999);
        } catch (TaskNotFoundException e) {
            LOGGER.log(Level.INFO, () -> "Lookup failed as expected: " + e.getMessage());
        }

        // 4. Search and display.
        LOGGER.log(Level.INFO, () -> "Open tasks: " + manager.countByStatus(TaskStatus.TODO) + ", completed: " + manager.countByStatus(TaskStatus.COMPLETED));
        LOGGER.log(Level.INFO, () -> "Due within 3 days: " + manager.searchDueBefore(today.plusDays(3)).size());
        LOGGER.log(Level.INFO, () -> "Matching 'plan': " + manager.searchByName("plan").size());
        manager.displayTasks();
    }

    /**
     * Runs an action that is expected to be rejected with a TaskValidationException
     * and logs the outcome instead of letting the exception terminate the program.
     * @param label A short description of the invalid input being tried.
     * @param action The action to run.
     */
    private static void expectRejected(String label, Runnable action) {
        try {
            action.run();
            LOGGER.log(Level.SEVERE, () -> "UNEXPECTED: '" + label + "' was accepted");
        } catch (TaskValidationException e) {
            LOGGER.log(Level.INFO, () -> "Rejected as expected (" + label + "): " + e.getMessage());
        }
    }
}
