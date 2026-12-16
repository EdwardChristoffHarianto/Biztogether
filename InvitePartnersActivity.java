package com.example.biztogether;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.content.Context;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class InvitePartnersActivity extends LifecycleActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invite_partners);
        DatabaseHelper database = new DatabaseHelper(this);
        SessionManager session = new SessionManager(this);
        Workspace workspace = database.getWorkspace(session.getActiveWorkspaceId());
        TextView business = findViewById(R.id.inviteBusinessName);
        TextView code = findViewById(R.id.inviteCode);
        LinearLayout memberList = findViewById(R.id.inviteMemberList);
        Button copy = findViewById(R.id.inviteCopyButton);
        Button done = findViewById(R.id.inviteDoneButton);

        if (workspace == null) {
            business.setText("No active business selected");
            code.setText("Select or create a business to view its invite code.");
            copy.setEnabled(false);
        } else {
            business.setText(workspace.businessName);
            code.setText(workspace.inviteCode);
            copy.setOnClickListener(view -> {
                ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                clipboard.setPrimaryClip(ClipData.newPlainText("BizTogether invite code", workspace.inviteCode));
                Toast.makeText(this, "Invite code copied.", Toast.LENGTH_SHORT).show();
            });
            List<WorkspaceMember> members = database.getWorkspaceMembers(workspace.workspaceId);
            for (WorkspaceMember member : members) {
                TextView row = new TextView(this);
                row.setText(member.memberName + "  ·  " + member.role);
                row.setTextSize(15);
                row.setTextColor(getColor(R.color.text_primary));
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(12), dp(12), dp(12));
                memberList.addView(row, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            }
            if (members.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No partners have joined yet.");
                empty.setTextColor(getColor(R.color.text_secondary));
                memberList.addView(empty);
            }
        }
        done.setOnClickListener(view -> {
            if (workspace == null) {
                AnimationUtils.startDrillDown(this, new Intent(this, WorkspaceActivity.class));
            } else {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                AnimationUtils.startDrillDown(this, intent);
            }
        });
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
