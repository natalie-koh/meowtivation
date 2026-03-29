package com.example.meowtivation.classes;

// Abstract TaskManager
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class TaskManager {
    private static final int MAX_XP_POOL = 200;
    private static final int MAX_TASKS = 4;

    private Map<String, Task> tasks = new HashMap<>();

    public void loadTasks(List<Task> allTasks, String category) {
        for (Task t : allTasks) {
            if (category.equals(t.getCateName())) {
                addTask(t);
            }
        }
    }


    // Public methods
    public void addTask(Task task) {
        tasks.put(String.valueOf(task.getTaskId()), task);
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


    // Base XP pool per manager = 200 / 4 = 50
    protected int getBaseXP() {
        return MAX_XP_POOL / MAX_TASKS;
    }
    // Each subclass implements their own XP calculation
    public abstract int calculateXP();

}
