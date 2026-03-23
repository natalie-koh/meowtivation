package com.example.meowtivation.classes;

import java.util.Map;

// StudyManager
public class StudyManager extends TaskManager {

    @Override
    public int calculateXP() {
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;

        int completedTasks = (int) allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        double xpPerTask = (double) getBaseXP() / (allTasks.size() * 1);
        return (int) Math.round(completedTasks * xpPerTask);
    }
}
