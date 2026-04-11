package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

// WorkoutManager
public class WorkoutManager extends TaskManager {
    private static final int BASEXP = 10;

    @Override
    public double calculateXP(Task task) {

        if(task.isComplete()) {
            double xpPerTask = 0.5 * 10;
            return xpPerTask;
        }

        return 0.0;
    }

    public static void loadWorkoutTasks(Consumer<WorkoutManager> callback, String user) {
        TaskManager.loadTasksForCategory("Workout", (TaskManager manager) -> {
            MainActivity.workoutManager = (WorkoutManager) manager;
            callback.accept((WorkoutManager) manager);
        },user);
    }
}
