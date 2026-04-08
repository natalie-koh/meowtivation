package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

// WorkoutManager
public class WorkoutManager extends TaskManager {
    private static final int BASEXP = 10;

    @Override
    public double calculateXP() {
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;

        // Count tasks marked as complete (just now in this session)
        int completedTasks = (int) allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        double xpPerTask = 1.0 * completedTasks;
        return xpPerTask;
    }

    public static void loadWorkoutTasks(Consumer<WorkoutManager> callback, String user) {
        TaskManager.loadTasksForCategory("Workout", (TaskManager manager) -> {
            MainActivity.workoutManager = (WorkoutManager) manager;
            callback.accept((WorkoutManager) manager);
        },user);
    }
}
