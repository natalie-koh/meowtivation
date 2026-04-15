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
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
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
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import android.graphics.drawable.ColorDrawable;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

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
    private ProjectAdapter projectAdapter;
    private ItemTouchHelper currentSwipeHelper;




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

        Button btnCalendar = findViewById(R.id.btnCalendar);
        btnCalendar.setOnClickListener(v -> {
            Intent intent = new Intent(this, CalendarActivity.class);
            intent.putExtra("USER_ID", currentUserId);
            startActivity(intent);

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
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("users").child(userId);

        dbRef.child("lastProcessedDate").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String lastDate = task.getResult().getValue(String.class);
                if (lastDate == null || !lastDate.equals(today)) {

                    // NOW pet loads first, then penalty applies
                    ProductivityEngine.loadPet(pet, userId, () -> {
                        ProductivityEngine.penalty(pet);
                        pet.updatePet(); // save the penalized XP back to Firestore
                    });

                    System.out.println("the last process date works");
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
        ProductivityEngine.loadPet(pet, currentUserId, () -> {
            runOnUiThread(() -> updatePetUI(pet)); // ← only called once Firebase responds
        });

    }


    public void updatePetUI(Pet pet) {
        TextView tvlvl = findViewById(R.id.tvlevel);
        tvlvl.setText("Level " + pet.getLevel());
        TextView tvXP = findViewById(R.id.tvXP);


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
        RecyclerView taskContainer = findViewById(R.id.taskContainer);
        View emptyState = findViewById(R.id.emptyStateLayout); // add this to your XML

        TaskManager manager = null;
        if ("Study".equals(category))         manager = studyManager;
        else if ("Personal".equals(category)) manager = personalManager;
        else if ("Workout".equals(category))  manager = workoutManager;

        Map<String, Task> allTasks = manager != null ? manager.getAllTask() : new HashMap<>();

        Set<String> projectNamesSet = projectsByCategory.get(category);

        List<String> incompleteProjects = new ArrayList<>();
        if (projectNamesSet != null) {                          // fix: null guard was missing a return
            for (String projectName : projectNamesSet) {
                int totalTasks = 0, completeTasks = 0;
                for (Task task : allTasks.values()) {
                    if (projectName.equalsIgnoreCase(task.getProjName())) {
                        totalTasks++;
                        if (task.isComplete()) completeTasks++;
                    }
                }
                if (totalTasks == 0) continue;
                if (completeTasks < totalTasks) incompleteProjects.add(projectName);
            }
        }

        // Show cat empty state when there's nothing to display
        if (incompleteProjects.isEmpty()) {
            taskContainer.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
        } else {
            taskContainer.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);

            projectAdapter = new ProjectAdapter(incompleteProjects, allTasks, category);
            projectAdapter.setOnProjectDeletedListener(deletedProject -> {
                Set<String> set = projectsByCategory.get(category);
                if (set != null) set.remove(deletedProject);
                updateButtonLabels();
            });
            taskContainer.setLayoutManager(new LinearLayoutManager(this));
            taskContainer.setAdapter(projectAdapter);
            if (currentSwipeHelper != null) {
                currentSwipeHelper.attachToRecyclerView(null);
            }
            currentSwipeHelper = projectAdapter.attachSwipeToDelete();
            currentSwipeHelper.attachToRecyclerView(taskContainer);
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
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText etProjectName = dialog.findViewById(R.id.etProjectName);
        AppCompatButton btnSubmit = dialog.findViewById(R.id.btnSubmit);

        btnSubmit.setOnClickListener(v -> {
            String projectName = etProjectName.getText().toString().trim();
            if (projectName.isEmpty()) {
                etProjectName.setError("Please enter a project name");
                return;
            }
            inputprojname = projectName;
            showAddTaskDialog();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showAddTaskDialog() {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.add_task);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            dialog.getWindow().setLayout(
                    (int) (getResources().getDisplayMetrics().widthPixels * 0.85),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText etTaskName    = dialog.findViewById(R.id.etTaskName);
        EditText etTaskDueDate = dialog.findViewById(R.id.etTaskDueDate);
        AppCompatButton btnSubmit = dialog.findViewById(R.id.btnSubmitTask);

        etTaskDueDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        etTaskDueDate.setText(String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        btnSubmit.setOnClickListener(v -> {
            String taskName    = etTaskName.getText().toString().trim();
            String taskDueDate = etTaskDueDate.getText().toString().trim();

            if (taskName.isEmpty())    { etTaskName.setError("Please enter a task name");    return; }
            if (taskDueDate.isEmpty()) { etTaskDueDate.setError("Please enter a due date");  return; }

            Task newTask = new Task();
            newTask.setTitle(taskName);
            newTask.setUserId(currentUserId);
            newTask.setProjName(inputprojname);
            newTask.setCateName(category);
            newTask.setDueDate(taskDueDate);
            newTask.setComplete(false);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                newTask.createTask();
            }
            dialog.dismiss();



        });

        dialog.show();

    }


    // =========================================================================
    // Inner class: ProjectAdapter  (replaces the separate ProjectAdapter.java)
    // =========================================================================
    interface OnProjectDeletedListener {
        void onProjectDeleted(String projectName);
    }

    private class ProjectAdapter extends RecyclerView.Adapter<ProjectAdapter.ProjectViewHolder> {



        private final List<String>       projectNames;
        private final Map<String, Task>  allTasks;
        private final String             category;
        private OnProjectDeletedListener deleteListener;

        ProjectAdapter(List<String> projectNames, Map<String, Task> allTasks, String category) {
            this.projectNames = projectNames;
            this.allTasks     = allTasks;
            this.category     = category;
        }

        void setOnProjectDeletedListener(OnProjectDeletedListener l) { this.deleteListener = l; }

        // ── Swipe-to-delete ──────────────────────────────────────────────────

        ItemTouchHelper attachSwipeToDelete() {
            ColorDrawable background = new ColorDrawable(Color.parseColor("#E53935"));

            Paint textPaint = new Paint();
            textPaint.setColor(Color.WHITE);
            textPaint.setTextSize(48f);
            textPaint.setAntiAlias(true);
            textPaint.setTypeface(Typeface.DEFAULT_BOLD);

            return new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

                @Override
                public boolean onMove(@NonNull RecyclerView r,
                                      @NonNull RecyclerView.ViewHolder v,
                                      @NonNull RecyclerView.ViewHolder t) { return false; }

                @Override
                public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                    int position = viewHolder.getBindingAdapterPosition();

                    if (position == RecyclerView.NO_POSITION ||
                            projectNames == null ||
                            position >= projectNames.size()) {
                        notifyDataSetChanged();
                        return;
                    }

                    String projectName = projectNames.get(position);

                    // Get the right manager
                    TaskManager manager = null;
                    if ("Study".equals(category))         manager = studyManager;
                    else if ("Personal".equals(category)) manager = personalManager;
                    else if ("Workout".equals(category))  manager = workoutManager;

                    // Delete each task from Firestore + remove from in-memory manager
                    if (manager != null) {
                        List<String> keysToRemove = new ArrayList<>();
                        for (Map.Entry<String, Task> entry : manager.getAllTask().entrySet()) {
                            Task t = entry.getValue();
                            if (projectName.equalsIgnoreCase(t.getProjName())
                                    && category.equalsIgnoreCase(t.getCateName())) { // ← check project name and category name
                                entry.getValue().deleteTask();
                                keysToRemove.add(entry.getKey());
                            }
                        }
                        for (String key : keysToRemove) {
                            manager.getAllTask().remove(key); // ← cleans up in-memory map
                        }
                    }

                    // Remove from UI
                    projectNames.remove(position);
                    notifyItemRemoved(position);

                    if (deleteListener != null) deleteListener.onProjectDeleted(projectName);

                    Toast.makeText(viewHolder.itemView.getContext(),
                            "\"" + projectName + "\" deleted", Toast.LENGTH_SHORT).show();
                }


                @Override
                public void onChildDraw(@NonNull Canvas c,
                                        @NonNull RecyclerView recyclerView,
                                        @NonNull RecyclerView.ViewHolder viewHolder,
                                        float dX, float dY,
                                        int actionState, boolean isCurrentlyActive) {
                    View item = viewHolder.itemView;
                    if (dX < 0) {
                        background.setBounds(
                                item.getRight() + (int) dX, item.getTop(),
                                item.getRight(), item.getBottom());
                        background.draw(c);

                        float textY = item.getTop() + (item.getBottom() - item.getTop()) / 2f + 18f;
                        c.drawText("Delete", item.getRight() - 200f, textY, textPaint);
                    }
                    super.onChildDraw(c, recyclerView, viewHolder,
                            dX, dY, actionState, isCurrentlyActive);
                }
            });
        }

        // ── RecyclerView boilerplate ──────────────────────────────────────────

        @NonNull
        @Override
        public ProjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ProjectViewHolder(buildCardView());
        }

        @Override
        public void onBindViewHolder(@NonNull ProjectViewHolder holder, int position) {
            holder.bind(projectNames.get(position));
        }

        @Override
        public int getItemCount() { return projectNames.size(); }

        // ── ViewHolder ────────────────────────────────────────────────────────

        class ProjectViewHolder extends RecyclerView.ViewHolder {
            ProjectViewHolder(@NonNull View itemView) { super(itemView); }

            void bind(String projectName) {
                LinearLayout card = (LinearLayout) itemView;
                card.removeAllViews();

                // Count tasks for progress bar
                int totalTasks = 0, completeTasks = 0;
                for (Task task : allTasks.values()) {
                    if (projectName.equalsIgnoreCase(task.getProjName())) {
                        totalTasks++;
                        if (task.isComplete()) completeTasks++;
                    }
                }
                int progressPercent = totalTasks > 0 ? (completeTasks * 100 / totalTasks) : 0;

                // Image + title row
                LinearLayout imagelayout = new LinearLayout(MainActivity.this);
                imagelayout.setOrientation(LinearLayout.HORIZONTAL);
                imagelayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));

                ImageView imageView = new ImageView(MainActivity.this);
                imageView.setImageResource(R.drawable.cat_task);
                LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(180, 160);
                imageView.setLayoutParams(imgParams);
                imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);

                LinearLayout words = new LinearLayout(MainActivity.this);
                words.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams wordsParams = new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
                wordsParams.setMargins(0, 20, 0, 30);
                words.setLayoutParams(wordsParams);
                words.setGravity(android.view.Gravity.BOTTOM);

                TextView tvName = new TextView(MainActivity.this);
                tvName.setText(projectName);
                tvName.setTextColor(Color.WHITE);
                tvName.setTextSize(26);
                tvName.setTypeface(null, Typeface.BOLD);
                words.addView(tvName);

                imagelayout.addView(imageView);
                imagelayout.addView(words);

                // Progress bar
                ProgressBar progressBar = new ProgressBar(
                        MainActivity.this, null, android.R.attr.progressBarStyleHorizontal);
                progressBar.setBackground(
                        getResources().getDrawable(R.drawable.progress_bar_style, null));
                progressBar.setProgressDrawable(
                        getResources().getDrawable(R.drawable.progress_fill, null));
                progressBar.setMax(100);
                progressBar.setProgress(progressPercent);
                LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 50);
                pbParams.setMargins(0, 10, 0, 16);
                progressBar.setLayoutParams(pbParams);

                card.addView(imagelayout);
                card.addView(progressBar);

                // Click → open ProjectActivity
                card.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, ProjectActivity.class);
                    intent.putExtra("PROJECT_NAME",     projectName);
                    intent.putExtra("PROJECT_CATEGORY", category);
                    intent.putExtra("USER_ID",          currentUserId);
                    startActivity(intent);
                });
            }
        }

        // ── Card view factory (mirrors your original addProjectCard style) ────

        private LinearLayout buildCardView() {
            LinearLayout card = new LinearLayout(MainActivity.this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundResource(R.drawable.proj_border);
            card.setPadding(32, 32, 32, 32);
            card.setClickable(true);
            card.setFocusable(true);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 24);
            card.setLayoutParams(params);
            return card;
        }
    }
}
