package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class JoinBusinessActivity extends LifecycleActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_join_business);
        DatabaseHelper database = new DatabaseHelper(this);
        SessionManager session = new SessionManager(this);
        EditText inviteCode = findViewById(R.id.joinInviteCode);
        Button join = findViewById(R.id.joinButton);
        Button back = findViewById(R.id.joinBackButton);

        join.setOnClickListener(view -> {
            String code = inviteCode.getText().toString().trim();
            if (code.isEmpty()) {
                inviteCode.setError("Enter an invite code");
                return;
            }
            Workspace workspace = database.getWorkspaceByInviteCode(code);
            if (workspace == null) {
                inviteCode.setError("Invite code not found");
                return;
            }
            boolean alreadyMember = false;
            for (WorkspaceMember member : database.getWorkspaceMembers(workspace.workspaceId)) {
                if (member.userId == session.getUserId()) {
                    alreadyMember = true;
                    break;
                }
            }
            if (!alreadyMember && !database.addWorkspaceMember(workspace.workspaceId, session.getUserId(),
                    session.getUserName(), null, "Partner")) {
                Toast.makeText(this, "Couldn't join this business. Please try again.", Toast.LENGTH_SHORT).show();
                return;
            }
            session.setActiveWorkspaceId(workspace.workspaceId);
            Toast.makeText(this, "You're now a member of " + workspace.businessName + ".", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            AnimationUtils.startDrillDown(this, intent);
        });
        back.setOnClickListener(view -> AnimationUtils.startDrillDown(
                this, new Intent(this, WorkspaceActivity.class)));
    }
}
