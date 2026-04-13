package com.example.meowtivation;

import static com.example.meowtivation.MainActivity.personalManager;
import static com.example.meowtivation.MainActivity.studyManager;
import static com.example.meowtivation.MainActivity.workoutManager;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meowtivation.classes.PersonalManager;
import com.example.meowtivation.classes.Pet;
import com.example.meowtivation.classes.ProductivityEngine;
import com.example.meowtivation.classes.StudyManager;
import com.example.meowtivation.classes.Task;
import com.example.meowtivation.classes.TaskManager;
import com.example.meowtivation.classes.WorkoutManager;

import java.util.ArrayList;
import java.util.List;

public class TaskActivity extends AppCompatActivity {

    private String projectName, projectCategory, user_id, section;
    private LinearLayout taskContainer;
    private List<Task> taskList = new ArrayList<>();
    public static Pet pet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.task);

        projectName = getIntent().getStringExtra("PROJECT_NAME");
        projectCategory = getIntent().getStringExtra("PROJECT_CATEGORY");
        user_id = getIntent().getStringExtra("USER_ID");
        section = getIntent().getStringExtra("SECTION"); // "Ongoing", "Overdue", "Complete"

        // Set the title banner to the section name
        TextView tvPageTitle = findViewById(R.id.tvPageTitle);
        tvPageTitle.setText(section != null ? section : "Tasks");

        taskContainer = findViewById(R.id.taskContainer);

        AppCompatButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Load pet
        pet = new Pet();
        ProductivityEngine.loadPet(pet, user_id, null);

        loadTasks();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    // ─── Load tasks from the correct manager ───────────────────────────────────

    private void loadTasks() {
        switch (projectCategory) {
            case "Study":
                StudyManager.loadStudyTasks(manager -> {
                    MainActivity.studyManager = (StudyManager) manager;
                    runOnUiThread(() -> populateTasks(manager));
                }, user_id);
                break;
            case "Personal":
                PersonalManager.loadPersonalTasks(manager -> {
                    MainActivity.personalManager = (PersonalManager) manager;
                    runOnUiThread(() -> populateTasks(manager));
                }, user_id);
                break;
            case "Workout":
                WorkoutManager.loadWorkoutTasks(manager -> {
                    MainActivity.workoutManager = (WorkoutManager) manager;
                    runOnUiThread(() -> populateTasks(manager));
                }, user_id);
                break;
        }
    }

    // ─── Filter tasks by section and populate ──────────────────────────────────

    private void populateTasks(TaskManager manager) {
        taskContainer.removeAllViews();
        taskList.clear();

        for (Task t : manager.getAllTask().values()) {
            String tProj = (t.getProjName() != null) ? t.getProjName().trim() : "";
            String currentProj = (projectName != null) ? projectName.trim() : "";
            String tUserId = (t.getUserId() != null) ? t.getUserId().trim() : "";

            if (!currentProj.equalsIgnoreCase(tProj) || !user_id.equals(tUserId)) continue;

            String status = getTaskStatus(t);
            if (status.equals(section)) {
                taskList.add(t);
            }
        }

        for (Task t : taskList) {
            if (section.equals("Ongoing")) {
                addOngoingTaskRow(t, manager);
            }else if(section.equals("Overdue")){
                addOverdueTaskRow(t, manager);
            }
            else {
                addLockedTaskRow(t);
            }
        }


    }

    private String getTaskStatus(Task t) {
        if (t.isComplete()) return "Complete";
        else if (t.isOverdue()) return "Overdue";
        else return "Ongoing";
    }

    private TaskManager getManagerByCategory(String category) {
        switch (category.toLowerCase()) {
            case "personal": return personalManager;
            case "study":    return studyManager;
            case "workout":  return workoutManager;
            default:         return null;
        }
    }
    // ─── OVERDUE row — checkbox + change title─────────────

    private void addOverdueTaskRow(Task task, TaskManager manager) {
        // Outer swipeable wrapper (needed so we can remove the whole row on swipe)
        LinearLayout taskRow = new LinearLayout(this);
        taskRow.setOrientation(LinearLayout.HORIZONTAL);
        taskRow.setGravity(Gravity.CENTER_VERTICAL);
        taskRow.setTag(task.getTaskId()); // tag with taskId for swipe lookup

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.setMargins(0, 0, 0, 12);
        taskRow.setLayoutParams(rowParams);

        // Checkbox
        ImageView checkboxImage = new ImageView(this);
        checkboxImage.setImageResource(R.drawable.ic_unchecked);
        checkboxImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int sizePx = (int) (30 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams cbParams = new LinearLayout.LayoutParams(sizePx, sizePx);
        cbParams.setMargins(10, 0, 40, 0);
        checkboxImage.setLayoutParams(cbParams);

        boolean[] isChecked = {false};

        checkboxImage.setOnClickListener(v -> {
            isChecked[0] = !isChecked[0];
            if (isChecked[0]) {
                checkboxImage.setImageResource(R.drawable.ic_checked);

                TaskManager m = getManagerByCategory(projectCategory);
                if (m != null) {
                    m.getAllTask().values().stream()
                            .filter(t -> task.getTitle().equals(t.getTitle()) && projectName.equals(t.getProjName()))
                            .findFirst()
                            .ifPresent(t -> {
                                t.setComplete(true);
                                t.editTask();

                                double xp = m.calculateXP(t);
                                if (pet != null) {
                                    pet.gainXP(xp);
                                    pet.levelUp();
                                    pet.updatePet();
                                }
                            });
                }

                // Move visually — remove from ongoing and reload
                taskContainer.removeView(taskRow);
                Toast.makeText(this, task.getTitle() + " completed!", Toast.LENGTH_SHORT).show();

            } else {
                checkboxImage.setImageResource(R.drawable.ic_unchecked);
            }
        });

        // Editable task title
        EditText tvTask = new EditText(this);
        tvTask.setText(task.getTitle());
        tvTask.setBackground(null);
        tvTask.setTextColor(Color.parseColor("#228CF6"));
        tvTask.setTextSize(20f);
        tvTask.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvTask.setSingleLine(true);
        tvTask.setImeOptions(EditorInfo.IME_ACTION_DONE);
        tvTask.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        tvTask.setOnEditorActionListener((v, actionId, event) -> {
            String newTitle = tvTask.getText().toString().trim();
            if (!newTitle.isEmpty()) {
                TaskManager m = getManagerByCategory(projectCategory);
                if (m != null) {
                    m.getAllTask().values().stream()
                            .filter(t -> task.getTitle().equals(t.getTitle()) && projectName.equals(t.getProjName()))
                            .findFirst()
                            .ifPresent(t -> {
                                t.setTitle(newTitle);
                                t.editTask();
                                Toast.makeText(this, "Title updated!", Toast.LENGTH_SHORT).show();
                                tvTask.clearFocus();
                            });
                }
            }
            return false;
        });

        // Due date
        TextView tvDueDate = new TextView(this);
        tvDueDate.setText(task.getDueDateVal());
        tvDueDate.setTextColor(Color.parseColor("#228CF6"));
        tvDueDate.setTextSize(17f);
        tvDueDate.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvDueDate.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));
        tvDueDate.setGravity(Gravity.END);

        taskRow.addView(checkboxImage);
        taskRow.addView(tvTask);
        taskRow.addView(tvDueDate);

        taskContainer.addView(taskRow);
    }

    // ─── ONGOING row — checkbox + editable title + swipe-to-delete ─────────────

    private void addOngoingTaskRow(Task task, TaskManager manager) {
        // Outer swipeable wrapper (needed so we can remove the whole row on swipe)
        LinearLayout taskRow = new LinearLayout(this);
        taskRow.setOrientation(LinearLayout.HORIZONTAL);
        taskRow.setGravity(Gravity.CENTER_VERTICAL);
        taskRow.setTag(task.getTaskId()); // tag with taskId for swipe lookup

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.setMargins(0, 0, 0, 12);
        taskRow.setLayoutParams(rowParams);

        // Checkbox
        ImageView checkboxImage = new ImageView(this);
        checkboxImage.setImageResource(R.drawable.ic_unchecked);
        checkboxImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        int sizePx = (int) (30 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams cbParams = new LinearLayout.LayoutParams(sizePx, sizePx);
        cbParams.setMargins(10, 0, 40, 0);
        checkboxImage.setLayoutParams(cbParams);

        boolean[] isChecked = {false};

        checkboxImage.setOnClickListener(v -> {
            isChecked[0] = !isChecked[0];
            if (isChecked[0]) {
                checkboxImage.setImageResource(R.drawable.ic_checked);

                TaskManager m = getManagerByCategory(projectCategory);
                if (m != null) {
                    m.getAllTask().values().stream()
                            .filter(t -> task.getTitle().equals(t.getTitle()) && projectName.equals(t.getProjName()))
                            .findFirst()
                            .ifPresent(t -> {
                                t.setComplete(true);
                                t.editTask();

                                double xp = m.calculateXP(t);
                                if (pet != null) {
                                    pet.gainXP(xp);
                                    pet.levelUp();
                                    pet.updatePet();
                                }
                            });
                }

                // Move visually — remove from ongoing and reload
                taskContainer.removeView(taskRow);
                Toast.makeText(this, task.getTitle() + " completed!", Toast.LENGTH_SHORT).show();

            } else {
                checkboxImage.setImageResource(R.drawable.ic_unchecked);
            }
        });

        // Editable task title
        EditText tvTask = new EditText(this);
        tvTask.setText(task.getTitle());
        tvTask.setBackground(null);
        tvTask.setTextColor(Color.parseColor("#228CF6"));
        tvTask.setTextSize(20f);
        tvTask.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvTask.setSingleLine(true);
        tvTask.setImeOptions(EditorInfo.IME_ACTION_DONE);
        tvTask.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        tvTask.setOnEditorActionListener((v, actionId, event) -> {
            String newTitle = tvTask.getText().toString().trim();
            if (!newTitle.isEmpty()) {
                TaskManager m = getManagerByCategory(projectCategory);
                if (m != null) {
                    m.getAllTask().values().stream()
                            .filter(t -> task.getTitle().equals(t.getTitle()) && projectName.equals(t.getProjName()))
                            .findFirst()
                            .ifPresent(t -> {
                                t.setTitle(newTitle);
                                t.editTask();
                                Toast.makeText(this, "Title updated!", Toast.LENGTH_SHORT).show();
                                tvTask.clearFocus();
                            });
                }
            }
            return false;
        });

        // Due date
        TextView tvDueDate = new TextView(this);
        tvDueDate.setText(task.getDueDateVal());
        tvDueDate.setTextColor(Color.parseColor("#228CF6"));
        tvDueDate.setTextSize(17f);
        tvDueDate.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvDueDate.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));
        tvDueDate.setGravity(Gravity.END);

        taskRow.addView(checkboxImage);
        taskRow.addView(tvTask);
        taskRow.addView(tvDueDate);

        // Add swipe-to-delete via touch listener on the row itself
        taskRow.setOnTouchListener(new SwipeToDelete(taskRow, () -> {
            // Delete from Firebase
            TaskManager m = getManagerByCategory(projectCategory);
            if (m != null) {
                m.getAllTask().values().stream()
                        .filter(t -> task.getTitle().equals(t.getTitle()) && projectName.equals(t.getProjName()))
                        .findFirst()
                        .ifPresent(t -> t.deleteTask());
            }
            taskContainer.removeView(taskRow);
            taskList.remove(task);
            Toast.makeText(this, task.getTitle() + " deleted", Toast.LENGTH_SHORT).show();
        }));

        taskContainer.addView(taskRow);
    }

    // ─── LOCKED row — view only, checked state for complete ────────────────────

    private void addLockedTaskRow(Task task) {
        LinearLayout taskRow = new LinearLayout(this);
        taskRow.setOrientation(LinearLayout.HORIZONTAL);
        taskRow.setGravity(Gravity.CENTER_VERTICAL);
        taskRow.setAlpha(0.6f); // visually locked

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        rowParams.setMargins(0, 0, 0, 12);
        taskRow.setLayoutParams(rowParams);

        // Checkbox — non-clickable
        ImageView checkboxImage = new ImageView(this);
        checkboxImage.setImageResource(
                task.isComplete() ? R.drawable.ic_checked : R.drawable.ic_unchecked
        );
        checkboxImage.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        checkboxImage.setClickable(false);
        int sizePx = (int) (30 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams cbParams = new LinearLayout.LayoutParams(sizePx, sizePx);
        cbParams.setMargins(10, 0, 40, 0);
        checkboxImage.setLayoutParams(cbParams);

        // Task title — non-editable TextView
        TextView tvTask = new TextView(this);
        tvTask.setText(task.getTitle());
        tvTask.setTextColor(Color.parseColor("#228CF6"));
        tvTask.setTextSize(20f);
        tvTask.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvTask.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // Due date
        TextView tvDueDate = new TextView(this);
        tvDueDate.setText(task.getDueDateVal());
        tvDueDate.setTextColor(Color.parseColor("#228CF6"));
        tvDueDate.setTextSize(17f);
        tvDueDate.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tvDueDate.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        ));
        tvDueDate.setGravity(Gravity.END);

        taskRow.addView(checkboxImage);
        taskRow.addView(tvTask);
        taskRow.addView(tvDueDate);

        taskContainer.addView(taskRow);
    }


}