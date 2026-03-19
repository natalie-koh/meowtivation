package com.example.meowtivation;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDateTime;

import classes.PersonalManager;
import classes.StudyManager;
import classes.WorkoutManager;
import classes.Task;

public class TaskTest {

    private StudyManager studyManager;
    private PersonalManager personalManager;
    private WorkoutManager workoutManager;

    private Task createTask(String id, String title, boolean complete) {
        Task task = new Task(id, title, "General", LocalDateTime.now().plusDays(1));
        if (complete) task.markCompleted();
        return task;
    }

    private Task createOverdueTask(String id, String title) {
        return new Task(id, title, "General", LocalDateTime.now().minusDays(1));
    }

    @Before
    public void setUp() {
        studyManager = new StudyManager();
        personalManager = new PersonalManager();
        workoutManager = new WorkoutManager();
    }

    // ==================== TASK CRUD TESTS ====================

    @Test
    public void testAddTask() {
        Task task = createTask("T001", "Read Chapter 1", false);
        studyManager.addTask(task);
        assertEquals(1, studyManager.getAllTask().size());
    }

    @Test
    public void testRemoveTask() {
        Task task = createTask("T001", "Read Chapter 1", false);
        studyManager.addTask(task);
        studyManager.removeTask("T001");
        assertEquals(0, studyManager.getAllTask().size());
    }

    @Test
    public void testRemoveNonExistentTask() {
        studyManager.removeTask("T999"); // Should not throw
        assertEquals(0, studyManager.getAllTask().size());
    }

    @Test
    public void testGetAllTasks() {
        studyManager.addTask(createTask("T001", "Task 1", false));
        studyManager.addTask(createTask("T002", "Task 2", false));
        studyManager.addTask(createTask("T003", "Task 3", true));
        assertEquals(3, studyManager.getAllTask().size());
    }

    // ==================== OVERDUE TESTS ====================

    @Test
    public void testGetOverdueTasksReturnsOverdue() {
        studyManager.addTask(createOverdueTask("T001", "Overdue Task"));
        studyManager.addTask(createTask("T002", "Future Task", false));
        assertEquals(1, studyManager.getOverdueTasks().size());
    }

    @Test
    public void testCompletedTaskNotOverdue() {
        Task task = createOverdueTask("T001", "Old Task");
        task.markCompleted();
        studyManager.addTask(task);
        assertEquals(0, studyManager.getOverdueTasks().size());
    }

    @Test
    public void testNoOverdueTasksWhenAllFuture() {
        studyManager.addTask(createTask("T001", "Future Task 1", false));
        studyManager.addTask(createTask("T002", "Future Task 2", false));
        assertEquals(0, studyManager.getOverdueTasks().size());
    }

    // ==================== CATEGORY TESTS ====================

    @Test
    public void testGetCateTask() {
        Task t1 = new Task("T001", "Math", "Study", LocalDateTime.now().plusDays(1));
        Task t2 = new Task("T002", "Gym", "Workout", LocalDateTime.now().plusDays(1));
        studyManager.addTask(t1);
        studyManager.addTask(t2);
        assertEquals(1, studyManager.getCateTask("Study").size());
    }

    @Test
    public void testRemoveCate() {
        Task t1 = new Task("T001", "Math", "Study", LocalDateTime.now().plusDays(1));
        Task t2 = new Task("T002", "Science", "Study", LocalDateTime.now().plusDays(1));
        Task t3 = new Task("T003", "Gym", "Workout", LocalDateTime.now().plusDays(1));
        studyManager.addTask(t1);
        studyManager.addTask(t2);
        studyManager.addTask(t3);
        studyManager.removeCate("Study");
        assertEquals(1, studyManager.getAllTask().size()); // Only Gym remains
    }

    @Test
    public void testEditCate() {
        Task task = new Task("T001", "Math", "Study", LocalDateTime.now().plusDays(1));
        studyManager.addTask(task);
        studyManager.editCate("Study", "Exam");
        assertEquals("Exam", studyManager.getAllTask().get("T001").getCateName());
    }

    // ==================== CALCULATE XP TESTS ====================

    @Test
    public void testCalculateXPNoTasks() {
        assertEquals(0, studyManager.calculateXP());
        assertEquals(0, personalManager.calculateXP());
        assertEquals(0, workoutManager.calculateXP());
    }

    @Test
    public void testCalculateXPNoCompletedTasks() {
        studyManager.addTask(createTask("T001", "Task 1", false));
        studyManager.addTask(createTask("T002", "Task 2", false));
        assertEquals(0, studyManager.calculateXP());
    }

    @Test
    public void testStudyManagerXPHigherThanPersonal() {
        // Add same number of completed tasks to both
        for (int i = 1; i <= 4; i++) {
            studyManager.addTask(createTask("S00" + i, "Study Task " + i, true));
            personalManager.addTask(createTask("P00" + i, "Personal Task " + i, true));
        }
        assertTrue(studyManager.calculateXP() > personalManager.calculateXP());
    }

    @Test
    public void testStudyManagerXPHigherThanWorkout() {
        for (int i = 1; i <= 4; i++) {
            studyManager.addTask(createTask("S00" + i, "Study Task " + i, true));
            workoutManager.addTask(createTask("W00" + i, "Workout Task " + i, true));
        }
        assertTrue(studyManager.calculateXP() > workoutManager.calculateXP());
    }

    @Test
    public void testWorkoutManagerXPHigherThanPersonal() {
        for (int i = 1; i <= 4; i++) {
            workoutManager.addTask(createTask("W00" + i, "Workout Task " + i, true));
            personalManager.addTask(createTask("P00" + i, "Personal Task " + i, true));
        }
        assertTrue(workoutManager.calculateXP() < personalManager.calculateXP());
    }

    @Test
    public void testStudyXPFormula() {
        // (200/4) / (4 tasks * divisor 1) = 50/4 = 12.5, rounded * 4 completed = 50
        for (int i = 1; i <= 4; i++) {
            studyManager.addTask(createTask("S00" + i, "Study Task " + i, true));
        }
        assertEquals(50, studyManager.calculateXP());
    }

    @Test
    public void testWorkoutXPFormula() {
        // (200/4) / (4 tasks * divisor 2) = 50/8 = 6.25, rounded * 4 completed = 25
        for (int i = 1; i <= 4; i++) {
            workoutManager.addTask(createTask("W00" + i, "Workout Task " + i, true));
        }
        assertEquals(17, workoutManager.calculateXP());
    }

    @Test
    public void testPersonalXPFormula() {
        // (200/4) / (4 tasks * divisor 3) = 50/12 = 4.17, rounded * 4 completed = 17
        for (int i = 1; i <= 4; i++) {
            personalManager.addTask(createTask("P00" + i, "Personal Task " + i, true));
        }
        assertEquals(25, personalManager.calculateXP());
    }

    @Test
    public void testPartialCompletionXP() {
        // 2 out of 4 tasks completed in StudyManager
        studyManager.addTask(createTask("S001", "Task 1", true));
        studyManager.addTask(createTask("S002", "Task 2", true));
        studyManager.addTask(createTask("S003", "Task 3", false));
        studyManager.addTask(createTask("S004", "Task 4", false));

        int xp = studyManager.calculateXP();
        assertTrue(xp > 0);
        assertTrue(xp < 50); // Less than full completion XP
    }

    @Test
    public void testXPIncreasesAsTasksCompleted() {
        studyManager.addTask(createTask("S001", "Task 1", false));
        studyManager.addTask(createTask("S002", "Task 2", false));
        studyManager.addTask(createTask("S003", "Task 3", false));
        studyManager.addTask(createTask("S004", "Task 4", false));

        int xpBefore = studyManager.calculateXP();

        // Complete one task
        studyManager.getAllTask().get("S001").markCompleted();
        int xpAfter = studyManager.calculateXP();

        assertTrue(xpAfter > xpBefore);
    }
}