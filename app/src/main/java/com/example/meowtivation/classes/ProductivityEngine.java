package com.example.meowtivation.classes;

import android.os.Build;

import com.example.meowtivation.LoginActivity;
import com.example.meowtivation.MainActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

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


    //get all the tasks

    public static Map getAllTask(){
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


        return allTasks;
    }





    public static void updatePetFromTasks(Pet pet) {
        Map<String, Task> allTasks = getAllTask();

        int totalOverdueDays = 0;
        for (Task task : allTasks.values()) {
            if (task.getDueDate() == null) continue;
            if (task.isOverdue() && !task.isComplete()) {  // Only penalize incomplete overdue
                System.out.println(task.getProjName());
                totalOverdueDays++;
            }
        }

        // Award XP and remove completed tasks
        double totalXP = TaskManager.getTotalXP();

        if (totalXP > 0) {
            pet.gainXP(totalXP);
            System.out.println("Pet gained " + totalXP + " XP.");
            TaskManager.totalXP = 0;

        }

        // Apply overdue penalty (only if incomplete tasks are overdue)


        // Level up if threshold reached
        int xpPerLevel = 200;
        if (pet.getXp() >= xpPerLevel) {
            double diff = pet.getXp() - xpPerLevel;
            pet.levelUp();
            pet.setXp(diff);
        }

        if (pet.getpetId() != null && !pet.getpetId().trim().isEmpty()) {
            pet.updatePet();
        }
    }

    public static void penalty(Pet pet){
        Map<String, Task> allTasks = getAllTask();

        int totalOverdueDays = 0;
        for (Task task : allTasks.values()) {
            if (task.getDueDate() == null) continue;
            if (task.isOverdue() && !task.isComplete()) {  // Only penalize incomplete overdue
                System.out.println(task.getProjName());
                totalOverdueDays++;
            }
        }

        int penalty = (int) Math.min(getTotalOverdueDays(totalOverdueDays) * 5, 10);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (penalty > 0) {
                pet.loseXP(penalty);
                System.out.println("Pet lost: " + penalty);
            }
        }
    }
    private static int getTotalOverdueDays(int totalOverdueDays) {
        return totalOverdueDays;

    }






    // Getters and Setters
    public Pet getPet() { return pet; }
    public TaskManager getTaskManager() { return taskManager; }
    public void setPet(Pet pet) { this.pet = pet; }
    public void setTaskManager(TaskManager taskManager) { this.taskManager = taskManager; }
}
