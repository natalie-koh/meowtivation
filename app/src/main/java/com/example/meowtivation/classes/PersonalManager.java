package com.example.meowtivation.classes;

import com.example.meowtivation.MainActivity;

import java.util.Map;
import java.util.function.Consumer;

// PersonalManager
public class PersonalManager extends TaskManager {

    @Override
    public double calculateXP(Task task) {


        if(task.isComplete()) {
            double xpPerTask = 1.0 * 20;
            return xpPerTask;
        }

        return 0.0;


    }


    public static void loadPersonalTasks(Consumer<PersonalManager> callback, String user) {
        TaskManager.loadTasksForCategory("Personal", (TaskManager manager) -> {
            MainActivity.personalManager = (PersonalManager) manager;
            callback.accept((PersonalManager) manager);
        }, user);
    }
}
