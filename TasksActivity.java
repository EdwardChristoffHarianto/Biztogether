package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class TasksActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tasks);

        Button addTaskButton = findViewById(R.id.addTaskButton);
        Button navDashboard = findViewById(R.id.navDashboard);
        Button navFinances = findViewById(R.id.navFinances);
        Button navCapital = findViewById(R.id.navCapital);
        Button navTasks = findViewById(R.id.navTasks);

        navTasks.setBackgroundResource(R.drawable.bg_button_purple);
        navTasks.setTextColor(getColor(R.color.white));

        addTaskButton.setOnClickListener(v ->
                Toast.makeText(TasksActivity.this, "Add task is unfinished", Toast.LENGTH_SHORT).show());

        navDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, DashboardActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navFinances.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, FinancesActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navCapital.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, CapitalActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navTasks.setOnClickListener(v -> {
            Intent intent = new Intent(TasksActivity.this, TasksActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }
}
