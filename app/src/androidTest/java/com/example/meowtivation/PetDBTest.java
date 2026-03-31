package com.example.meowtivation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.example.meowtivation.classes.User;
import com.example.meowtivation.classes.Pet;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@RunWith(AndroidJUnit4.class)
public class PetDBTest {

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private CountDownLatch latch;

    private static final AtomicInteger userIdCounter = new AtomicInteger(100); // different range from UserDBTest
    private static final AtomicInteger petIdCounter  = new AtomicInteger(1);   // own counter for Pet

    @Before
    public void setUp() {
        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
    }

    @After
    public void tearDown() {
        firebaseAuth.signOut();
    }

    // Builds a Pet document as a Map.
    // userId is a DocumentReference pointing to User/{userId} — Firestore reference type.
    // Pet.java is not modified — linkage is handled entirely in the Map.
    private Map<String, Object> petToMap(Pet pet, int petId, DocumentReference userRef) {
        Map<String, Object> map = new HashMap<>();
        map.put("petId", petId);
        map.put("userId", userRef); // Firestore reference type → User/{userId}
        map.put("level", pet.getLevel());
        map.put("xp", pet.getXp());
        map.put("state", pet.getState() != null ? pet.getState().name() : null);
        return map;
    }

    // Helper: saves a pet only if none exists for the given userRef.
    // Uses integer petId as the document ID.
    // Calls onAllowed with the petId if saved, onBlocked if a pet already exists.
    private void savePetIfNotExists(DocumentReference userRef, Pet pet,
                                    PetSaveCallback onAllowed, Runnable onBlocked) {
        firestore.collection("Pet")
                .whereEqualTo("userId", userRef)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        onBlocked.run();
                    } else {
                        int petId = petIdCounter.getAndIncrement();

                        firestore.collection("Pet").document(String.valueOf(petId))
                                .set(petToMap(pet, petId, userRef))
                                .addOnSuccessListener(aVoid -> {
                                    System.out.println("Pet saved with petId=" + petId
                                            + " linked to " + userRef.getPath());
                                    onAllowed.onSaved(petId);
                                })
                                .addOnFailureListener(e -> fail("Failed to write Pet: " + e.getMessage()));
                    }
                })
                .addOnFailureListener(e -> fail("Failed to query Pet collection: " + e.getMessage()));
    }

    // Helper: fetches the single pet document belonging to the given userRef.
    private void getPetForUser(DocumentReference userRef, PetCallback callback) {
        firestore.collection("Pet")
                .whereEqualTo("userId", userRef)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (querySnapshot.isEmpty()) {
                        callback.onResult(-1, null);
                    } else {
                        QueryDocumentSnapshot doc = (QueryDocumentSnapshot) querySnapshot.getDocuments().get(0);
                        callback.onResult(doc.getLong("petId").intValue(), doc);
                    }
                })
                .addOnFailureListener(e -> fail("Failed to fetch pet: " + e.getMessage()));
    }

    interface PetSaveCallback {
        void onSaved(int petId);
    }

    interface PetCallback {
        void onResult(int petId, QueryDocumentSnapshot doc);
    }

    // ---------------------------------------------------------------
    // Test 1: Pet is saved to Pet collection with DocumentReference userId linkage
    // ---------------------------------------------------------------
    @Test
    public void testPetSavedWithUser() throws InterruptedException {
        System.out.println("\n--- Running testPetSavedWithUser ---");
        latch = new CountDownLatch(1);

        String email = "petuser_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        String petName = "Whiskers";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    // User document stores only email, password, userId — no pet field
                    User newUser = new User(email, password, userId);
                    Pet newPet = new Pet(String.valueOf(userId));

                    // In-memory only — pet is attached to the Java object but not written to User document
                    newUser.setPet(newPet);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                savePetIfNotExists(userRef, newPet,
                                        // onAllowed — verify Pet collection
                                        petId -> getPetForUser(userRef, (fetchedPetId, doc) -> {
                                            assertNotNull("Pet document should exist", doc);
                                            assertTrue("petId should be > 0", fetchedPetId > 0);
                                            assertEquals("document ID should match petId field",
                                                    String.valueOf(fetchedPetId), doc.getId());
                                            assertEquals("Pet name should match", petName, doc.getString("name"));
                                            assertEquals("Pet level should be 1", 1L, doc.getLong("level").longValue());
                                            assertEquals("Pet xp should be 0", 0L, doc.getLong("xp").longValue());

                                            DocumentReference storedRef = doc.getDocumentReference("userId");
                                            assertNotNull("userId should be a DocumentReference", storedRef);
                                            assertEquals("userId ref should point to correct User document",
                                                    userRef.getPath(), storedRef.getPath());

                                            // Verify User document does NOT contain a pet field
                                            userRef.get()
                                                    .addOnSuccessListener(userSnapshot -> {
                                                        assertFalse("User document should not contain a pet field",
                                                                userSnapshot.contains("pet"));

                                                        System.out.println("Pet saved with petId=" + fetchedPetId
                                                                + " linked to " + storedRef.getPath()
                                                                + " | User document has no pet field.");
                                                        latch.countDown();
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        fail("Failed to read User document: " + e.getMessage());
                                                        latch.countDown();
                                                    });
                                        }),
                                        // onBlocked — should not happen on first save
                                        () -> {
                                            fail("Pet save was incorrectly blocked on first assignment");
                                            latch.countDown();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                fail("Failed to write User: " + e.getMessage());
                                latch.countDown();
                            });
                })
                .addOnFailureListener(e -> {
                    fail("Auth failed: " + e.getMessage());
                    latch.countDown();
                });

        assertTrue("Timed out", latch.await(30, TimeUnit.SECONDS));
    }

    // ---------------------------------------------------------------
    // Test 2: Pet name can be updated — only Pet collection is written
    // ---------------------------------------------------------------
    @Test
    public void testUpdatePetName() throws InterruptedException {
        System.out.println("\n--- Running testUpdatePetName ---");
        latch = new CountDownLatch(1);

        String email = "petupdate_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        String originalName = "Mittens";
        String updatedName = "Shadow";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    // User document stores only email, password, userId — no pet field
                    User newUser = new User(email, password, userId);
                    Pet newPet = new Pet(String.valueOf(userId));
                    newUser.setPet(newPet);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                savePetIfNotExists(userRef, newPet,
                                        // onAllowed — update name only in Pet collection
                                        petId -> {
                                            firestore.collection("Pet").document(String.valueOf(petId))
                                                    .update("name", updatedName)
                                                    .addOnSuccessListener(petUpdateVoid -> {
                                                        // No update to User document — pet lives only in Pet collection
                                                        getPetForUser(userRef, (updatedPetId, doc) -> {
                                                            assertNotNull(doc);
                                                            assertEquals("document ID should match petId field",
                                                                    String.valueOf(updatedPetId), doc.getId());
                                                            assertEquals("Pet name should be updated",
                                                                    updatedName, doc.getString("name"));

                                                            DocumentReference storedRef = doc.getDocumentReference("userId");
                                                            assertNotNull("userId ref should be preserved", storedRef);
                                                            assertEquals("userId ref path should be preserved",
                                                                    userRef.getPath(), storedRef.getPath());

                                                            // Verify User document still has no pet field
                                                            userRef.get()
                                                                    .addOnSuccessListener(userSnapshot -> {
                                                                        assertFalse("User document should still not contain a pet field",
                                                                                userSnapshot.contains("pet"));

                                                                        System.out.println("Pet name updated to: " + doc.getString("name")
                                                                                + " | User document unchanged.");
                                                                        latch.countDown();
                                                                    })
                                                                    .addOnFailureListener(e -> {
                                                                        fail("Failed to read User after update: " + e.getMessage());
                                                                        latch.countDown();
                                                                    });
                                                        });
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        fail("Failed to update Pet collection: " + e.getMessage());
                                                        latch.countDown();
                                                    });
                                        },
                                        // onBlocked — should not happen on first save
                                        () -> {
                                            fail("Pet save was incorrectly blocked on first assignment");
                                            latch.countDown();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                fail("Failed to write User: " + e.getMessage());
                                latch.countDown();
                            });
                })
                .addOnFailureListener(e -> {
                    fail("Auth failed: " + e.getMessage());
                    latch.countDown();
                });

        assertTrue("Timed out", latch.await(30, TimeUnit.SECONDS));
    }

    // ---------------------------------------------------------------
    // Test 3: A second pet cannot be assigned — only the first is stored
    // ---------------------------------------------------------------
    @Test
    public void testUserHasOnlyOnePet() throws InterruptedException {
        System.out.println("\n--- Running testUserHasOnlyOnePet ---");
        latch = new CountDownLatch(1);

        String email = "onepet_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        String firstPetName = "FirstPet";
        String secondPetName = "SecondPet";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    // User document stores only email, password, userId — no pet field
                    User newUser = new User(email, password, userId);
                    Pet firstPet = new Pet(String.valueOf(userId));
                    newUser.setPet(firstPet);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                // Save first pet — should be allowed
                                savePetIfNotExists(userRef, firstPet,
                                        // onAllowed — attempt to save second pet
                                        petId -> savePetIfNotExists(userRef, new Pet(String.valueOf(userId)),
                                                // onAllowed — second pet should NOT reach here
                                                secondPetId -> {
                                                    fail("Second pet should not have been allowed");
                                                    latch.countDown();
                                                },
                                                // onBlocked — correct, verify only first pet persists
                                                () -> getPetForUser(userRef, (fetchedPetId, doc) -> {
                                                    assertNotNull("Pet should not be null", doc);
                                                    assertEquals("document ID should match petId field",
                                                            String.valueOf(fetchedPetId), doc.getId());
                                                    assertEquals("Only the first pet should be stored",
                                                            firstPetName, doc.getString("name"));

                                                    DocumentReference storedRef = doc.getDocumentReference("userId");
                                                    assertNotNull("userId should be a DocumentReference", storedRef);
                                                    assertEquals("userId ref should point to correct User document",
                                                            userRef.getPath(), storedRef.getPath());

                                                    firestore.collection("Pet")
                                                            .whereEqualTo("userId", userRef)
                                                            .get()
                                                            .addOnSuccessListener(querySnapshot -> {
                                                                assertEquals("Only one pet document should exist",
                                                                        1, querySnapshot.size());

                                                                System.out.println("Second pet correctly blocked. Stored pet: "
                                                                        + doc.getString("name"));
                                                                latch.countDown();
                                                            })
                                                            .addOnFailureListener(e -> {
                                                                fail("Failed to query Pet collection: " + e.getMessage());
                                                                latch.countDown();
                                                            });
                                                })),
                                        // onBlocked — first pet should not be blocked
                                        () -> {
                                            fail("First pet save was incorrectly blocked");
                                            latch.countDown();
                                        });
                            })
                            .addOnFailureListener(e -> {
                                fail("Failed to write User: " + e.getMessage());
                                latch.countDown();
                            });
                })
                .addOnFailureListener(e -> {
                    fail("Auth failed: " + e.getMessage());
                    latch.countDown();
                });

        assertTrue("Timed out", latch.await(30, TimeUnit.SECONDS));
    }
}