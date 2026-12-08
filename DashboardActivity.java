package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class DashboardActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Button recordIncomeButton = findViewById(R.id.recordIncomeButton);
        Button recordExpenseButton = findViewById(R.id.recordExpenseButton);
        Button navDashboard = findViewById(R.id.navDashboard);
        Button navFinances = findViewById(R.id.navFinances);
        Button navCapital = findViewById(R.id.navCapital);
        Button navTasks = findViewById(R.id.navTasks);

        navDashboard.setBackgroundResource(R.drawable.bg_button_purple);
        navDashboard.setTextColor(getColor(R.color.white));

        recordIncomeButton.setOnClickListener(v ->
                Toast.makeText(DashboardActivity.this, "Record income is unfinished", Toast.LENGTH_SHORT).show());
        recordExpenseButton.setOnClickListener(v ->
                Toast.makeText(DashboardActivity.this, "Record expense is unfinished", Toast.LENGTH_SHORT).show());

        navDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, DashboardActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navFinances.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, FinancesActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navCapital.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, CapitalActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navTasks.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, TasksActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }
}
