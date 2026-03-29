package com.example.meowtivation.classes;

import android.os.Build;
import android.widget.Toast;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import com.example.meowtivation.MainActivity;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

public class Task {

    private String cateName;
    private String taskId;
    private String title;
    private String dueDate;
    private boolean isComplete;
    private String projName;

    // Required by Firestore toObject()
    public Task() {}
    public Task(String title, String cateName, String projName,String dueDate) {
        this.title = title;
        this.cateName = cateName;
        this.projName = projName;
        this.dueDate = dueDate;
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
        this.dueDate = dueDate;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Task")
                .document(taskId)
                .set(this);

    }

    public void createTask() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference tasksRef = db.collection("Task");

        // 1. Quickly get the current count of tasks
        tasksRef.get().addOnSuccessListener(snapshot -> {
            int nextNumber = snapshot.size() + 1; // e.g., if 5 exist, this is 6
            String idString = String.valueOf(nextNumber);

            // 3. Save with a safe, random Firebase ID
            tasksRef.document(idString).set(this)
                    .addOnSuccessListener(aVoid -> {
                        this.taskId = idString;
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
            return !isComplete && dueDate != null && LocalDate.now().isAfter(getDueDate(dueDate));
        }
        return false;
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
            dueDatetime = LocalDate.parse(this.dueDate, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return dueDatetime;
    }

    public String getDueDateVal() {
        return this.dueDate;
    }
    public boolean isComplete() {
        return isComplete;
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
    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }
    public void setProjName(String projName){
        this.projName = projName;
    }
    public void setComplete(boolean Iscomplete){
        this.isComplete = Iscomplete;
    }
    public static void loadAllTasks(Consumer<List<Task>> callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("Task")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Task> tasks = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                        Task t = document.toObject(Task.class);
                        if (t != null) {
                            t.setTaskId(document.getId());
                            tasks.add(t);
                        }
                    }
                    callback.accept(tasks);   // run on background thread
                })
                .addOnFailureListener(e -> {
                    callback.accept(Collections.emptyList());
                });
    }


}
