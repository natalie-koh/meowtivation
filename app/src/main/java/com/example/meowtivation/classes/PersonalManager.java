package com.example.meowtivation.classes;

import java.util.Map;

// PersonalManager
public class PersonalManager extends TaskManager {

    @Override
    public int calculateXP() {
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;

        int completedTasks = (int) allTasks.values().stream()
                .filter(Task::isComplete)
                .count();

        double xpPerTask = (double) getBaseXP() / (allTasks.size() * 2);
        return (int) Math.round(completedTasks * xpPerTask);
    }
}
