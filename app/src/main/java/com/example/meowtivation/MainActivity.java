package com.example.meowtivation;
import com.example.meowtivation.classes.PersonalManager;
import com.example.meowtivation.classes.StudyManager;
import com.example.meowtivation.classes.Task;
import com.example.meowtivation.classes.TaskManager;
import com.example.meowtivation.classes.WorkoutManager;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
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

    private void addFromManager(TaskManager manager, String category) {
        for (Task t : manager.getAllTask().values()) {
            String projectName = t.getProjName();
            if (projectName == null || projectName.isEmpty()) continue;

            projectsByCategory
                    .computeIfAbsent(category, k -> new LinkedHashSet<>())
                    .add(projectName.trim());
        }
    }
    Task newTask = new Task();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        // ⚡ Run on UI thread, but let Firebase callback happen naturally
        Task.loadAllTasks(allTasks -> {
            // allTasks is ready here on background thread

            // 1. Pass to each manager (no UI code in TaskManager)
            MainActivity.studyManager.loadTasks(allTasks, "Study");
            MainActivity.personalManager.loadTasks(allTasks, "Personal");
            MainActivity.workoutManager.loadTasks(allTasks, "Workout");


            // 2. Now update UI (this is safe because we’re already in callback)
            runOnUiThread(() -> {
                rebuildProjectsByCategory();
                showProjects("Study");
            });
        });

        Button btnPersonal = findViewById(R.id.btnPersonal);
        Button btnStudy    = findViewById(R.id.btnStudy);
        Button btnWorkout  = findViewById(R.id.btnWorkout);

        btnPersonal.setOnClickListener(v -> {
            showProjects("Personal");
            category = "Personal";
        });
        btnStudy.setOnClickListener(v    -> {
            showProjects("Study");
            category = "Study";
        });
        btnWorkout.setOnClickListener(v  -> {
            showProjects("Workout");
            category = "Workout";
        });


        Button btnlogout = findViewById(R.id.btnLogout);
        btnlogout.setOnClickListener(v -> {
            startActivity(new Intent(this, WelcomeActivity.class));
        });

        // Add button — show popup
        ImageButton btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> showAddProjectDialog());


    }

    private void rebuildProjectsByCategory() {
        projectsByCategory.clear();
        addFromManager(personalManager, "Personal");
        addFromManager(studyManager,    "Study");
        addFromManager(workoutManager,  "Workout");
    }



    private void showProjects(String category) {

        LinearLayout taskContainer = findViewById(R.id.taskContainer);
        taskContainer.removeAllViews();
        Set<String> projectNames = projectsByCategory.get(category);
        if (projectNames == null) return;

        for (String projectName : projectNames) {
            addProjectCard(projectName, category);
        }

        updateButtonLabels();
    }
    private void updateButtonLabels() {
        Button btnPersonal = findViewById(R.id.btnPersonal);
        Button btnStudy    = findViewById(R.id.btnStudy);
        Button btnWorkout  = findViewById(R.id.btnWorkout);

        int personalCount = projectsByCategory
                .getOrDefault("Personal", Collections.emptySet()).size();
        int studyCount    = projectsByCategory
                .getOrDefault("Study", Collections.emptySet()).size();
        int workoutCount  = projectsByCategory
                .getOrDefault("Workout", Collections.emptySet()).size();

        btnPersonal.setText("Personal (" + personalCount + ")");
        btnStudy.setText("Study (" + studyCount + ")");
        btnWorkout.setText("Workout (" + workoutCount + ")");
    }






    // show add project pop up
    private void showAddProjectDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.add_project);

        if (dialog.getWindow() != null) {
            // Transparent window so your `proj_border` image shows as the popup
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            // Optional: width ~85% of screen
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
            newTask.setProjName(projectName);
            newTask.setCateName(category);
            addProjectCard(projectName, category);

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
                        String date = String.format("%02d/%02d/%04d",dayOfMonth, month, year);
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
                etTaskName.setError("Please enter a project name");
                return;
            }

            if (TaskdueDate.isEmpty()) {
                etTaskDueDate.setError("Please enter a due date");
                return;
            }
            System.out.println(TaskdueDate);

            //add firebase here
            newTask.setTitle(TaskName);
            newTask.setDueDate(TaskdueDate);
            newTask.createTask();
            dialog.dismiss();

        });

        dialog.show();
    }



    //styling the card view of the project
    private void addProjectCard(String projectName, String category) {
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



        ProgressBar progressBar =
                new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 50
        );
        pbParams.setMargins(0, 10, 0, 16);
        progressBar.setLayoutParams(pbParams);
        progressBar.setProgressDrawable(getDrawable(R.drawable.progress_bar_style));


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
            startActivity(intent);
        });

    }
}
