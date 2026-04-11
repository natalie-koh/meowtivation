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

    public static void loadPet(Pet pet, String userId, Runnable onLoaded) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Pet")
                .whereEqualTo("userId", userId)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                        Pet p = document.toObject(Pet.class);
                        pet.setPetId(p.getpetId());
                        pet.setLevel(p.getLevel());
                        pet.setXp(p.getXp());
                        pet.setState(p.getState());
                        pet.setUserId(userId);
                    } else {
                        pet.setLevel(1);
                        pet.setXp(10);
                        pet.setState(PetState.Normal);
                        pet.setUserId(userId);
                        pet.createPet();
                    }

                    // Run callback AFTER pet is fully loaded
                    if (onLoaded != null) onLoaded.run();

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










        // Apply overdue penalty (only if incomplete tasks are overdue)


        // Level up if threshold reached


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
                System.out.println("Penalty works");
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
