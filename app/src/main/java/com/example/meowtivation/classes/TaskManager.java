package com.example.meowtivation.classes;

// Abstract TaskManager
import com.example.meowtivation.MainActivity;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public abstract class TaskManager {


    private Map<String, Task> tasks = new HashMap<>();


    // Public methods
    public static void loadTasksForCategory(String category, Consumer<TaskManager> callback, String user) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Task")
                .whereEqualTo("cateName", category)
                .whereEqualTo("userId", user)
                .whereEqualTo("complete", false)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    TaskManager manager = createManagerForCategory(category);
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        Task t = document.toObject(Task.class);
                        if (t != null) {
                            t.setTaskId(document.getId());
                            manager.addTask(t);
                        }
                    }
                    callback.accept(manager);
                })
                .addOnFailureListener(e -> {
                    TaskManager emptyManager = createManagerForCategory(category);
                    callback.accept(emptyManager);
                });
    }

    private static TaskManager createManagerForCategory(String category) {
        switch (category) {
            case "Study":
                return new StudyManager();
            case "Personal":
                return new PersonalManager();
            case "Workout":
                return new WorkoutManager();
            default:
                return new StudyManager();
        }
    }

    //add task to hashmap
    public void addTask(Task task) {
        if (task.getProjName() != null && !task.getProjName().isEmpty()) {
            // Use TaskId as the key to ensure uniqueness
            if (task.getTaskId() != null) {
                tasks.put(task.getTaskId(), task);
            } else {
                // Fallback: If taskId is null, use the Title + Project to try and keep it unique
                String fallbackKey = task.getProjName() + "_" + task.getTitle();
                tasks.put(fallbackKey, task);
            }
        }
    }



    public Map<String, Task> getAllTask() {
        return new HashMap<>(tasks);
    }








    // Each subclass implements their own XP calculation
    public abstract double calculateXP();
    public static double totalXP;

    // get their current completed xp across all managers
    public static double getTotalXP() {
        int baseXP = 10;
        totalXP = MainActivity.personalManager.calculateXP() + MainActivity.workoutManager.calculateXP() + MainActivity.studyManager.calculateXP();
        double earnedXP =  baseXP * totalXP;

        return earnedXP;
    }

    public void removeCompletedFromMemory() {
        Map<String, Task> allTasks = getAllTask();
        List<String> tasksToRemove = new ArrayList<>();

        for (Map.Entry<String, Task> entry : allTasks.entrySet()) {
            if (entry.getValue().isComplete()) {
                tasksToRemove.add(entry.getKey());
            }
        }

        for (String taskId : tasksToRemove) {
            tasks.remove(taskId);
            System.out.println("Completed task removed from memory: " + taskId);
        }
    }




}
