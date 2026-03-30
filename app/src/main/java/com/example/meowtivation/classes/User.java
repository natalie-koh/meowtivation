package com.example.meowtivation.classes;

import android.os.UserManager;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class User {

    private Map<String, User> users = new HashMap<>();
    private FirebaseFirestore db;
    private boolean isLoaded = false;
    private String email;
    private String password;
    private int userId;

    private Pet pet;

    // Required by Firestore toObject()
    public User() {}
    public User(String email, String password, int userId) {
        this.email = email;
        this.password = password;
        this.userId = userId;
    }

    public void resetPassword(String newPassword) {
        this.password = newPassword;
        System.out.println("Password reset successfully for user: " + email);
    }

    public static User addUser(String email, String password, int userId) {
        System.out.println("User added: " + email);
        return new User(email, password, userId);
    }

    public void removeUser() {
        System.out.println("User " + email + " has been removed.");
        // Additional cleanup logic here
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }
    public int getUserId() {
        return userId;
    }
    public String getPassword(){
        return password;
    }
    @com.google.firebase.firestore.Exclude
    public Pet getPet() {
        return pet;
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public void setPet(Pet pet) {
        this.pet = pet;
    }


    // load users
    public void loadUsersFromFirestore(OnUsersLoadedListener listener) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users").get()
                .addOnSuccessListener(querySnapshot -> {
                    users.clear();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        User user = doc.toObject(User.class);
                        if (user != null) {
                            users.put(user.getEmail(), user);
                        }
                    }
                    isLoaded = true;
                    listener.onUsersLoaded(true, null);
                })
                .addOnFailureListener(e -> {
                    listener.onUsersLoaded(false, e.getMessage());
                });


    }
    // Validate user credentials
    public boolean validateUser(String email, String password) {
        User user = users.get(email);
        return user != null && user.getPassword().equals(password);
    }

    // Get user by email
    public User getUserByEmail(String email) {
        return users.get(email);
    }

    // Check if user exists
    public boolean userExists(String email) {
        return users.containsKey(email);
    }

    // Add user to local map (use this after registration)
    public void addUserLocally(User user) {
        users.put(user.getEmail(), user);
    }

    // Get all users
    public Map<String, User> getAllUsers() {
        return users;
    }

    public boolean isLoaded() {
        return isLoaded;
    }

    // Callback interface
    public interface OnUsersLoadedListener {
        void onUsersLoaded(boolean success, String errorMessage);
    }
}

