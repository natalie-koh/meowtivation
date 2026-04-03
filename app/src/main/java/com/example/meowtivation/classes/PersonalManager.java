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

        //10/2

        double xpPerTask = (double) getBaseXP() / (allTasks.size());
       // 2 * 5 == 10
        return (int)(completedTasks * xpPerTask)*10;


    }

    public int getTotal(){
        Map<String, Task> allTasks = getAllTask();
        if (allTasks.isEmpty()) return 0;
        // 10 / 2
        double xpPerTask = (double) getBaseXP()  / (allTasks.size());
        //10 * 5
        return (int) Math.round(allTasks.size() * xpPerTask);
    }
    public static void loadPersonalTasks(Consumer<PersonalManager> callback, String user) {
        TaskManager.loadTasksForCategory("Personal", (TaskManager manager) -> {
            MainActivity.personalManager = (PersonalManager) manager;
            callback.accept((PersonalManager) manager);
        }, user);
    }
}
