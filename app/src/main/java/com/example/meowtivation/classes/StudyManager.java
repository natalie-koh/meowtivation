package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

// StudyManager
public class StudyManager extends TaskManager {

    @Override
    public int calculateXP() {
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;


        int completedTasks = (int) allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        // 10 / 5
        double xpPerTask = (double) getBaseXP() / (allTasks.size());
        // 8 * = 6
        System.out.println("study complete task size: " + completedTasks * xpPerTask);
        return (int) Math.round((completedTasks * xpPerTask)*10);

    }


    public int getTotal(){
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;
        // 10/5
        double xpPerTask = (double) getBaseXP() / (allTasks.size());
        // 5 * 2 = 10
        System.out.println("study all task size: " + allTasks.size());

        return (int) Math.round(allTasks.size() * xpPerTask);
    }
    public static void loadStudyTasks(Consumer<StudyManager> callback, String user) {
        TaskManager.loadTasksForCategory("Study", (TaskManager manager) -> {
            MainActivity.studyManager = (StudyManager) manager;
            callback.accept((StudyManager) manager);
        }, user);
    }
}
