package com.example.meowtivation.classes;

import android.os.Build;

import androidx.annotation.RequiresApi;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.example.meowtivation.MainActivity;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.FirebaseFirestore;

public class Task {

    private String cateName;
    private String taskId;
    private String title;
    private String dueDateVal;
    private boolean isComplete;
    private String userId;
    private String projName;

    // Required by Firestore toObject()
    public Task() {}

    public Task(String title, String cateName, String projName,String dueDate) {
        this.title = title;
        this.cateName = cateName;
        this.projName = projName;
        this.dueDateVal = dueDate;
        this.isComplete = false;
    }


    // Firestore ↔ LocalDateTime conversion


    

    public void editTask() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Task")
                .document(taskId)
                .set(this);

    }
    public void editTask(String title, String cateName, String dueDate) {
        this.title = title;
        this.cateName = cateName;
        this.dueDateVal = dueDate;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Task")
                .document(taskId)
                .set(this);

    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void createTask() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference tasksRef = db.collection("Task");

        // 1. Quickly get the current count of tasks
        tasksRef.get().addOnSuccessListener(snapshot -> {
            int nextNumber = snapshot.size()+ 1; // e.g., if 5 exist, this is 6
            String idString = String.valueOf(nextNumber);
            idString  = idString + "_"+ LocalDateTime.now();
            this.taskId = idString;

            // 3. Save with a safe, random Firebase ID
            String finalIdString = idString;
            tasksRef.document(idString).set(this)
                    .addOnSuccessListener(aVoid -> {
                        this.taskId = finalIdString;
                        switch (this.cateName) {
                            case "Study":    MainActivity.studyManager.addTask(this);   break;
                            case "Personal": MainActivity.personalManager.addTask(this); break;
                            case "Workout":  MainActivity.workoutManager.addTask(this);  break;
                        }
                    });
        });
    }
    public void deleteTask(){
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Task")
                .document(taskId)
                .delete();
    }

    public boolean markCompleted() {
        this.isComplete = true;
        return this.isComplete;
    }

    public boolean isOverdue() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return !isComplete && dueDateVal != null && LocalDate.now().isAfter(getDueDate(dueDateVal));
        }
        return false;
    }


    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    // Getters and Setters
    public String getProjName(){return projName;}
    public String getTaskId() {
        return taskId;
    }
    public String getTitle() {
        return title;
    }
    public String getCateName() {
        return cateName;
    }

    //firebase ignore
    @Exclude
    public LocalDate getDueDate(String dueDate) {
        LocalDate dueDatetime = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            dueDatetime = LocalDate.parse(dueDate, DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        }
        return dueDatetime;
    }
    @Exclude
    public LocalDate getDueDate() {
        LocalDate dueDatetime = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            dueDatetime = LocalDate.parse(this.dueDateVal, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return dueDatetime;
    }


    //is to tell firebase here is my duedatevalue
    //impt
    @com.google.firebase.firestore.PropertyName("dueDateVal")
    public String getDueDateVal() {
        return this.dueDateVal;
    }

    @com.google.firebase.firestore.PropertyName("complete")
    public boolean isComplete() {
        return isComplete;
    }

    @com.google.firebase.firestore.PropertyName("complete")
    public void setComplete(boolean isComplete) {
        this.isComplete = isComplete;
    }


    public void setTaskId(String taskId){
        this.taskId = taskId;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public void setCateName(String cateName) {
        this.cateName = cateName;

    }
    //firebase dun care
    public void setDueDate(String dueDate) {
        this.dueDateVal = dueDate;
    }
    public void setProjName(String projName){
        this.projName = projName;
    }



}
