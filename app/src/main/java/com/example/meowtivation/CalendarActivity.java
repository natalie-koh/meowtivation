package com.example.meowtivation;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meowtivation.classes.Task;
import com.example.meowtivation.views.EventDecorator;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import com.prolificinteractive.materialcalendarview.CalendarDay;
import com.prolificinteractive.materialcalendarview.MaterialCalendarView;
import com.prolificinteractive.materialcalendarview.OnDateSelectedListener;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@RequiresApi(api = Build.VERSION_CODES.O)
public class CalendarActivity extends AppCompatActivity {

    private RecyclerView rvTasks;
    private TextView tvSelectedDate;
    private TextView tvNoTasks;
    private TaskListAdapter adapter;

    private final List<Task> allUserTasks = new ArrayList<>();
    private final List<Task> taskListForDay = new ArrayList<>();
    private LocalDate selectedDate;


    private com.prolificinteractive.materialcalendarview.MaterialCalendarView calendarView;



    private static final DateTimeFormatter TASK_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendar);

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

        calendarView = findViewById(R.id.calendarView);

        calendarView.setOnDateChangedListener(new OnDateSelectedListener() {
            @Override
            public void onDateSelected(@NonNull MaterialCalendarView widget, @NonNull CalendarDay date, boolean selected) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Remove the + 1. CalendarDay.getMonth() usually aligns with LocalDate 1-12.
                    selectedDate = LocalDate.of(date.getYear(), date.getMonth(), date.getDay());
                    showTasksForSelectedDate();
                }
            }
        });


    }



    private void applyTaskDots(List<Task> tasks) {
        HashSet<CalendarDay> datesWithTasks = new HashSet<>();

        for (Task task : tasks) {
            String dateString = task.getDueDateVal();
            if (dateString != null && !dateString.isEmpty()) {
                // Use your existing helper to get LocalDate
                LocalDate localDate = task.getDueDate(dateString);
                if (localDate != null) {
                    // Convert to the library's CalendarDay format
                    // IMPORTANT: Check if your library needs date.getMonthValue() or similar
                    // Use this consistent conversion in both applyTaskDots and onDateSelected
                    CalendarDay day = CalendarDay.from(localDate.getYear(), localDate.getMonthValue(), localDate.getDayOfMonth());
                   datesWithTasks.add(day);
                }
            }
        }

        // Apply the dots to the calendar
        calendarView.removeDecorators(); // Always clear old dots before adding new ones
        calendarView.addDecorator(new EventDecorator(Color.parseColor("#03A9F4"), datesWithTasks));

        // This forces the calendar to redraw and show the new dots immediately
        calendarView.invalidateDecorators();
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
                    applyTaskDots(allUserTasks);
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
            String dueDateVal = task.getDueDateVal();
            if (dueDateVal != null && !dueDateVal.isEmpty()) {
                LocalDate taskDate = task.getDueDate(dueDateVal);

                if (taskDate != null) {
                    // Use isEqual for LocalDate comparison
                    if (taskDate.isEqual(selectedDate)) {
                        taskListForDay.add(task);
                    }
                }
            }
        }

        // Crucial: Update visibility and notify adapter
        if (taskListForDay.isEmpty()) {
            tvNoTasks.setVisibility(View.VISIBLE);
            rvTasks.setVisibility(View.GONE);
        } else {
            tvNoTasks.setVisibility(View.GONE);
            rvTasks.setVisibility(View.VISIBLE);
            adapter.notifyDataSetChanged(); // This refreshes the RecyclerView
        }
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
                int spacerWidth = (int) (70 * container.getContext().getResources().getDisplayMetrics().density);
                spacer.setLayoutParams(new LinearLayout.LayoutParams(spacerWidth, LinearLayout.LayoutParams.MATCH_PARENT));
                pending.addView(spacer);



                // Status row
                String status = "";
                String color ="";
                if (task.isComplete()){
                    status = "Complete";
                    color = "#00ff80";
                }
                else{
                    if (task.isOverdue()) {
                        status = "Overdue";
                        color = "#cc1d22";
                    }
                    else{
                        status = "Ongoing";
                        color = "#f7f440";
                    }
                }

                TextView tvStatus = new TextView(container.getContext());
                tvStatus.setText(status);
                tvStatus.setTextColor(Color.parseColor(color));  // orange for pending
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