package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class CapitalActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_capital);

        Button addCapitalButton = findViewById(R.id.addCapitalButton);
        Button navDashboard = findViewById(R.id.navDashboard);
        Button navFinances = findViewById(R.id.navFinances);
        Button navCapital = findViewById(R.id.navCapital);
        Button navTasks = findViewById(R.id.navTasks);

        navCapital.setBackgroundResource(R.drawable.bg_button_purple);
        navCapital.setTextColor(getColor(R.color.white));

        addCapitalButton.setOnClickListener(v ->
                Toast.makeText(CapitalActivity.this, "Add capital is unfinished", Toast.LENGTH_SHORT).show());

        navDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(CapitalActivity.this, DashboardActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navFinances.setOnClickListener(v -> {
            Intent intent = new Intent(CapitalActivity.this, FinancesActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navCapital.setOnClickListener(v -> {
            Intent intent = new Intent(CapitalActivity.this, CapitalActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navTasks.setOnClickListener(v -> {
            Intent intent = new Intent(CapitalActivity.this, TasksActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }
}
