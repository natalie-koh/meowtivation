package firebaseManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.CollectionReference;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;

import classes.User; // Import your User class
import classes.Pet; // Import your Pet class

public class FirestoreUserManager {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    public FirestoreUserManager() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    // 1. Create a new user account with Firebase Authentication AND store their profile in Firestore
    public void createNewUserAndProfile(String email, String password, String petName) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            int userUid = Integer.parseInt(firebaseUser.getUid());
                            // Create your User object with the UID from Firebase Auth
                            User newUser = new User(email, password, userUid);

                            // Create and set the nested Pet object
                            Pet userPet = new Pet(petName);
                            newUser.setPet(userPet);

                            // Save the User object to Firestore, using the UID as the Document ID
                            db.collection("users").document(Integer.toString(userUid))
                                    .set(newUser) // Firestore automatically converts the User object
                                    .addOnSuccessListener(aVoid -> {
                                        System.out.println("User profile successfully written to Firestore for UID: " + userUid);
                                    })
                                    .addOnFailureListener(e -> {
                                        System.err.println("Error writing user profile to Firestore: " + e.getMessage());
                                    });
                        }
                    } else {
                        System.err.println("Firebase Authentication failed: " + task.getException().getMessage());
                    }
                });
    }

    // 2. Retrieve a user's profile from Firestore
    public void getUserProfile(String uid) {
        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class); // Convert document to User object
                        if (user != null) {
                            System.out.println("User Profile Found:");
                            System.out.println("  Email: " + user.getEmail());
                            System.out.println("  UID: " + user.getUserId());
                            if (user.getPet() != null) {
                                System.out.println("  Pet Name: " + user.getPet().getName());
                                System.out.println("  Pet Species: " + user.getPet());
                            }
                        }
                    } else {
                        System.out.println("No such user profile with UID: " + uid);
                    }
                })
                .addOnFailureListener(e -> {
                    System.err.println("Error getting user profile: " + e.getMessage());
                });
    }

    // 3. Update a user's pet information
    public void updateUserPet(String uid, String newPetName, String newPetSpecies) {
        DocumentReference userDocRef = db.collection("users").document(uid);
        Pet updatedPet = new Pet(newPetName);

        userDocRef.update("pet", updatedPet) // Update only the 'pet' field
                .addOnSuccessListener(aVoid -> {
                    System.out.println("User's pet information successfully updated for UID: " + uid);
                })
                .addOnFailureListener(e -> {
                    System.err.println("Error updating user's pet information: " + e.getMessage());
                });
    }

    // Example of how you might call these methods
    public static void main(String[] args) {
        // IMPORTANT: Ensure Firebase is initialized before running this
        // For Android: FirebaseApp.initializeApp(context);
        // For a simple Java project, you'd need admin SDK setup or mock data.
        // This is illustrative of the Firestore calls.

        FirestoreUserManager manager = new FirestoreUserManager();

        // Simulate creating a new user (assuming successful auth setup)
        // This would be triggered after a user signs up in your app
        // manager.createNewUserAndProfile("test@example.com", "password123", "Mittens", "Cat");

        // Simulate retrieving a user's profile
        // String testUid = "some_firebase_auth_uid_here"; // Replace with an actual UID
        // manager.getUserProfile(testUid);

        // Simulate updating a user's pet
        // manager.updateUserPet(testUid, "Whiskers", "Dog");
    }
}

