package com.example.meowtivation;

//for classes
import com.example.meowtivation.classes.PersonalManager;
import com.example.meowtivation.classes.Pet;
import com.example.meowtivation.classes.ProductivityEngine;
import com.example.meowtivation.classes.StudyManager;
import com.example.meowtivation.classes.Task;
import com.example.meowtivation.classes.TaskManager;
import com.example.meowtivation.classes.WorkoutManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.FirebaseFirestore;


//for design
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

// for java
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    public static StudyManager studyManager = new StudyManager();
    public static PersonalManager personalManager = new PersonalManager();
    public static WorkoutManager workoutManager = new WorkoutManager();
    private static Map<String, Set<String>> projectsByCategory = new LinkedHashMap<>();
    private String category = "";
    public static String currentUserId;
    public static MainActivity instance;
    private Pet pet;
    private ImageView petImageView;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        instance = this;
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            currentUserId = auth.getCurrentUser().getUid();  // ← Firebase Auth's uid

        }
        checkDailyPenalty(currentUserId);


        setupButtons();


        Button btnlogout = findViewById(R.id.btnLogout);
        btnlogout.setOnClickListener(v -> {
            startActivity(new Intent(this, WelcomeActivity.class));
        });


        // Add button — show popup
        ImageButton btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> showAddProjectDialog());
        petImageView = findViewById(R.id.imgCat);


    }



    @Override
    protected void onResume() {
        super.onResume();
        this.pet = new Pet(currentUserId);
        loadpet(pet);
        loadAndShowDefault();
        updateButtonLabels();
    }

    private void setupButtons() {
        Button btnPersonal = findViewById(R.id.btnPersonal);
        Button btnStudy = findViewById(R.id.btnStudy);
        Button btnWorkout = findViewById(R.id.btnWorkout);

        btnPersonal.setOnClickListener(v -> loadAndShow("Personal"));
        btnStudy.setOnClickListener(v -> loadAndShow("Study"));
        btnWorkout.setOnClickListener(v -> loadAndShow("Workout"));
    }

    private boolean frameToggle = false;
    private Handler animHandler = new Handler();
    private Runnable animRunnable;


    private void updatePetImage(Pet pet) {
        stopAnimation();

        switch (pet.getState()) {
            case Happy:
                startAnimation(R.drawable.happy1, R.drawable.happy2);
                System.out.println("happy");
                break;
            case Normal:
                startAnimation(R.drawable.normal1, R.drawable.normal2);
                System.out.println("normal");
                break;
            case Tired:
                startAnimation(R.drawable.tired1, R.drawable.tired2);
                System.out.println("tired");
                break;
            case Stressed:
                startAnimation(R.drawable.stressed1, R.drawable.stressed2);
                System.out.println("stressed");
                break;
        }
    }

    private void startAnimation(int frame1, int frame2) {
        animRunnable = new Runnable() {
            @Override
            public void run() {
                petImageView.setImageResource(frameToggle ? frame1 : frame2);
                frameToggle = !frameToggle;
                animHandler.postDelayed(this, 500);
            }
        };
        animHandler.post(animRunnable);
    }



    private void stopAnimation() {
        if (animRunnable != null) {
            animHandler.removeCallbacks(animRunnable);
            animRunnable = null;
        }
        frameToggle = false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopAnimation();
    }


    private void checkDailyPenalty(String userId) {
        // 1. Get Today's Date
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // 2. Reference the "shadow" user data in Realtime Database
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        dbRef.child("lastProcessedDate").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String lastDate = task.getResult().getValue(String.class);

                // 3. Logic: If date is missing (null) or is from a previous day
                if (lastDate == null || !lastDate.equals(today)) {
                    // Execute penalty
                    System.out.println("Here minus point");
                    ProductivityEngine.loadPet(pet, userId);
                    ProductivityEngine.penalty(pet);

                    // 4. Update the date in DB so this doesn't run again until tomorrow
                    dbRef.child("lastProcessedDate").setValue(today);

                    Toast.makeText(this, "Daily update processed!", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadAndShowDefault() {
        loadAndShow("Study");
    }

    private void loadpet(Pet pet){
        ProductivityEngine.loadPet(pet, currentUserId);

    }


    public void updatePetUI(Pet pet) {
        TextView tvlvl = findViewById(R.id.tvlevel);
        tvlvl.setText("Level " + pet.getLevel());
        TextView tvXP = findViewById(R.id.tvXP);
        ProductivityEngine.updatePetFromTasks(pet);


        double xp = pet.getXp();

        int xpPerLevel = 200;
        ProgressBar progressBar = findViewById(R.id.pbCat);
        progressBar.setMax(xpPerLevel);
        progressBar.setProgress((int) xp);  // Only show progress within current level
        tvXP.setText("XP: " + (xp) + "/" + xpPerLevel);

        updatePetImage(pet);

        if (pet.getpetId() != null && !pet.getpetId().trim().isEmpty()) {
            pet.updatePet();
        }





    }



    private void loadAndShow(String category) {
        this.category = category;

//        showLoading(true);

        // Load specific manager
        switch (category) {
            case "Study":
                StudyManager.loadStudyTasks(manager -> {
                    studyManager = (StudyManager) manager;
                    runOnUiThread(() -> {
                        rebuildProjectsByCategory();
                        showProjects(category);

//                        showLoading(false);
                    });
                }, currentUserId);
                break;
            case "Personal":
                PersonalManager.loadPersonalTasks(manager -> {
                    personalManager = (PersonalManager) manager;
                    runOnUiThread(() -> {
                        rebuildProjectsByCategory();
                        showProjects(category);
//                        showLoading(false);
                    });
                }, currentUserId);
                break;
            case "Workout":
                WorkoutManager.loadWorkoutTasks(manager -> {
                    workoutManager = (WorkoutManager) manager;
                    runOnUiThread(() -> {
                        rebuildProjectsByCategory();
                        showProjects(category);
//                        showLoading(false);

                    });
                }, currentUserId);
                break;
        }
    }

//    private void showLoading(boolean show) {
//        ProgressBar progressBar = findViewById(R.id.);
//        if (progressBar != null) {
//            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
//        }
//    }

    private void rebuildProjectsByCategory() {
        projectsByCategory.clear();
        addFromManager(personalManager, "Personal");
        addFromManager(studyManager, "Study");
        addFromManager(workoutManager, "Workout");
    }

    private void addFromManager(TaskManager manager, String category) {
        for (Task t : manager.getAllTask().values()) {
            String projectName = t.getProjName();
            if (projectName == null || projectName.isEmpty()) continue;

            projectsByCategory
                    .computeIfAbsent(category, k -> new LinkedHashSet<>())
                    .add(projectName.trim());
        }
    }








    private void showProjects(String category) {
        LinearLayout taskContainer = findViewById(R.id.taskContainer);
        taskContainer.removeAllViews();

        TaskManager manager = null;
        if ("Study".equals(category))         manager = studyManager;
        else if ("Personal".equals(category)) manager = personalManager;
        else if ("Workout".equals(category))  manager = workoutManager;

        Map<String, Task> allTasks = manager != null ? manager.getAllTask() : new HashMap<>();

        Set<String> projectNames = projectsByCategory.get(category);
        if (projectNames == null) return;

        List<String> incompleteProjects = new ArrayList<>();
        List<String> completedProjects  = new ArrayList<>();

        for (String projectName : projectNames) {
            int totalTasks = 0, completeTasks = 0;
            for (Task task : allTasks.values()) {
                if (projectName.equalsIgnoreCase(task.getProjName())) {
                    totalTasks++;
                    if (task.isComplete()) completeTasks++;
                }
            }
            if (totalTasks == 0) continue; // skip empty projects
            if (completeTasks < totalTasks) incompleteProjects.add(projectName);
            else completedProjects.add(projectName);
        }

        // --- Incomplete section ---
        for (String projectName : incompleteProjects) {
            addProjectCard(projectName, category, allTasks); // pass allTasks!
        }


    }

    //update num in button
    private void updateButtonLabels() {
        Button btnPersonal = findViewById(R.id.btnPersonal);
        Button btnStudy = findViewById(R.id.btnStudy);
        Button btnWorkout = findViewById(R.id.btnWorkout);

        int personalCount = projectsByCategory
                .getOrDefault("Personal", Collections.emptySet()).size();

        int studyCount = projectsByCategory
                .getOrDefault("Study", Collections.emptySet()).size();

        int workoutCount = projectsByCategory
                .getOrDefault("Workout", Collections.emptySet()).size();


        btnPersonal.setText("Personal (" + personalCount + ")");
        btnStudy.setText("Study (" + studyCount + ")");
        btnWorkout.setText("Workout (" + workoutCount + ")");

    }



    // show add project pop up
    public String inputprojname;
    private void showAddProjectDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.add_project);
        if (dialog.getWindow() != null) {
            // Transparent window so your `proj_border` image shows as the popup
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            // Optional: width ~85% of screen || responsive
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        EditText etProjectName = dialog.findViewById(R.id.etProjectName);
        AppCompatButton btnSubmit = dialog.findViewById(R.id.btnSubmit);



        btnSubmit.setOnClickListener(v -> {
            String projectName = etProjectName.getText().toString().trim();
            if (projectName.isEmpty()) {
                etProjectName.setError("Please enter a project name");
                return;
            }


            //input firebase here
            inputprojname = projectName ;
            addProjectCard(projectName, category, new HashMap<>());

            showAddTaskDialog();
            dialog.dismiss();
        });

        dialog.show();
    }


    private void showAddTaskDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.add_task);

        if (dialog.getWindow() != null) {
            // Transparent window so your `proj_border` image shows as the popup
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            // Optional: width ~85% of screen
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        EditText etTaskName = dialog.findViewById(R.id.etTaskName);
        EditText etTaskDueDate = dialog.findViewById(R.id.etTaskDueDate);
        AppCompatButton btnSubmit = dialog.findViewById(R.id.btnSubmitTask);

        etTaskDueDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        String date = String.format("%02d/%02d/%04d",dayOfMonth, month+1, year);
                        etTaskDueDate.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();

        });

        btnSubmit.setOnClickListener(v -> {
            String TaskName = etTaskName.getText().toString().trim();
            String TaskdueDate = etTaskDueDate.getText().toString().trim();

            if (TaskName.isEmpty()) {
                etTaskName.setError("Please enter a task name");
                return;
            }
            if (TaskdueDate.isEmpty()) {
                etTaskDueDate.setError("Please enter a due date");
                return;
            }

            // Create BRAND‑NEW task every time
            Task newTask = new Task();
            newTask.setTitle(TaskName);
            newTask.setUserId(currentUserId);
            newTask.setProjName(inputprojname);   // must be set
            newTask.setCateName(category);      // must be set
            newTask.setDueDate(TaskdueDate);
            newTask.setComplete(false);


            newTask.createTask();  // ← this to send to firebase
            dialog.dismiss();
            loadAndShow(category);
            updatePetUI(pet);

        });

        dialog.show();
    }






    //styling the card view of the project
    private void addProjectCard(String projectName, String category, Map<String, Task> allTasks) {
        LinearLayout taskContainer = findViewById(R.id.taskContainer);

        //card layout
        LinearLayout newCard = new LinearLayout(this);
        newCard.setOrientation(LinearLayout.VERTICAL);
        newCard.setBackgroundResource(R.drawable.proj_border);

        newCard.setPadding(32, 32, 32, 32);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 24);
        newCard.setLayoutParams(cardParams);

        // Project title and due date Layout
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams container1 = new LinearLayout.LayoutParams(
                0,LinearLayout.LayoutParams.WRAP_CONTENT,1
        );
        container1.setMargins(0,14,0,3);
        words.setLayoutParams(container1);

        // image and container 1 layout
        LinearLayout imagelayout = new LinearLayout(this);
        imagelayout.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams container2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,LinearLayout.LayoutParams.WRAP_CONTENT
        );
        imagelayout.setLayoutParams(container2);


        ImageView imageView = new ImageView(this);
        imageView.setImageResource(R.drawable.bubble4);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(220, 200);
        imageView.setLayoutParams(params);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);


        TextView tvName = new TextView(this);
        tvName.setText(projectName);
        tvName.setTextColor(Color.WHITE);
        tvName.setTextSize(30);
        tvName.setTypeface(Typeface.MONOSPACE);
        tvName.setTypeface(null, Typeface.BOLD);





        int totalTasks = 0;
        int completeTasks = 0;


        for (Task task : allTasks.values()) {
            if (projectName.equalsIgnoreCase(task.getProjName())) {
                totalTasks++;
                if (task.isComplete()) {
                    completeTasks++;
                }
            }

        }

        int progressPercent = totalTasks > 0 ? (completeTasks * 100 / totalTasks) : 0;

        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setBackground(getResources().getDrawable(R.drawable.progress_bar_style, null));
        progressBar.setProgressDrawable(getResources().getDrawable(R.drawable.progress_fill, null));
        progressBar.setMax(100);
        progressBar.setProgress(progressPercent);

        LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 50
        );
        pbParams.setMargins(0, 10, 0, 16);
        progressBar.setLayoutParams(pbParams);


        words.addView(tvName);
        imagelayout.addView(imageView);
        imagelayout.addView(words);
        newCard.addView(imagelayout);
        newCard.addView(progressBar);

        // make it work like a button
        newCard.setClickable(true);
        newCard.setFocusable(true);
        newCard.setBackgroundResource(R.drawable.proj_border);

        taskContainer.addView(newCard);

        Toast.makeText(this, projectName + " added!", Toast.LENGTH_SHORT).show();

        newCard.setOnClickListener(v -> {
            Toast.makeText(this, "Clicked " + projectName, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, ProjectActivity.class);
            intent.putExtra("PROJECT_NAME", projectName);
            intent.putExtra("PROJECT_CATEGORY", category);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);
        });


    }
}
