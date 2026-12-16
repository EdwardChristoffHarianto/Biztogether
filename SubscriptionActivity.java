package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;

public class SubscriptionActivity extends LifecycleActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscription);
        SessionManager session = new SessionManager(this);
        findViewById(R.id.subscriptionUpgradeButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, UpgradeProActivity.class)));
        findViewById(R.id.subscriptionBackIcon).setOnClickListener(view -> finish());
        AppCompatButton monthly = findViewById(R.id.subscriptionMonthly);
        AppCompatButton yearly = findViewById(R.id.subscriptionYearly);
        TextView price = findViewById(R.id.subscriptionProPrice);
        TextView period = findViewById(R.id.subscriptionProPeriod);
        TextView trial = findViewById(R.id.subscriptionTrialLabel);
        monthly.setOnClickListener(view -> {
            monthly.setBackgroundResource(R.drawable.bg_segmented_active);
            monthly.setTextColor(getColor(R.color.purple_primary));
            yearly.setBackgroundResource(android.R.color.transparent);
            yearly.setTextColor(getColor(R.color.text_secondary));
            price.setText("RM 9.90");
            period.setText("/ month per team");
            trial.setText("1-month free trial");
        });
        yearly.setOnClickListener(view -> {
            yearly.setBackgroundResource(R.drawable.bg_segmented_active);
            yearly.setTextColor(getColor(R.color.purple_primary));
            monthly.setBackgroundResource(android.R.color.transparent);
            monthly.setTextColor(getColor(R.color.text_secondary));
            price.setText("RM 99");
            period.setText("/ year per team");
            trial.setText("1-month free trial and Save 17%");
        });
        monthly.setSupportBackgroundTintList(null);
        yearly.setSupportBackgroundTintList(null);
        Button back = findViewById(R.id.subscriptionBackButton);
        back.setText(session.isPro() ? "Back to dashboard" : "Maybe later");
        back.setOnClickListener(view -> {
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            AnimationUtils.startDrillDown(this, intent);
        });
    }
}
