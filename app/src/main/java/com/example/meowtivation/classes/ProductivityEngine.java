package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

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



    public static int getAllTask(){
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

        int allTaskSize = TaskManager.getAllTotal();

        return allTaskSize;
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


        // step 1: completion‑based XP (0–100)

        int totalXP =  TaskManager.getTotalXP();
        System.out.println(totalXP);

        if (totalXP > 0) {
            pet.gainXP(totalXP);
            System.out.println("Pet gained " + totalXP + " XP.");
        }

        // step 2: overdue‑day penalty
        int totalOverdueDays = 0;
        for (Task task : allTasks.values()) {
            if (task.getDueDate() == null) continue;

            long daysOverdue = 0;


            if (task.isOverdue() && !task.isComplete()){
                totalOverdueDays += daysOverdue;
            }
        }

        int penalty = (int) Math.min(totalOverdueDays * 5, 10);

        pet.loseXP(penalty); // penalty reduces XP
        System.out.println("Pet lose: " + penalty);
        int xpPerLevel = 200;
        if (pet.getXp() == xpPerLevel){
            pet.setXp(0);
            pet.levelUp();
        }
        pet.updatePet();
    }





    // Getters and Setters
    public Pet getPet() { return pet; }
    public TaskManager getTaskManager() { return taskManager; }
    public void setPet(Pet pet) { this.pet = pet; }
    public void setTaskManager(TaskManager taskManager) { this.taskManager = taskManager; }
}
