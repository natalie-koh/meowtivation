package com.example.meowtivation.classes;

import java.time.LocalDateTime;

public class Task {

    private String cateName;
    private String taskId;
    private String title;
    private LocalDateTime dueDate;
    private boolean isComplete;

    // Required by Firestore toObject()
    public Task() {}
    public Task(String taskId, String title, String cateName, LocalDateTime dueDate) {
        this.taskId = taskId;
        this.title = title;
        this.cateName = cateName;
        this.dueDate = dueDate;
        this.isComplete = false;
    }

    public void editTask(String newTitle, String newCateName, LocalDateTime newDueDate) {
        this.title = newTitle;
        this.cateName = newCateName;
        this.dueDate = newDueDate;
    }

    public boolean markCompleted() {
        this.isComplete = true;
        return this.isComplete;
    }

    public boolean isOverdue() {
        return !isComplete && dueDate != null && LocalDateTime.now().isAfter(dueDate);
    }

    // Getters and Setters
    public String getTaskId() {
        return taskId;
    }
    public String getTitle() {
        return title;
    }
    public String getCateName() {
        return cateName;
    }
    public LocalDateTime getDueDate() {
        return dueDate;
    }
    public boolean isComplete() {
        return isComplete;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public void setCateName(String cateName) {
        this.cateName = cateName;
    }
    public void setDueDate(LocalDateTime dueDate) {
        this.dueDate = dueDate;
    }
}
