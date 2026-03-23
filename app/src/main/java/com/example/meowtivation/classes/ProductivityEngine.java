package com.example.meowtivation.classes;

import android.os.Build;

import androidx.annotation.RequiresApi;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;

// ✅ Remove: import android.os.Build; — not needed anymore

public class ProductivityEngine {

    private Pet pet;
    private TaskManager taskManager;

    public ProductivityEngine(Pet pet, TaskManager taskManager) {
        this.pet = pet;
        this.taskManager = taskManager;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void applyOverduePenalty() {
        Map<String, Task> overdueTasks = taskManager.getOverdueTasks();

        if (overdueTasks.isEmpty()) {
            System.out.println("No overdue tasks. No penalty applied.");
            return;
        }

        int totalOverdueDays = 0;

        for (Task task : overdueTasks.values()) {
            if (task.getDueDate() == null) continue; // ✅ skip null due dates

            // ✅ Remove Build.VERSION check — LocalDateTime works directly on JVM
            long daysOverdue = ChronoUnit.DAYS.between(
                    task.getDueDate(),
                    LocalDateTime.now()
            );

            if (daysOverdue > 0) { // ✅ only count if actually overdue
                System.out.println("Task: " + task.getTitle() + " is " + daysOverdue + " day(s) overdue.");
                totalOverdueDays += daysOverdue;
            }
        }

        int penalty = (int) Math.min(totalOverdueDays, 10);
        pet.loseXP(penalty);

        System.out.println("Total overdue days: " + totalOverdueDays);
        System.out.println("XP penalty applied: -" + penalty);
        System.out.println("Pet state after penalty: " + pet.getState());
    }

    public void updatePetStatus(Map<String, Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            System.out.println("No tasks to update pet status.");
            return;
        }

        int xpGained = taskManager.calculateXP();

        if (xpGained > 0) {
            pet.gainXP(xpGained);
            System.out.println("Pet gained " + xpGained + " XP from completed tasks.");
        }

        pet.updateState();
        System.out.println("Pet status updated: " + pet.getStatus());
    }

    public double calculateCompletionRate() {
        Map<String, Task> allTasks = taskManager.getAllTask();

        if (allTasks.isEmpty()) return 0.0;

        long completedCount = allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        double rate = (double) completedCount / allTasks.size() * 100;
        System.out.println("Completion rate: " + rate + "%");
        return rate;
    }

    // Getters and Setters
    public Pet getPet() { return pet; }
    public TaskManager getTaskManager() { return taskManager; }
    public void setPet(Pet pet) { this.pet = pet; }
    public void setTaskManager(TaskManager taskManager) { this.taskManager = taskManager; }
}
