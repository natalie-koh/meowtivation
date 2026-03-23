package com.example.meowtivation.classes;

public class User {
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
}

