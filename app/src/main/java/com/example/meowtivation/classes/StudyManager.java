package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

// StudyManager
public class StudyManager extends TaskManager {

    @Override
    public double calculateXP() {
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;


        int completedTasks = (int) allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        double xpPerTask = 2.0 * completedTasks;
        return xpPerTask;

    }

    public static void loadStudyTasks(Consumer<StudyManager> callback, String user) {
        TaskManager.loadTasksForCategory("Study", (TaskManager manager) -> {
            MainActivity.studyManager = (StudyManager) manager;
            callback.accept((StudyManager) manager);
        }, user);
    }
}
