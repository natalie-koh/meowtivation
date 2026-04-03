package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

// WorkoutManager
public class WorkoutManager extends TaskManager {

    @Override
    public int calculateXP() {
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;

        int completedTasks = (int) allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        double xpPerTask = (double) getBaseXP() / (allTasks.size());
        return (int) Math.round(completedTasks * xpPerTask);
    }
    public int getTotal(){
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;
        // 10/5
        double xpPerTask = (double) getBaseXP() / (allTasks.size());
        // 5 * 2 = 10
        System.out.println("workout all task size: " + allTasks.size());

        return (int) Math.round(allTasks.size() * xpPerTask);
    }
    public static void loadWorkoutTasks(Consumer<WorkoutManager> callback, String user) {
        TaskManager.loadTasksForCategory("Workout", (TaskManager manager) -> {
            MainActivity.workoutManager = (WorkoutManager) manager;
            callback.accept((WorkoutManager) manager);
        },user);
    }
}
