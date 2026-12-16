package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class UpgradeProActivity extends LifecycleActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upgrade_pro);
        DatabaseHelper database = new DatabaseHelper(this);
        SessionManager session = new SessionManager(this);
        Button upgrade = findViewById(R.id.upgradeConfirmButton);
        Button back = findViewById(R.id.upgradeBackButton);

        upgrade.setOnClickListener(view -> {
            if (database.setUserPro(session.getUserId(), true)) {
                session.setPro(true);
                BottomSheetHelper.showAllSetSheet(this, "Pro is active",
                        "BizTogether Pro is now active for your account.", () -> {
                            Intent intent = new Intent(this, DashboardActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                            AnimationUtils.startDrillDown(this, intent);
                        });
            } else {
                Toast.makeText(this, "Couldn't update your subscription. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
        back.setOnClickListener(view -> AnimationUtils.startDrillDown(
                this, new Intent(this, SubscriptionActivity.class)));
    }
}
