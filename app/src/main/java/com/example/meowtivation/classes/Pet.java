package com.example.meowtivation.classes;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;

// Pet Class
public class Pet {
    private int level;
    private int xp;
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
        int xpThreshold = this.level * 100;
        if (this.xp >= xpThreshold){
            this.xp -= xpThreshold;
            this.level++;
            System.out.println(" leveled up to level " + this.level + "!");
        }
        updatePet();
    }

    public void updateState(){
        // Logic can be customized based on your game rules
        if (this.xp >= 80) {
            this.state = PetState.Happy;
        } else if (this.xp >= 50) {
            this.state = PetState.Normal;
        } else if (this.xp >= 20) {
            this.state = PetState.Tired;
        } else {
            this.state = PetState.Stressed;
        }
    }


    // Getters and Setters

    public int getLevel(){
        return level;
    }
    public int getXp(){
        return xp;
    }
    public PetState getState(){
        return state;
    }
    public void setLevel(int setLevel){ this.level = setLevel; }
    public void setPetId(String petId){ this.petId = petId;}
    public void setUserId(String userId){this.userId = userId;}
    public void setXp(int xp){this.xp = xp;}
    public String getUserId(){ return userId; }

    public void updatePet(){
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        if (petId == null || petId.trim().isEmpty()) {
            System.out.println("Pet.updatePet: petId is null or empty; cannot save.");
            return;
        }


        db.collection("Pet")
                .document(petId)
                .set(this);
    }
    public void setState(PetState state){
        this.state = state;
    }

    public void gainXP(int amount) {
        this.xp = amount;
        levelUp();
        updateState();

    }

    public void loseXP(int amount) {
        this.xp = this.xp - amount;
        updateState();
        updatePet();

//        if (userId != null) {
//            saveToFirebase();
//        }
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
