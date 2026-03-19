package com.example.meowtivation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import classes.User;
import classes.Pet;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@RunWith(AndroidJUnit4.class)
public class UserDBTest {

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private CountDownLatch latch;

    // Counter to generate simple integer user IDs
    private static final AtomicInteger userIdCounter = new AtomicInteger(1);

    @Before
    public void setUp() {
        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();

        System.out.println("Firebase Android SDK connected to emulators.");
    }

    @After
    public void tearDown() {
        firebaseAuth.signOut();
    }

    @Test
    public void testCreateFirstUserProfile() throws InterruptedException {
        System.out.println("\n--- Running testCreateFirstUserProfile ---");
        latch = new CountDownLatch(1);

        String email = "firstuser_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        String petName = "Buddy";

        // ✅ Generate our own integer ID instead of using Firebase UID
        int userId = userIdCounter.getAndIncrement();

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser firebaseUser = authResult.getUser();
                    assertNotNull(firebaseUser);
                    System.out.println("Auth User created with UID: " + firebaseUser.getUid());
                    System.out.println("Our integer userId: " + userId);

                    // ✅ Use our integer userId, not Firebase's string UID
                    User newUser = new User(email, password, userId);
                    Pet newPet = new Pet(petName);
                    newUser.setPet(newPet);

                    // ✅ Store document using our integer ID as string key
                    firestore.collection("users").document(String.valueOf(userId)).set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                System.out.println("User profile saved to Firestore for userId: " + userId);

                                firestore.collection("users").document(String.valueOf(userId)).get()
                                        .addOnSuccessListener(documentSnapshot -> {
                                            assertTrue("Document should exist", documentSnapshot.exists());

                                            User retrievedUser = documentSnapshot.toObject(User.class);
                                            assertNotNull("Retrieved user should not be null", retrievedUser);
                                            assertEquals("Email should match", email, retrievedUser.getEmail());
                                            assertEquals("UserId should match", userId, retrievedUser.getUserId());
                                            assertNotNull("Pet should not be null", retrievedUser.getPet());

                                            // ✅ Fixed — compare pet name to pet name, not pet object
                                            assertEquals("Pet name should match", petName, retrievedUser.getPet().getName());

                                            System.out.println("First user profile successfully created and verified.");
                                            latch.countDown();
                                        })
                                        .addOnFailureListener(e -> {
                                            fail("Failed to get user profile: " + e.getMessage());
                                            latch.countDown();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                fail("Failed to write user profile to Firestore: " + e.getMessage());
                                latch.countDown();
                            });
                })
                .addOnFailureListener(e -> {
                    fail("Firebase Authentication failed: " + e.getMessage());
                    latch.countDown();
                });

        assertTrue("Firebase operations timed out", latch.await(30, TimeUnit.SECONDS));
    }
}

