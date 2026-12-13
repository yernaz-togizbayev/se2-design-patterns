package task1.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import task1.manager.TaskManager;
import task1.task.Task;
import task1.task.TaskStatus;
import task1.task.exception.TaskNotFoundException;
import task1.task.exception.TaskValidationException;

class TaskManagerTest {
    private TaskManager taskManager;

    @BeforeEach
    void setUp() { taskManager = new TaskManager(); }

    @Test
    void testAddTaskSuccess() {
        Task task = taskManager.addTask("Task", "Description", LocalDate.now().plusDays(1));
        assertEquals("Task", task.getName(), "Name mismatch");
        assertTrue(task.getId() > 0, "Id should be positive");
    }

    @Test
    void testListAll() {
        taskManager.addTask("Task1", "Description1", LocalDate.now().plusDays(1));
        taskManager.addTask("Task2", "Description2", LocalDate.now().plusDays(2));
        taskManager.addTask("Task3", "Description3", LocalDate.now().plusDays(3));
        taskManager.addTask("Task4", "Description4", LocalDate.now().plusDays(4));
        taskManager.addTask("Task5", "Description5", LocalDate.now().plusDays(5));

        assertEquals(5, taskManager.listAllTasks().size(), "Should list five tasks");
    }

    @Test
    void testSearchByName() {
        taskManager.addTask("Task1", "", LocalDate.now().plusDays(1));
        taskManager.addTask("Task2", "", LocalDate.now().plusDays(2));
        taskManager.addTask("New",   "", LocalDate.now().plusDays(3));

        List<Task> found = taskManager.searchByName("task");

        assertEquals(2, found.size(), "Search should return two");
        assertEquals("Task1", found.get(0).getName(), "Name mismatch");
        assertEquals("Task2", found.get(1).getName(), "Name mismatch");
    }

    @Test
    void testSearchByStatus() {
        taskManager.addTask("Task1", "", LocalDate.now().plusDays(1));
        taskManager.addTask("Task2", "", LocalDate.now().plusDays(1));
        taskManager.addTask("Task3", "", LocalDate.now().plusDays(1));

        List<Task> todoTasks = taskManager.searchByStatus(TaskStatus.TODO);
        assertEquals(3, todoTasks.size(), "Initial status should be TODO");
        assertEquals(0, taskManager.searchByStatus(TaskStatus.COMPLETED).size());

        taskManager.markCompleted(todoTasks.get(0).getId());
        taskManager.markCompleted(todoTasks.get(2).getId());
        List<Task> completedTasks = taskManager.searchByStatus(TaskStatus.COMPLETED);
        assertEquals(1, taskManager.searchByStatus(TaskStatus.TODO).size(), "One TODO tasks left");
        assertEquals(2, completedTasks.size(), "Completed size");
    }

    @Test
    void testMarkCompleted() {
        Task task = taskManager.addTask("Task", "", LocalDate.now().plusDays(1));
        assertEquals(TaskStatus.TODO, taskManager.getTask(task.getId()).getStatus(), "Initial status should be TODO");

        taskManager.markCompleted(task.getId());
        assertEquals(TaskStatus.COMPLETED, taskManager.getTask(task.getId()).getStatus(), "Status should be completed");
    }

    @Test
    void testUpdateTask() {
        Task task = taskManager.addTask("Task", "", LocalDate.now().plusDays(1));

        taskManager.updateTask(task.getId(), "New Name", null, null, null);
        assertEquals("New Name", taskManager.getTask(task.getId()).getName(), "Update name failed");

        taskManager.updateTask(task.getId(), null, "New Description", null, null);
        assertEquals("New Description", taskManager.getTask(task.getId()).getDescription(), "Update description failed");

        taskManager.updateTask(task.getId(), null, null, LocalDate.now().plusDays(5), null);
        assertEquals(LocalDate.now().plusDays(5), taskManager.getTask(task.getId()).getDueDate(), "Update due date failed");

        taskManager.updateTask(task.getId(), null, null, null, TaskStatus.COMPLETED);
        assertEquals(TaskStatus.COMPLETED, taskManager.getTask(task.getId()).getStatus(), "Update task status failed");

        taskManager.updateTask(task.getId(), "Final Name", "Final Description", LocalDate.now().plusDays(10), TaskStatus.TODO);
        Task updatedTask = taskManager.getTask(task.getId());
        assertEquals("Final Name", updatedTask.getName(), "Final name mismatch");
        assertEquals("Final Description", updatedTask.getDescription(), "Final description mismatch");
        assertEquals(LocalDate.now().plusDays(10), updatedTask.getDueDate(), "Final due date mismatch");
        assertEquals(TaskStatus.TODO, updatedTask.getStatus(), "Final status mismatch");
    }

    @Test
    void testRemoveTask() {
        Task task = taskManager.addTask("Task", "", LocalDate.now().plusDays(1));
        boolean removed = taskManager.removeTask(task.getId());
        assertTrue(removed, "Remove should return true");
        assertThrows(TaskNotFoundException.class, () -> taskManager.getTask(task.getId()), "Should not find removed task");
    }

    @Test
    void testRemoveTaskNotFound() {
        boolean removed = taskManager.removeTask(1);
        assertFalse(removed, "Remove should return false");
    }

    @Test
    void testSearchDueBefore() {
        Task task = taskManager.addTask("A", "", LocalDate.now().plusDays(1));
        taskManager.addTask("B", "", LocalDate.now().plusDays(2));
        List<Task> result = taskManager.searchDueBefore(LocalDate.now().plusDays(1));
        assertEquals(1, result.size(), "Should include tasks due on boundary date only");
        assertEquals(task.getId(), result.get(0).getId(), "Boundary task mismatch");
    }

    @Test
    void testCountByStatus() {
        taskManager.addTask("A", "", LocalDate.now().plusDays(1));
        Task b = taskManager.addTask("B", "", LocalDate.now().plusDays(2));
        taskManager.markCompleted(b.getId());
        long todoCount = taskManager.countByStatus(TaskStatus.TODO);
        long completedCount = taskManager.countByStatus(TaskStatus.COMPLETED);
        assertEquals(1L, completedCount, "Completed count mismatch");
        assertEquals(1L, todoCount, "TODO count mismatch");
    }

    @Test
    void testSearchByNameNonExistentTask() {
        Task foundTask = taskManager.searchByName("NonExistentTask").stream().findFirst().orElse(null);
        assertNull(foundTask);
    }

    @Test
    void testRemoveInvalidIndex() {
        Task task = taskManager.addTask("Task1", "Description", LocalDate.now());
        assertFalse(taskManager.removeTask(task.getId() + 1), "Removing non-existent task should return false");
        assertFalse(taskManager.removeTask(-1), "Removing negative id should return false");
        assertEquals(1, taskManager.listAllTasks().size(), "Existing task must remain");
    }

    @Test
    void testTaskNameTooLong() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("A".repeat(51), "Description", LocalDate.now().plusDays(1)));
    }

    @Test
    void testTaskNameEmpty() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("", "Description", LocalDate.now().plusDays(1)));
    }

    @Test
    void testTaskNameNull() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask(null, "Description", LocalDate.now().plusDays(1)));
    }

    @Test
    void testValidNullDescription() {
        Task task = taskManager.addTask("Task", null, LocalDate.now().plusDays(1));
        assertEquals("", task.getDescription(), "Description should default to empty string");
    }

    @Test
    void testDescriptionTooLong() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("Task", "A".repeat(1001), LocalDate.now().plusDays(1)));
    }

    @Test
    void testDueDateNull() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("Task", "Description", null));
    }

    @Test
    void testDueDateInvalidPast() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("Task", "Description", LocalDate.now().minusDays(1)));
    }

    @Test
    void testGetTaskNotFound() {
        assertThrows(TaskNotFoundException.class, () -> taskManager.getTask(9999));
    }

    @Test
    void testUpdateTaskNotFound() {
        assertThrows(TaskNotFoundException.class, () -> taskManager.updateTask(9999, "Name", null, null, null));
    }

    @Test
    void testMarkCompletedNotFound() {
        assertThrows(TaskNotFoundException.class, () -> taskManager.markCompleted(9999));
    }

    @Test
    void testUpdateTaskInvalidValuesLeaveTaskUnchanged() {
        Task task = taskManager.addTask("Task", "Description", LocalDate.now().plusDays(1));

        assertThrows(TaskValidationException.class, () -> taskManager.updateTask(task.getId(), "   ", null, null, null));
        assertThrows(TaskValidationException.class, () -> taskManager.updateTask(task.getId(), null, null, LocalDate.now().minusDays(1), null));

        Task unchanged = taskManager.getTask(task.getId());
        assertEquals("Task", unchanged.getName(), "Name must be unchanged after failed update");
        assertEquals(LocalDate.now().plusDays(1), unchanged.getDueDate(), "Due date must be unchanged after failed update");
    }

    @Test
    void testUpdateTaskIsAtomic() {
        Task task = taskManager.addTask("Task", "Description", LocalDate.now().plusDays(1));

        // Valid name and description combined with an invalid due date: nothing may change.
        assertThrows(TaskValidationException.class, () -> taskManager.updateTask(task.getId(), "New Name", "New Description", LocalDate.now().minusDays(1), TaskStatus.COMPLETED));

        Task unchanged = taskManager.getTask(task.getId());
        assertEquals("Task", unchanged.getName(), "Name must not be applied when a later field fails");
        assertEquals("Description", unchanged.getDescription(), "Description must not be applied when a later field fails");
        assertEquals(TaskStatus.TODO, unchanged.getStatus(), "Status must not be applied when a later field fails");
    }

    @Test
    void testSearchWithNullArguments() {
        assertThrows(TaskValidationException.class, () -> taskManager.searchByName(null));
        assertThrows(TaskValidationException.class, () -> taskManager.searchByStatus(null));
        assertThrows(TaskValidationException.class, () -> taskManager.searchDueBefore(null));
        assertThrows(TaskValidationException.class, () -> taskManager.countByStatus(null));
    }

    @Test
    void testTaskNameRejectsScriptInjection() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("<script>alert(1)</script>", "", LocalDate.now().plusDays(1)));
    }

    @Test
    void testTaskNameRejectsSqlInjection() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("x'; DROP TABLE tasks; --", "", LocalDate.now().plusDays(1)));
    }

    @Test
    void testDescriptionRejectsInjection() {
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("Task", "<img src=x onerror=alert(1)>", LocalDate.now().plusDays(1)));
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("Task", "1' OR '1'='1", LocalDate.now().plusDays(1)));
        assertThrows(TaskValidationException.class, () -> taskManager.addTask("Task", "harmless -- but a SQL comment", LocalDate.now().plusDays(1)));
    }

    @Test
    void testDescriptionAcceptsNormalPunctuation() {
        Task task = taskManager.addTask("Call Dr. Smith", "Ask about: results (blood test), 2nd opinion & costs 10-20%!", LocalDate.now().plusDays(1));
        assertEquals("Call Dr. Smith", task.getName());
    }

    @Test
    void testFormatAllTasks() {
        assertEquals("No tasks.", taskManager.formatAllTasks(), "Empty manager should print placeholder");

        Task a = taskManager.addTask("Alpha", "first", LocalDate.now().plusDays(1));
        taskManager.addTask("Beta", "second", LocalDate.now().plusDays(2));
        taskManager.markCompleted(a.getId());

        String output = taskManager.formatAllTasks();
        String[] lines = output.split(System.lineSeparator());
        assertEquals(2, lines.length, "One line per task");
        assertTrue(lines[0].startsWith("[x]") && lines[0].contains("Alpha"), "Completed task first, marked with [x]");
        assertTrue(lines[1].startsWith("[ ]") && lines[1].contains("Beta"), "Open task marked with [ ]");
    }
}
