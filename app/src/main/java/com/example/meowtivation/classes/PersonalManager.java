package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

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
    public static void loadPersonalTasks(Consumer<PersonalManager> callback, String user) {
        TaskManager.loadTasksForCategory("Personal", (TaskManager manager) -> {
            MainActivity.personalManager = (PersonalManager) manager;
            callback.accept((PersonalManager) manager);
        }, user);
    }
}
