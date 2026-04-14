package com.example.meowtivation;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meowtivation.classes.Task;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RequiresApi(api = Build.VERSION_CODES.O)
public class CalendarActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private RecyclerView rvTasks;
    private TextView tvSelectedDate;
    private TextView tvNoTasks;
    private TaskListAdapter adapter;

    private final List<Task> allUserTasks = new ArrayList<>();
    private final List<Task> taskListForDay = new ArrayList<>();
    private LocalDate selectedDate;

    private static final DateTimeFormatter TASK_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

        calendarView   = findViewById(R.id.calendarView);
        rvTasks        = findViewById(R.id.rvCalendarTasks);
        tvSelectedDate = findViewById(R.id.tvSelectedDate);
        tvNoTasks      = findViewById(R.id.tvNoTasks);

        adapter = new TaskListAdapter(taskListForDay);
        rvTasks.setLayoutManager(new LinearLayoutManager(this));
        rvTasks.setAdapter(adapter);

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        String userId = getIntent().getStringExtra("USER_ID");
        if (userId == null) userId = MainActivity.currentUserId;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            selectedDate = LocalDate.now();
        }

        loadAllTasksForUser(userId);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                selectedDate = LocalDate.of(year, month + 1, dayOfMonth);
                showTasksForSelectedDate();
            }
        });
    }

    private void loadAllTasksForUser(String userId) {
        rvTasks.setVisibility(View.GONE);
        tvNoTasks.setVisibility(View.GONE);

        FirebaseFirestore.getInstance()
                .collection("Task")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    allUserTasks.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Task t = doc.toObject(Task.class);
                        if (t != null) {
                            t.setTaskId(doc.getId());
                            allUserTasks.add(t);
                        }
                    }
                    showTasksForSelectedDate();
                })
                .addOnFailureListener(e -> {
                    tvNoTasks.setText("Failed to load tasks.");
                    tvNoTasks.setVisibility(View.VISIBLE);
                });
    }

    private void showTasksForSelectedDate() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || selectedDate == null) return;

        tvSelectedDate.setText("Tasks due: " + selectedDate.format(TASK_DATE_FORMAT));
        taskListForDay.clear();

        for (Task task : allUserTasks) {
            try {
                String dueDateVal = task.getDueDateVal();
                if (dueDateVal != null && !dueDateVal.isEmpty()) {
                    LocalDate dueDate = task.getDueDate(dueDateVal);
                    if (dueDate != null && dueDate.equals(selectedDate)) {
                        taskListForDay.add(task);
                    }
                }
            } catch (Exception e) {
                // skip unparseable dates
            }
        }

        if (taskListForDay.isEmpty()) {
            tvNoTasks.setVisibility(View.VISIBLE);
            rvTasks.setVisibility(View.GONE);
        } else {
            tvNoTasks.setVisibility(View.GONE);
            rvTasks.setVisibility(View.VISIBLE);
        }

        adapter.notifyDataSetChanged();
    }

    // ── Adapter ───────────────────────────────────────────────────────────────

    class TaskListAdapter extends RecyclerView.Adapter<TaskListAdapter.TaskViewHolder> {

        private final List<Task> tasks;

        TaskListAdapter(List<Task> tasks) { this.tasks = tasks; }

        @NonNull
        @Override
        public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout row = new LinearLayout(parent.getContext());
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(32, 28, 32, 28);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 0, 0, 20);
            row.setLayoutParams(params);
            row.setBackgroundResource(R.drawable.proj_border);
            return new TaskViewHolder(row);

        }

        @Override
        public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
            holder.bind(tasks.get(position));
        }

        @Override
        public int getItemCount() { return tasks.size(); }

        class TaskViewHolder extends RecyclerView.ViewHolder {
            private final LinearLayout container;

            TaskViewHolder(@NonNull View itemView) {
                super(itemView);
                container = (LinearLayout) itemView;
                container.setOrientation(LinearLayout.HORIZONTAL);
            }

            void bind(Task task) {
                container.removeAllViews();

                //image
                LinearLayout imagelayout = new LinearLayout(CalendarActivity.this);
                imagelayout.setOrientation(LinearLayout.VERTICAL);
                imagelayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));

                ImageView imageView = new ImageView(CalendarActivity.this);
                imageView.setImageResource(R.drawable.cat_task);
                LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(180, 160);
                imageView.setLayoutParams(imgParams);
                imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);


                TextView tvName = new TextView(CalendarActivity.this);
                tvName.setTextColor(Color.WHITE);
                tvName.setTextSize(26);
                tvName.setText(task.getTitle());
                tvName.setTypeface(null, Typeface.BOLD);

                imagelayout.addView(tvName);


                //proj + status

                LinearLayout pending = new LinearLayout(CalendarActivity.this);
                pending.setOrientation(LinearLayout.HORIZONTAL);
                pending.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.MATCH_PARENT));

                // Project name
                TextView tvProject = new TextView(container.getContext());
                tvProject.setText(task.getProjName());
                tvProject.setTextColor(Color.parseColor("#FFFFFF"));
                tvProject.setTextSize(18);
                tvProject.setTypeface(Typeface.MONOSPACE);
                tvProject.setMaxWidth((int) (180 * container.getContext().getResources().getDisplayMetrics().density));
                tvProject.setMaxLines(1);
                tvProject.setEllipsize(android.text.TextUtils.TruncateAt.END);
                pending.addView(tvProject);

                // Fixed spacer
                View spacer = new View(container.getContext());
                int spacerWidth = (int) (8 * container.getContext().getResources().getDisplayMetrics().density);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(spacerWidth, 0));
                pending.addView(spacer);



                // Status row
                String status = task.isComplete() ? " Done" : " ongoing";
                String overdue = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                        && task.isOverdue()) ? "  Overdue" : "";

                TextView tvStatus = new TextView(container.getContext());
                tvStatus.setText(status + overdue);
                tvStatus.setTextColor(task.isComplete()
                        ? Color.parseColor("#66BB6A")   // green for done
                        : Color.parseColor("#FFA726"));  // orange for pending
                tvStatus.setTextSize(18);
                tvStatus.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
                // Status — pushed to the right end
                LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                tvStatus.setLayoutParams(statusParams);
                pending.addView(tvStatus);

                imagelayout.addView(pending);

                container.addView(imageView);
                container.addView(imagelayout);
            }
        }
    }
}