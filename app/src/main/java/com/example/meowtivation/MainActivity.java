package com.example.meowtivation;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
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
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        Button btnlogout = findViewById(R.id.btnLogout);
        Button btnPersonal = findViewById(R.id.btnPersonal);
        Button btnStudy = findViewById(R.id.btnStudy);
        Button btnWorkout = findViewById(R.id.btnWorkout);
        btnlogout.setOnClickListener(v -> {
            startActivity(new Intent(this, WelcomeActivity.class));
        });

        // Add button — show popup
        ImageButton btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> showAddProjectDialog());


        // same listener for all three buttons


    }

    // button for categories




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
        EditText etDueDate = dialog.findViewById(R.id.etDueDate);
        AppCompatButton btnSubmit = dialog.findViewById(R.id.btnSubmit);

        etDueDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    (view, year, month, dayOfMonth) -> {
                        String date = dayOfMonth + "/" + (month + 1) + "/" + year;
                        etDueDate.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        btnSubmit.setOnClickListener(v -> {
            String projectName = etProjectName.getText().toString().trim();
            String dueDate = etDueDate.getText().toString().trim();

            if (projectName.isEmpty()) {
                etProjectName.setError("Please enter a project name");
                return;
            }

            if (dueDate.isEmpty()) {
                etDueDate.setError("Please enter a due date");
                return;
            }
            //input firebase here

            addProjectCard(projectName, dueDate);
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
                        String date = dayOfMonth + "/" + (month + 1) + "/" + year;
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

            //add firebase here
            dialog.dismiss();
        });

        dialog.show();
    }



    //styling the card view of the project
    private void addProjectCard(String projectName, String dueDate) {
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
        tvName.setTextSize(40);
        tvName.setTypeface(Typeface.MONOSPACE);



        TextView tvDue = new TextView(this);
        tvDue.setText("Due: " + dueDate);
        tvDue.setTextColor(Color.WHITE);
        tvDue.setTextSize(20);
        tvDue.setTypeface(Typeface.MONOSPACE);

        ProgressBar progressBar =
                new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        LinearLayout.LayoutParams pbParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 24
        );
        pbParams.setMargins(0, 16, 0, 0);
        progressBar.setLayoutParams(pbParams);
        progressBar.setProgressDrawable(getDrawable(R.drawable.progress_bar_style));


        words.addView(tvName);
        words.addView(tvDue);
        imagelayout.addView(imageView);
        imagelayout.addView(words);
        newCard.addView(imagelayout);
        newCard.addView(progressBar);

        taskContainer.addView(newCard);

        Toast.makeText(this, projectName + " added!", Toast.LENGTH_SHORT).show();

    }
}
