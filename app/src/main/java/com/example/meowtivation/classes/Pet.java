package com.example.meowtivation.classes;

import android.os.Build;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.time.LocalDate;

// Pet Class
public class Pet {
    private int level;
    private double xp;
    private PetState state;

    private String userId;
    private String petId;


    public Pet(String userId) {
        this.level = 1;
        this.xp = 10;
        this.state = PetState.Normal;
        this.userId = userId;

    }

    public Pet() {
        this.level = 1;
        this.xp = 0;
        this.state = PetState.Normal;
    }


    public String getpetId() {
        return petId;
    }




    public void levelUp(){
        if (this.xp >= 200) {
            this.level += 1;
            this.xp = this.xp-200;
        }
        updatePet();
    }

    public void updateState(){
        // Logic can be customized based on your game rules
        if (this.xp >= 140) {
            this.state = PetState.Happy;
        } else if (this.xp >= 80) {
            this.state = PetState.Normal;
        } else if (this.xp >= 40) {
            this.state = PetState.Tired;
        } else {
            this.state = PetState.Stressed;
        }
    }


    // Getters and Setters

    public int getLevel(){
        return level;
    }
    public double getXp(){
        return xp;
    }

    public PetState getState(){
        return state;
    }
    public void setLevel(int setLevel){ this.level = setLevel; }
    public void setPetId(String petId){ this.petId = petId;}
    public void setUserId(String userId){this.userId = userId;}
    public void setXp(double xp){
        if(xp < 0){
            this.xp = 0;
        }else {
            this.xp = xp;
        }
    }
    public String getUserId(){ return userId; }

    public void updatePet(){
        if (petId == null || petId.trim().isEmpty()) {
            System.out.println("DEBUG: petId is null, skipping updatePet");
            return; // guard clause
        }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Pet")
                .document(petId)
                .set(this);

    }
    public void setState(PetState state){
        this.state = state;
    }

    public void gainXP(double amount) {
        this.xp += amount;

    }

    public void loseXP(double amount) {
        this.xp = Math.max(0, this.xp-amount);
        System.out.println("the pet losexp works");
        updateState();
    }


    public void createPet() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        CollectionReference tasksRef = db.collection("Pet");

        // 1. Quickly get the current count of tasks
        tasksRef.get().addOnSuccessListener(snapshot -> {
            int nextNumber = snapshot.size() + 1; // e.g., if 5 exist, this is 6
            String idString = String.valueOf(nextNumber);
            this.petId = idString;

            // 3. Save with a safe, random Firebase ID
            tasksRef.document(idString).set(this)
                    .addOnSuccessListener(aVoid -> {
                        this.petId = idString;
                    });
        });
    }



}
