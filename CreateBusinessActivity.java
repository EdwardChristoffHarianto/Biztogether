package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import java.util.Locale;
import java.util.UUID;

public class CreateBusinessActivity extends LifecycleActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_business);
        DatabaseHelper database = new DatabaseHelper(this);
        SessionManager session = new SessionManager(this);
        EditText businessName = findViewById(R.id.businessName);
        Button create = findViewById(R.id.businessCreateButton);
        Button back = findViewById(R.id.businessBackButton);

        create.setOnClickListener(view -> {
            String name = businessName.getText().toString().trim();
            if (name.isEmpty()) {
                businessName.setError("Enter a business name");
                return;
            }
            String inviteCode = "BIZ-" + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
            long workspaceId = database.createWorkspace(name, inviteCode, session.getUserId());
            if (workspaceId <= 0) {
                android.widget.Toast.makeText(this, "Couldn't create the business. Please try again.",
                        android.widget.Toast.LENGTH_SHORT).show();
                return;
            }
            database.addWorkspaceMember(workspaceId, session.getUserId(), session.getUserName(), null, "Owner");
            session.setActiveWorkspaceId(workspaceId);
            BottomSheetHelper.showAllSetSheet(this, "Business created",
                    "Your invite code is " + inviteCode, () -> AnimationUtils.startDrillDown(
                            this, new Intent(this, InvitePartnersActivity.class)));
        });
        back.setOnClickListener(view -> openWorkspaceList());
    }

    private void openWorkspaceList() {
        AnimationUtils.startDrillDown(this, new Intent(this, WorkspaceActivity.class));
    }
}
