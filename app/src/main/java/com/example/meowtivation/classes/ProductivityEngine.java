package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;
import com.example.meowtivation.classes.TaskManager;

import android.os.Build;

import androidx.annotation.RequiresApi;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

// ✅ Remove: import android.os.Build; — not needed anymore

public class ProductivityEngine {

    private Pet pet;
    private TaskManager taskManager;

    public ProductivityEngine(Pet pet, TaskManager taskManager) {
        this.pet = pet;
        this.taskManager = taskManager;
    }

    public static void loadPet(Pet pet, String userId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Pet")
                .whereEqualTo("userId", userId)
                .limit(1)  // assume 1 Pet per user
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        // single document case
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                        Pet p = document.toObject(Pet.class);

                        pet.setPetId(p.getpetId());
                        pet.setLevel(p.getLevel());
                        pet.setXp(p.getXp());
                        pet.setState(p.getState());
                        pet.setUserId(userId);
                        System.out.println("Funny u give me prob");
                        System.out.println(userId);

                    } else {
                        pet.setLevel(1);
                        pet.setXp(10);
                        pet.setState(PetState.Normal);
                        pet.setUserId(userId);
                        pet.setPetId(pet.getpetId());

                        pet.createPet();
                    }
                    System.out.println(userId);
                    System.out.println("loadPet loaded: " + pet.getpetId());

                    if (MainActivity.instance != null) {
                        MainActivity.instance.runOnUiThread(() -> {
                            MainActivity.instance.updatePetUI(pet);
                        });
                    }

                });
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
            if (task.getDueDate() == null) continue; //

            // LocalDateTime works directly on JVM
            long daysOverdue = ChronoUnit.DAYS.between(
                    task.getDueDate(),
                    LocalDateTime.now()
            );

            if (daysOverdue > 0) { // only count if actually overdue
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


    public static void updatePetFromTasks(Pet pet) {

        Map<String, Task> allTasks = new HashMap<>();

        // collect all tasks from all managers
        if (MainActivity.studyManager != null) {
            allTasks.putAll(MainActivity.studyManager.getAllTask());
        }
        if (MainActivity.personalManager != null) {
            allTasks.putAll(MainActivity.personalManager.getAllTask());
        }
        if (MainActivity.workoutManager != null) {
            allTasks.putAll(MainActivity.workoutManager.getAllTask());
        }

        // handle empty case
        if (allTasks.isEmpty()) {
            System.out.println("No tasks; XP = 10");
            pet.gainXP(10);  // or pet.setXp(10); if you want to reset
            return;
        }

        // step 1: completion‑based XP (0–100)
        long completedCount = allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        double completionRate = (double) completedCount / allTasks.size(); // 0.0 → 1.0
        int xp = (int) (completionRate * 100); // 0 → 100

        // step 2: overdue‑day penalty
        int totalOverdueDays = 0;
        for (Task task : allTasks.values()) {
            if (task.getDueDate() == null) continue;

            long daysOverdue = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                daysOverdue = ChronoUnit.DAYS.between(
                        task.getDueDate(),
                        LocalDateTime.now()
                );
            }

            if (daysOverdue > 0) totalOverdueDays += daysOverdue;
        }

        int penalty = (int) Math.min(totalOverdueDays * 5, 10);

        // give XP based on completion; then apply penalty
        pet.gainXP(xp);
        pet.loseXP(penalty); // penalty reduces XP



        System.out.println("Completed / total: " + completedCount + "/" + allTasks.size());
        System.out.println("XP (0–100 via %): " + xp);
        System.out.println("Penalty (overdue days): " + penalty);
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
