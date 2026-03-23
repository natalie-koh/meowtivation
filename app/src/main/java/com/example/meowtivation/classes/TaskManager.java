package com.example.meowtivation.classes;

// Abstract TaskManager
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class TaskManager {
    private static final int MAX_XP_POOL = 200;
    private static final int MAX_TASKS = 4;

    private Map<String, Task> tasks = new HashMap<>();

    // Public methods
    public void addTask(Task task) {
        tasks.put(task.getTaskId(), task);
    }

    public void removeTask(String taskId) {
        tasks.remove(taskId);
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

    public void removeCate(String category) {
        tasks.entrySet().removeIf(e -> e.getValue().getCateName().equalsIgnoreCase(category));
    }

    protected void addCate(String category) {
        // Category registration logic — can be extended
        System.out.println("Category added: " + category);
    }

    public void editCate(String oldCategory, String newCategory) {
        tasks.values().forEach(task -> {
            if (task.getCateName().equalsIgnoreCase(oldCategory)) {
                task.setCateName(newCategory);
            }
        });
    }

    // Base XP pool per manager = 200 / 4 = 50
    protected int getBaseXP() {
        return MAX_XP_POOL / MAX_TASKS;
    }
    // Each subclass implements their own XP calculation
    public abstract int calculateXP();

}
