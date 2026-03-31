package com.example.meowtivation.classes;

// Abstract TaskManager
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public abstract class TaskManager {
    private static final int MAX_XP_POOL = 200;
    private static final int MAX_TASKS = 4;

    private Map<String, Task> tasks = new HashMap<>();





    // Public methods
    public static void loadTasksForCategory(String category, Consumer<TaskManager> callback, String user) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Task")
                .whereEqualTo("cateName", category)
                .whereEqualTo("userId", user)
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
            case "Study": return new StudyManager();
            case "Personal": return new PersonalManager();
            case "Workout": return new WorkoutManager();
            default: return new StudyManager();
        }
    }

    //add task to hashmap
    private void addTask(Task task) {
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

    public Map<String, Task> getOverdueTasks() {
        return tasks.entrySet().stream()
                .filter(e -> e.getValue().isOverdue())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    public Map<String, Task> getCateTask(String category) {
        return tasks.entrySet().stream()
                .filter(e -> e.getValue().getCateName().equalsIgnoreCase(category))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }


    // Base XP pool per manager = 200 / 4 = 50
    protected int getBaseXP() {
        return MAX_XP_POOL / MAX_TASKS;
    }
    // Each subclass implements their own XP calculation
    public abstract int calculateXP();

}
