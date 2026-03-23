package com.example.meowtivation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;

import com.example.meowtivation.classes.Pet;
import com.example.meowtivation.classes.ProductivityEngine;
import com.example.meowtivation.classes.StudyManager;
import com.example.meowtivation.classes.Task;
import com.example.meowtivation.classes.WorkoutManager;

public class ProductivityEngineTest {

    private ProductivityEngine engine;
    private Pet pet;
    private StudyManager studyManager;

    private Task createTask(String id, String title, boolean complete) {
        Task task = new Task(id, title, "General", LocalDateTime.now().plusDays(1));
        if (complete) task.markCompleted();
        return task;
    }

    private Task createOverdueTask(String id, String title, int daysOverdue) {
        // daysOverdue = how many days past due date
        return new Task(id, title, "General", LocalDateTime.now().minusDays(daysOverdue));
    }

    @BeforeEach
    void setUp() {
        pet = new Pet("Buddy");
        studyManager = new StudyManager();
        engine = new ProductivityEngine(pet, studyManager);
    }

    // ==================== APPLY OVERDUE PENALTY TESTS ====================

    @Test
    void testNoPenaltyWhenNoOverdueTasks() {
        studyManager.addTask(createTask("T001", "Task 1", false));
        int xpBefore = pet.getXp();
        engine.applyOverduePenalty();
        assertEquals(xpBefore, pet.getXp()); // XP unchanged
    }

    @Test
    void testPenaltyOneDayOverdue() {
        pet.gainXP(50); // Give pet some XP first
        studyManager.addTask(createOverdueTask("T001", "Late Task", 1));
        engine.applyOverduePenalty();
        assertEquals(49, pet.getXp()); // -1 XP for 1 day overdue
    }

    @Test
    void testPenaltyMultipleDaysOverdue() {
        pet.gainXP(50);
        studyManager.addTask(createOverdueTask("T001", "Late Task", 5));
        engine.applyOverduePenalty();
        assertEquals(45, pet.getXp()); // -5 XP for 5 days overdue
    }

    @Test
    void testPenaltyMultipleOverdueTasks() {
        pet.gainXP(50);
        studyManager.addTask(createOverdueTask("T001", "Late Task 1", 3));
        studyManager.addTask(createOverdueTask("T002", "Late Task 2", 4));
        engine.applyOverduePenalty();
        assertEquals(43, pet.getXp()); // -(3+4) = -7 XP
    }

    @Test
    void testPenaltyCappedAtTen() {
        pet.gainXP(50);
        studyManager.addTask(createOverdueTask("T001", "Very Late Task 1", 7));
        studyManager.addTask(createOverdueTask("T002", "Very Late Task 2", 8));
        engine.applyOverduePenalty();
        assertEquals(40, pet.getXp()); // capped at -10 XP even though 15 days overdue
    }

    @Test
    void testPenaltyExactlyTenDays() {
        pet.gainXP(50);
        studyManager.addTask(createOverdueTask("T001", "Late Task", 10));
        engine.applyOverduePenalty();
        assertEquals(40, pet.getXp()); // exactly -10 XP
    }

    @Test
    void testXPNeverGoesBelowZero() {
        pet.gainXP(3); // Only 3 XP
        studyManager.addTask(createOverdueTask("T001", "Late Task", 10));
        engine.applyOverduePenalty();
        assertEquals(0, pet.getXp()); // XP floors at 0, not negative
    }

    @Test
    void testCompletedTaskNotPenalized() {
        pet.gainXP(50);
        Task completedOverdue = createOverdueTask("T001", "Done Late Task", 5);
        completedOverdue.markCompleted(); // Completed so not overdue
        studyManager.addTask(completedOverdue);
        engine.applyOverduePenalty();
        assertEquals(50, pet.getXp()); // No penalty for completed tasks
    }

    // ==================== UPDATE PET STATUS TESTS ====================

    @Test
    void testUpdatePetStatusWithCompletedTasks() {
        studyManager.addTask(createTask("T001", "Task 1", true));
        studyManager.addTask(createTask("T002", "Task 2", true));
        studyManager.addTask(createTask("T003", "Task 3", true));
        studyManager.addTask(createTask("T004", "Task 4", true));

        int xpBefore = pet.getXp();
        engine.updatePetStatus(studyManager.getAllTask());
        assertTrue(pet.getXp() > xpBefore); // XP should increase
    }

    @Test
    void testUpdatePetStatusNoTasks() {
        int xpBefore = pet.getXp();
        engine.updatePetStatus(studyManager.getAllTask());
        assertEquals(xpBefore, pet.getXp()); // XP unchanged
    }

    @Test
    void testUpdatePetStatusUpdatesState() {
        for (int i = 1; i <= 4; i++) {
            studyManager.addTask(createTask("T00" + i, "Task " + i, true));
        }
        engine.updatePetStatus(studyManager.getAllTask());
        assertNotNull(pet.getState()); // State should be updated
    }

    // ==================== CALCULATE COMPLETION RATE TESTS ====================

    @Test
    void testCompletionRateNoTasks() {
        assertEquals(0.0, engine.calculateCompletionRate()); // 0% if no tasks
    }

    @Test
    void testCompletionRateAllCompleted() {
        studyManager.addTask(createTask("T001", "Task 1", true));
        studyManager.addTask(createTask("T002", "Task 2", true));
        studyManager.addTask(createTask("T003", "Task 3", true));
        studyManager.addTask(createTask("T004", "Task 4", true));
        assertEquals(100.0, engine.calculateCompletionRate()); // 100%
    }

    @Test
    void testCompletionRateNoneCompleted() {
        studyManager.addTask(createTask("T001", "Task 1", false));
        studyManager.addTask(createTask("T002", "Task 2", false));
        assertEquals(0.0, engine.calculateCompletionRate()); // 0%
    }

    @Test
    void testCompletionRateHalfCompleted() {
        studyManager.addTask(createTask("T001", "Task 1", true));
        studyManager.addTask(createTask("T002", "Task 2", true));
        studyManager.addTask(createTask("T003", "Task 3", false));
        studyManager.addTask(createTask("T004", "Task 4", false));
        assertEquals(50.0, engine.calculateCompletionRate()); // 50%
    }

    @Test
    void testCompletionRateOneOutOfFour() {
        studyManager.addTask(createTask("T001", "Task 1", true));
        studyManager.addTask(createTask("T002", "Task 2", false));
        studyManager.addTask(createTask("T003", "Task 3", false));
        studyManager.addTask(createTask("T004", "Task 4", false));
        assertEquals(25.0, engine.calculateCompletionRate()); // 25%
    }

    // ==================== GETTERS AND SETTERS TESTS ====================

    @Test
    void testGetPet() {
        assertEquals(pet, engine.getPet());
    }

    @Test
    void testGetTaskManager() {
        assertEquals(studyManager, engine.getTaskManager());
    }

    @Test
    void testSetPet() {
        Pet newPet = new Pet("Luna");
        engine.setPet(newPet);
        assertEquals("Luna", engine.getPet().getName());
    }

    @Test
    void testSetTaskManager() {
        WorkoutManager workoutManager = new WorkoutManager();
        engine.setTaskManager(workoutManager);
        assertEquals(workoutManager, engine.getTaskManager());
    }
}
