package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class FinancesActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finances);

        Button approveButton = findViewById(R.id.approveButton);
        Button rejectButton = findViewById(R.id.rejectButton);
        TextView approvalStatus = findViewById(R.id.approvalStatus);
        Button navDashboard = findViewById(R.id.navDashboard);
        Button navFinances = findViewById(R.id.navFinances);
        Button navCapital = findViewById(R.id.navCapital);
        Button navTasks = findViewById(R.id.navTasks);

        navFinances.setBackgroundResource(R.drawable.bg_button_purple);
        navFinances.setTextColor(getColor(R.color.white));

        approveButton.setOnClickListener(v -> {
            approvalStatus.setText("Approved");
            Toast.makeText(FinancesActivity.this, "Expense approved", Toast.LENGTH_SHORT).show();
        });
        rejectButton.setOnClickListener(v -> {
            approvalStatus.setText("Rejected");
            Toast.makeText(FinancesActivity.this, "Expense rejected", Toast.LENGTH_SHORT).show();
        });

        navDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(FinancesActivity.this, DashboardActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navFinances.setOnClickListener(v -> {
            Intent intent = new Intent(FinancesActivity.this, FinancesActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navCapital.setOnClickListener(v -> {
            Intent intent = new Intent(FinancesActivity.this, CapitalActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
        navTasks.setOnClickListener(v -> {
            Intent intent = new Intent(FinancesActivity.this, TasksActivity.class);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }
}
