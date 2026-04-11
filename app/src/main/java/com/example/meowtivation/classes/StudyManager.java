package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

// StudyManager
public class StudyManager extends TaskManager {

    @Override
    public double calculateXP(Task task) {
        if(task.isComplete()) {
            double xpPerTask = 1.5 * 20;
            return xpPerTask;
        }

        return 0.0;

    }

    public static void loadStudyTasks(Consumer<StudyManager> callback, String user) {
        TaskManager.loadTasksForCategory("Study", (TaskManager manager) -> {
            MainActivity.studyManager = (StudyManager) manager;
            callback.accept((StudyManager) manager);
        }, user);
    }
}
