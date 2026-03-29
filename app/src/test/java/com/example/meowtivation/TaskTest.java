package com.example.meowtivation;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

import com.example.meowtivation.classes.Task;

public class TaskTest {

    private Task task;
    private LocalDateTime futureDate;
    private LocalDateTime pastDate;

    @BeforeEach
    void setUp() {
        futureDate = LocalDateTime.now().plusDays(7);
        pastDate = LocalDateTime.now().minusDays(1);
        task = new Task("T001", "Read Chapter 1", "Study", futureDate);
    }

    // ==================== CONSTRUCTOR TESTS ====================

    @Test
    void testTaskInitialization() {
        assertEquals("T001", task.getTaskId());
        assertEquals("Read Chapter 1", task.getTitle());
        assertEquals("Study", task.getCateName());
        assertEquals(futureDate, task.getDueDate());
        assertFalse(task.isComplete());
    }

    @Test
    void testTaskInitiallyNotComplete() {
        assertFalse(task.isComplete());
    }

    @Test
    void testTaskWithNullDueDate() {
        Task nullDateTask = new Task("T002", "No Deadline", "Personal", null);
        assertNull(nullDateTask.getDueDate());
        assertFalse(nullDateTask.isOverdue());
    }

    // ==================== EDIT TASK TESTS ====================

    @Test
    void testEditTaskTitle() {

        task.editTask("Read Chapter 2", "Study", futureDate);
        assertEquals("Read Chapter 2", task.getTitle());
    }

    @Test
    void testEditTaskCateName() {
        task.editTask("Read Chapter 1", "Exam", futureDate);
        assertEquals("Exam", task.getCateName());
    }

    @Test
    void testEditTaskDueDate() {
        LocalDateTime newDate = LocalDateTime.now().plusDays(14);
        task.editTask("Read Chapter 1", "Study", newDate);
        assertEquals(newDate, task.getDueDate());
    }

    @Test
    void testEditTaskAllFields() {
        LocalDateTime newDate = LocalDateTime.now().plusDays(3);
        task.editTask("New Title", "Workout", newDate);
        assertEquals("New Title", task.getTitle());
        assertEquals("Workout", task.getCateName());
        assertEquals(newDate, task.getDueDate());
    }

    @Test
    void testEditTaskDoesNotChangeId() {
        task.editTask("New Title", "New Category", futureDate);
        assertEquals("T001", task.getTaskId());
    }

    @Test
    void testEditTaskDoesNotChangeCompleteStatus() {
        task.markCompleted();
        task.editTask("New Title", "Study", futureDate);
        assertTrue(task.isComplete());
    }

    // ==================== MARK COMPLETED TESTS ====================

    @Test
    void testMarkCompleted() {
        boolean result = task.markCompleted();
        assertTrue(result);
        assertTrue(task.isComplete());
    }

    @Test
    void testMarkCompletedReturnTrue() {
        assertTrue(task.markCompleted());
    }

    @Test
    void testMarkCompletedTwiceStaysComplete() {
        task.markCompleted();
        task.markCompleted();
        assertTrue(task.isComplete());
    }

    // ==================== IS OVERDUE TESTS ====================

    @Test
    void testNotOverdueWhenFutureDate() {
        assertFalse(task.isOverdue());
    }

    @Test
    void testOverdueWhenPastDueDate() {
        Task overdueTask = new Task("T003", "Overdue Task", "Study", pastDate);
        assertTrue(overdueTask.isOverdue());
    }

    @Test
    void testNotOverdueWhenCompleted() {
        Task overdueTask = new Task("T004", "Done Task", "Study", pastDate);
        overdueTask.markCompleted();
        assertFalse(overdueTask.isOverdue());
    }

    @Test
    void testNotOverdueWithNullDate() {
        Task noDateTask = new Task("T005", "No Date Task", "Study", null);
        assertFalse(noDateTask.isOverdue());
    }

    @Test
    void testOverdueBecomesNotOverdueAfterCompletion() {
        Task overdueTask = new Task("T006", "Late Task", "Study", pastDate);
        assertTrue(overdueTask.isOverdue());
        overdueTask.markCompleted();
        assertFalse(overdueTask.isOverdue());
    }

    // ==================== SETTERS TESTS ====================

    @Test
    void testSetTitle() {
        task.setTitle("Updated Title");
        assertEquals("Updated Title", task.getTitle());
    }

    @Test
    void testSetCateName() {
        task.setCateName("Workout");
        assertEquals("Workout", task.getCateName());
    }

    @Test
    void testSetDueDate() {
        LocalDateTime newDate = LocalDateTime.now().plusDays(10);
        task.setDueDate(newDate);
        assertEquals(newDate, task.getDueDate());
    }

    @Test
    void testSetDueDateToNull() {
        task.setDueDate(null);
        assertNull(task.getDueDate());
        assertFalse(task.isOverdue());
    }
}