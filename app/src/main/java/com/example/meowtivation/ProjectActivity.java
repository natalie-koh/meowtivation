package com.example.meowtivation;

import static com.example.meowtivation.MainActivity.personalManager;
import static com.example.meowtivation.MainActivity.studyManager;
import static com.example.meowtivation.MainActivity.workoutManager;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import com.example.meowtivation.classes.PersonalManager;
import com.example.meowtivation.classes.StudyManager;
import com.example.meowtivation.classes.Task;
import com.example.meowtivation.classes.TaskManager;
import com.example.meowtivation.classes.WorkoutManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ProjectActivity extends AppCompatActivity {


    private LinearLayout containerOverdue, containerOngoing, containerComplete;
    private String projectName;
    private String projectCategory;

    // Store tasks in lists
    private List<String> overdueTasks = new ArrayList<>();
    private List<String> ongoingTasks = new ArrayList<>();
    private List<String> completeTasks = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project);

        projectName = getIntent().getStringExtra("PROJECT_NAME");
        projectCategory = getIntent().getStringExtra("PROJECT_CATEGORY");

        TextView tvProjectTitle = findViewById(R.id.tvProjectTitle);
        tvProjectTitle.setText(projectName != null ? projectName : "Project");

        containerOverdue = findViewById(R.id.containerOverdue);
        containerOngoing = findViewById(R.id.containerOngoing);
        containerComplete = findViewById(R.id.containerComplete);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Load real tasks for this project
        loadTasksForProject();
    }


    private void loadTasksForProject() {
        System.out.println("ProjectActivity: PROJECT_NAME = '" + projectName + "'");
        System.out.println("ProjectActivity: PROJECT_CATEGORY = '" + projectCategory + "'");

        TaskManager manager = null;
        switch (projectCategory.toLowerCase()) {
            case "personal":
                manager = personalManager;
                break;
            case "study":
                manager = studyManager;
                break;
            case "workout":
                manager = workoutManager;
                break;
            default:
                return;

        }



            containerOverdue.removeAllViews();
            containerOngoing.removeAllViews();
            containerComplete.removeAllViews();
            overdueTasks.clear();
            ongoingTasks.clear();
            completeTasks.clear();

            int matchedCount = 0;
            for (Task t : manager.getAllTask().values()) {
                System.out.println("Task in manager: title='" + t.getTitle()
                        + "', projName='" + t.getProjName()
                        + "', cateName='" + t.getCateName() + "'");

                // Safely compare projectName vs t.getProjName()
                if (t.getProjName() == null ||
                        !projectName.trim().equalsIgnoreCase(t.getProjName().trim())) {
                    System.out.println(" -> skipped: projectName not equal for this task");
                    continue;
                }

                matchedCount++;
                String status = "";
                if (t.isOverdue() && !t.isComplete()) {
                    status = "Overdue";
                } else if (t.isComplete()) {
                    status = "Complete";
                } else {
                    status = "Ongoing";
                }
                addTaskToSection(t.getTitle(), status);
            }

            System.out.println("ProjectActivity: tasks matched for project '" + projectName
                    + "': " + matchedCount);
        }

// Helper: convert Task -> Overdue/Ongoing/Complete
        private String getTaskStatus (Task t){
            if (t.isComplete()) {
                return "Complete";
            } else if (t.isOverdue()) {
                return "Overdue";
            } else {
                return "Ongoing";
            }
        }
        private void moveTaskToComplete (String taskName, LinearLayout taskRow, String fromSection){
            // Remove from current section
            switch (fromSection) {
                case "Overdue":
                    containerOverdue.removeView(taskRow);
                    overdueTasks.remove(taskName);
                    break;
                case "Ongoing":
                    containerOngoing.removeView(taskRow);
                    ongoingTasks.remove(taskName);
                    break;
            }

            // Mark as completed in the manager's Task
            TaskManager manager = getManagerByCategory(projectCategory);
            if (manager != null) {
                manager.getAllTask().values().stream()
                        .filter(t -> taskName.equals(t.getTitle()) && projectName.equals(t.getProjName()))
                        .findFirst()
                        .ifPresent(t -> t.setComplete(true));
            }

            // Add to complete
            addTaskToSection(taskName, "Complete");
            Toast.makeText(this, taskName + " completed!", Toast.LENGTH_SHORT).show();
        }

        private TaskManager getManagerByCategory (String category){
            switch (category.toLowerCase()) {
                case "personal":
                    return personalManager;
                case "study":
                    return studyManager;
                case "workout":
                    return workoutManager;
                default:
                    return null;
            }
        }


        private void addTaskToSection (String taskName, String status){
            // Create task row
            LinearLayout taskRow = new LinearLayout(this);
            taskRow.setOrientation(LinearLayout.HORIZONTAL);
            taskRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.setMargins(0, 0, 0, 12);
            taskRow.setLayoutParams(rowParams);

            // Task name
            TextView tvTask = new TextView(this);
            tvTask.setText(taskName);
            tvTask.setTextColor(Color.WHITE);
            tvTask.setTextSize(16f);
            tvTask.setTypeface(Typeface.MONOSPACE);
            tvTask.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ));

            // Checkbox
            CheckBox checkBox = new CheckBox(this);
            checkBox.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
            //must change the image view
            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    moveTaskToComplete(taskName, taskRow, status);
                }
            });


            // Complete tasks start checked
            if (status.equals("Complete")) {
                checkBox.setEnabled(false);
            }

            taskRow.addView(tvTask);
            taskRow.addView(checkBox);

            // Add to correct container
            switch (status) {
                case "Overdue":
                    containerOverdue.addView(taskRow);
                    overdueTasks.add(taskName);
                    break;
                case "Ongoing":
                    containerOngoing.addView(taskRow);
                    ongoingTasks.add(taskName);
                    break;
                case "Complete":
                    containerComplete.addView(taskRow);
                    completeTasks.add(taskName);
                    break;
            }
        }


}

