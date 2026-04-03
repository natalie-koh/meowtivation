package com.example.meowtivation;

import static com.example.meowtivation.MainActivity.personalManager;
import static com.example.meowtivation.MainActivity.studyManager;
import static com.example.meowtivation.MainActivity.workoutManager;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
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
    private String user_id;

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
        user_id = getIntent().getStringExtra("USER_ID");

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

    @Override
    protected void onResume() {
        super.onResume();
        loadTasksForProject();
    }


    private void loadTasksForProject() {
        TaskManager manager = getManagerByCategory(projectCategory);
        if (manager == null) return;

        containerOverdue.removeAllViews();
        containerOngoing.removeAllViews();
        containerComplete.removeAllViews();

        overdueTasks.clear();
        ongoingTasks.clear();
        completeTasks.clear();

        String currentUserId = MainActivity.currentUserId;

        for (Task t : manager.getAllTask().values()) {
            String tProj = (t.getProjName() != null) ? t.getProjName().trim() : "";
            String currentProj = (projectName != null) ? projectName.trim() : "";
            String tUserId = (t.getUserId() != null) ? t.getUserId().trim() : "";

            // Filter by current user ID AND project name
            if (currentProj.equalsIgnoreCase(tProj) && currentUserId.equals(tUserId)) {
                String status = getTaskStatus(t);
                String dateText = t.getDueDateVal();
                addTaskToSection(t.getTitle(), status, dateText);
                System.out.println(dateText);
            }
        }
    }



    private String getTaskStatus(Task t) {
        if (t.isComplete()) {
            return "Complete";
        } else if (t.isOverdue()) {
            return "Overdue";
        } else {
            return "Ongoing";
        }
    }

        private void moveTaskToComplete (String taskName, LinearLayout taskRow, String fromSection, String dueDate){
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
            addTaskToSection(taskName, "Complete", dueDate);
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


        private void addTaskToSection (String taskName, String status, String dueDate){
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
            EditText tvTask = new EditText(this);
            tvTask.setText(taskName);
            tvTask.setBackground(null);
            tvTask.setTextColor(Color.parseColor("#228CF6"));
            tvTask.setTextSize(20f);
            tvTask.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            tvTask.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            tvTask.setOnEditorActionListener((v, actionId, event) -> {
                // Check if the user pressed the "Done" action or the Enter key
                String newTitle = tvTask.getText().toString().trim();

                if (!newTitle.isEmpty()) {
                    // 1. Find the actual Task object in your manager
                    TaskManager manager = getManagerByCategory(projectCategory);
                    if (manager != null) {
                        manager.getAllTask().values().stream()
                                .filter(t -> taskName.equals(t.getTitle()) && projectName.equals(t.getProjName()))
                                .findFirst()
                                .ifPresent(t -> {
                                    // 2. Update the local object
                                    t.setTitle(newTitle);
                                    t.editTask();

                                    Toast.makeText(this, "Title updated!", Toast.LENGTH_SHORT).show();

                                    // 4. Remove focus from the EditText to hide the keyboard
                                    tvTask.clearFocus();
                                });
                    }
                }
                return false; // Return false to close the keyboard automatically
            });
            tvTask.setSingleLine(true); // Prevents Enter from making a new line
            tvTask.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);

            // Task name
            TextView tvdueDate = new TextView(this);
            tvdueDate.setText(dueDate);
            tvdueDate.setTextColor(Color.parseColor("#228CF6"));
            tvdueDate.setTextSize(17f);
            tvdueDate.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            tvdueDate.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
            ));

            tvdueDate.setGravity(Gravity.END);


            // Checkbox
            ImageView checkboxImage = new ImageView(this);
            checkboxImage.setImageResource(R.drawable.ic_unchecked); // unchecked state
            checkboxImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);

            int sizeInDp = 30;
            int sizeInPx = (int) (sizeInDp * getResources().getDisplayMetrics().density);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(sizeInPx, sizeInPx);
            params.setMargins(10, 0, 40, 0);
            checkboxImage.setLayoutParams(params);

            boolean[] isChecked = {false};

            checkboxImage.setOnClickListener(v -> {
                isChecked[0] = !isChecked[0];

                if (isChecked[0]) {
                    checkboxImage.setImageResource(R.drawable.ic_checked);
                    moveTaskToComplete(taskName, taskRow, status, dueDate);
                } else {
                    checkboxImage.setImageResource(R.drawable.ic_unchecked);
                }
            });




            // Complete tasks start checked
            if (status.equals("Complete")) {
                checkboxImage.setImageResource(R.drawable.ic_checked);
                isChecked[0] = true;
                TaskManager manager = getManagerByCategory(projectCategory);
                if (manager != null) {
                    manager.getAllTask().values().stream()
                            .filter(t -> taskName.equals(t.getTitle()) && projectName.equals(t.getProjName()))
                            .findFirst()
                            .ifPresent(t -> {
                                // 2. Update the local object
                                t.setComplete(true);
                                t.editTask();

                                Toast.makeText(this, "Title updated!", Toast.LENGTH_SHORT).show();

                                // 4. Remove focus from the EditText to hide the keyboard
                                tvTask.clearFocus();
                            });
                }
            }

            taskRow.addView(checkboxImage);
            taskRow.addView(tvTask);
            taskRow.addView(tvdueDate);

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

