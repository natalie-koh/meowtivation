package com.example.meowtivation;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import classes.User;
import classes.Task;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@RunWith(AndroidJUnit4.class)
public class TaskDBTest {

    private FirebaseFirestore firestore;
    private FirebaseAuth firebaseAuth;
    private CountDownLatch latch;

    private static final AtomicInteger userIdCounter = new AtomicInteger(200); // different range from UserDBTest and PetDBTest
    private static final AtomicInteger taskIdCounter = new AtomicInteger(1);   // own counter for Task

    @Before
    public void setUp() {
        firestore = FirebaseFirestore.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();

        System.out.println("Firebase Android SDK connected to production.");
    }

    @After
    public void tearDown() {
        firebaseAuth.signOut();
    }

    // Converts LocalDateTime to Firestore Timestamp.
    // Defaults to current date if dueDate is null.
    private Timestamp toFirestoreTimestamp(LocalDateTime dueDate) {
        if (dueDate == null) {
            return Timestamp.now();
        }
        return new Timestamp(Date.from(dueDate.atZone(ZoneId.systemDefault()).toInstant()));
    }

    // Builds a Task document as a Map.
    // taskId is an integer counter stored as both the document ID and a field.
    // userId is a DocumentReference pointing to User/{userId} — Firestore reference type.
    // dueDate is stored as a Firestore Timestamp, defaulting to now if null.
    // Task.java is not modified — linkage and type conversion handled entirely in the Map.
    private Map<String, Object> taskToMap(Task task, int taskId, DocumentReference userRef) {
        Map<String, Object> map = new HashMap<>();
        map.put("taskId", taskId);
        map.put("userId", userRef); // Firestore reference type → User/{userId}
        map.put("title", task.getTitle());
        map.put("cateName", task.getCateName());
        map.put("dueDate", toFirestoreTimestamp(task.getDueDate())); // Firestore Timestamp
        map.put("isComplete", task.isComplete());
        return map;
    }

    // Helper: saves a task to the Task collection for the given userRef.
    // A user can have many tasks — no existence check needed.
    // Calls onSaved with the new taskId.
    private void saveTask(DocumentReference userRef, Task task, TaskSaveCallback onSaved) {
        int taskId = taskIdCounter.getAndIncrement();

        firestore.collection("Task").document(String.valueOf(taskId))
                .set(taskToMap(task, taskId, userRef))
                .addOnSuccessListener(aVoid -> {
                    System.out.println("Task saved with taskId=" + taskId
                            + " linked to " + userRef.getPath());
                    onSaved.onSaved(taskId);
                })
                .addOnFailureListener(e -> fail("Failed to write Task: " + e.getMessage()));
    }

    // Helper: fetches a single task document by taskId.
    // Returns a DocumentSnapshot — direct document fetch, not a query result.
    private void getTaskById(int taskId, TaskCallback callback) {
        firestore.collection("Task").document(String.valueOf(taskId)).get()
                .addOnSuccessListener(doc -> callback.onResult(doc.exists() ? doc : null))
                .addOnFailureListener(e -> fail("Failed to fetch task: " + e.getMessage()));
    }

    // Helper: fetches all task documents belonging to the given userRef.
    private void getTasksForUser(DocumentReference userRef, TasksCallback callback) {
        firestore.collection("Task")
                .whereEqualTo("userId", userRef)
                .get()
                .addOnSuccessListener(querySnapshot -> callback.onResult(
                        querySnapshot.size(),
                        querySnapshot.getDocuments().stream()
                                .map(d -> (QueryDocumentSnapshot) d)
                                .collect(Collectors.toList())))
                .addOnFailureListener(e -> fail("Failed to fetch tasks: " + e.getMessage()));
    }

    interface TaskSaveCallback {
        void onSaved(int taskId);
    }

    // Uses DocumentSnapshot — correct type for direct document fetches
    interface TaskCallback {
        void onResult(DocumentSnapshot doc);
    }

    interface TasksCallback {
        void onResult(int count, List<QueryDocumentSnapshot> docs);
    }

    // ---------------------------------------------------------------
    // Test 1: A task is saved to the Task collection with userId linkage
    // ---------------------------------------------------------------
    @Test
    public void testTaskSavedForUser() throws InterruptedException {
        System.out.println("\n--- Running testTaskSavedForUser ---");
        latch = new CountDownLatch(1);

        String email = "taskuser_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        String taskTitle = "Finish homework";
        String cateName = "Study";
        LocalDateTime dueDate = LocalDateTime.now().plusDays(1);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    User newUser = new User(email, password, userId);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                Task newTask = new Task(null, taskTitle, cateName, dueDate);

                                saveTask(userRef, newTask,
                                        taskId -> getTaskById(taskId, doc -> {
                                            assertNotNull("Task document should exist", doc);
                                            assertEquals("document ID should match taskId field",
                                                    String.valueOf(taskId), doc.getId());
                                            assertEquals("title should match", taskTitle, doc.getString("title"));
                                            assertEquals("cateName should match", cateName, doc.getString("cateName"));
                                            assertFalse("isComplete should be false", doc.getBoolean("isComplete"));
                                            assertNotNull("dueDate should be stored as Timestamp",
                                                    doc.getTimestamp("dueDate"));

                                            DocumentReference storedRef = doc.getDocumentReference("userId");
                                            assertNotNull("userId should be a DocumentReference", storedRef);
                                            assertEquals("userId ref should point to correct User document",
                                                    userRef.getPath(), storedRef.getPath());

                                            System.out.println("Task saved with taskId=" + taskId
                                                    + " linked to " + storedRef.getPath());
                                            latch.countDown();
                                        }));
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
    // Test 2: A user can have multiple tasks
    // ---------------------------------------------------------------
    @Test
    public void testUserCanHaveMultipleTasks() throws InterruptedException {
        System.out.println("\n--- Running testUserCanHaveMultipleTasks ---");
        latch = new CountDownLatch(1);

        String email = "multitask_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    User newUser = new User(email, password, userId);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                Task task1 = new Task(null, "Task One", "Work", LocalDateTime.now().plusDays(1));
                                Task task2 = new Task(null, "Task Two", "Personal", LocalDateTime.now().plusDays(2));
                                Task task3 = new Task(null, "Task Three", "Study", LocalDateTime.now().plusDays(3));

                                // Save tasks sequentially
                                saveTask(userRef, task1, taskId1 ->
                                        saveTask(userRef, task2, taskId2 ->
                                                saveTask(userRef, task3, taskId3 ->
                                                        getTasksForUser(userRef, (count, docs) -> {
                                                            assertEquals("User should have 3 tasks", 3, count);

                                                            System.out.println("All 3 tasks saved for userId=" + userId);
                                                            latch.countDown();
                                                        }))));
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
    // Test 3: A task can be edited
    // ---------------------------------------------------------------
    @Test
    public void testEditTask() throws InterruptedException {
        System.out.println("\n--- Running testEditTask ---");
        latch = new CountDownLatch(1);

        String email = "edittask_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        String originalTitle = "Original Title";
        String updatedTitle = "Updated Title";
        String updatedCateName = "Updated Category";
        LocalDateTime updatedDueDate = LocalDateTime.now().plusDays(5);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    User newUser = new User(email, password, userId);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                Task newTask = new Task(null, originalTitle, "Original Category",
                                        LocalDateTime.now().plusDays(1));

                                saveTask(userRef, newTask, taskId -> {
                                    Map<String, Object> updates = new HashMap<>();
                                    updates.put("title", updatedTitle);
                                    updates.put("cateName", updatedCateName);
                                    updates.put("dueDate", toFirestoreTimestamp(updatedDueDate));

                                    firestore.collection("Task").document(String.valueOf(taskId))
                                            .update(updates)
                                            .addOnSuccessListener(updateVoid -> {
                                                getTaskById(taskId, doc -> {
                                                    assertNotNull(doc);
                                                    assertEquals("title should be updated",
                                                            updatedTitle, doc.getString("title"));
                                                    assertEquals("cateName should be updated",
                                                            updatedCateName, doc.getString("cateName"));
                                                    assertNotNull("dueDate should still be a Timestamp",
                                                            doc.getTimestamp("dueDate"));

                                                    System.out.println("Task edited successfully: " + doc.getString("title"));
                                                    latch.countDown();
                                                });
                                            })
                                            .addOnFailureListener(e -> {
                                                fail("Failed to update task: " + e.getMessage());
                                                latch.countDown();
                                            });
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
    // Test 4: A task can be marked as complete
    // ---------------------------------------------------------------
    @Test
    public void testMarkTaskComplete() throws InterruptedException {
        System.out.println("\n--- Running testMarkTaskComplete ---");
        latch = new CountDownLatch(1);

        String email = "completetask_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    User newUser = new User(email, password, userId);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                Task newTask = new Task(null, "Complete me", "Work",
                                        LocalDateTime.now().plusDays(1));

                                saveTask(userRef, newTask, taskId -> {
                                    firestore.collection("Task").document(String.valueOf(taskId))
                                            .update("isComplete", true)
                                            .addOnSuccessListener(updateVoid -> {
                                                getTaskById(taskId, doc -> {
                                                    assertNotNull(doc);
                                                    assertTrue("isComplete should be true",
                                                            doc.getBoolean("isComplete"));

                                                    System.out.println("Task marked complete: taskId=" + taskId);
                                                    latch.countDown();
                                                });
                                            })
                                            .addOnFailureListener(e -> {
                                                fail("Failed to mark task complete: " + e.getMessage());
                                                latch.countDown();
                                            });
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
    // Test 5: A task with null dueDate defaults to current Timestamp
    // ---------------------------------------------------------------
    @Test
    public void testTaskDefaultDueDate() throws InterruptedException {
        System.out.println("\n--- Running testTaskDefaultDueDate ---");
        latch = new CountDownLatch(1);

        String email = "defaultdate_" + System.currentTimeMillis() + "@example.com";
        String password = "password123";
        int userId = userIdCounter.getAndIncrement();
        DocumentReference userRef = firestore.collection("User").document(String.valueOf(userId));

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    User newUser = new User(email, password, userId);

                    userRef.set(newUser)
                            .addOnSuccessListener(aVoid -> {
                                // null dueDate — should default to Timestamp.now()
                                Task newTask = new Task(null, "No due date task", "General", null);

                                saveTask(userRef, newTask, taskId -> {
                                    getTaskById(taskId, doc -> {
                                        assertNotNull(doc);
                                        assertNotNull("dueDate should default to current Timestamp when null",
                                                doc.getTimestamp("dueDate"));

                                        System.out.println("Task with null dueDate defaulted to Timestamp: "
                                                + doc.getTimestamp("dueDate"));
                                        latch.countDown();
                                    });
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