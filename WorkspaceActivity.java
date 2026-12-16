package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;

import java.util.Calendar;
import java.util.List;

public class WorkspaceActivity extends LifecycleActivity {
    private DatabaseHelper database;
    private SessionManager session;
    private LinearLayout workspaceList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workspace);
        database = new DatabaseHelper(this);
        session = new SessionManager(this);
        workspaceList = findViewById(R.id.workspaceList);

        findViewById(R.id.workspaceCreateButton).setOnClickListener(view -> open(CreateBusinessActivity.class));
        findViewById(R.id.workspaceJoinButton).setOnClickListener(view -> open(JoinBusinessActivity.class));
        findViewById(R.id.workspaceUpgradeButton).setOnClickListener(view -> open(SubscriptionActivity.class));
        TextView planLabel = findViewById(R.id.workspacePlanLabel);
        TextView limitTitle = findViewById(R.id.workspaceLimitTitle);
        TextView limitDescription = findViewById(R.id.workspaceLimitDescription);
        AppCompatButton upgradeButton = findViewById(R.id.workspaceUpgradeButton);
        if (session.isPro()) {
            planLabel.setText("Pro Plan");
            limitTitle.setText("Unlimited room to build.");
            limitDescription.setText("Add another business whenever your team is ready.");
            upgradeButton.setText("+ Add a business");
            upgradeButton.setOnClickListener(view -> open(CreateBusinessActivity.class));
        }
        findViewById(R.id.workspaceSignOutButton).setOnClickListener(view -> {
            session.clearSession();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            AnimationUtils.startDrillDown(this, intent);
        });
        renderWorkspaces();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session != null) {
            int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            String greetingText = hour < 12 ? "Good morning"
                    : hour < 17 ? "Good afternoon" : "Good evening";
            String name = session.getUserName();
            TextView greeting = findViewById(R.id.workspaceGreeting);
            greeting.setText(name.isEmpty() ? greetingText + "." : greetingText + ", " + name + ".");
        }
        if (workspaceList != null && database != null) {
            renderWorkspaces();
        }
    }

    private void renderWorkspaces() {
        workspaceList.removeAllViews();
        List<Workspace> workspaces = database.getWorkspaces();
        int visibleCount = 0;
        for (Workspace workspace : workspaces) {
            if (!isMember(workspace)) {
                continue;
            }
            visibleCount++;
            LinearLayout choice = new LinearLayout(this);
            choice.setOrientation(LinearLayout.VERTICAL);
            choice.setPadding(dp(16), dp(14), dp(16), dp(12));
            choice.setBackgroundResource(R.drawable.bg_card_rounded);
            choice.setElevation(dp(1));

            LinearLayout heading = new LinearLayout(this);
            heading.setGravity(Gravity.CENTER_VERTICAL);
            choice.addView(heading);

            ImageView building = new ImageView(this);
            building.setImageResource(R.drawable.ic_building);
            building.setPadding(dp(10), dp(10), dp(10), dp(10));
            building.setBackgroundResource(R.drawable.bg_pill_badge);
            heading.addView(building, new LinearLayout.LayoutParams(dp(40), dp(40)));

            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            detailsParams.setMarginStart(dp(12));
            heading.addView(details, detailsParams);

            TextView title = new TextView(this);
            title.setText(workspace.businessName);
            title.setTextColor(getColor(R.color.text_primary));
            title.setTextSize(15);
            title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
            details.addView(title);

            TextView partners = new TextView(this);
            int partnerCount = database.getWorkspaceMembers(workspace.workspaceId).size();
            partners.setText(partnerCount + (partnerCount == 1 ? " Partner" : " Partners"));
            partners.setTextColor(getColor(R.color.text_secondary));
            partners.setTextSize(12);
            partners.setPadding(0, dp(3), 0, 0);
            details.addView(partners);

            ImageView chevron = new ImageView(this);
            chevron.setImageResource(R.drawable.ic_chevron_right);
            heading.addView(chevron, new LinearLayout.LayoutParams(dp(24), dp(24)));

            LinearLayout footer = new LinearLayout(this);
            footer.setGravity(Gravity.CENTER_VERTICAL);
            footer.setPadding(dp(52), dp(10), 0, 0);
            choice.addView(footer);

            TextView active = new TextView(this);
            active.setText("Active");
            active.setTextColor(getColor(R.color.status_green_text));
            active.setTextSize(10);
            active.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
            active.setPadding(dp(9), dp(5), dp(9), dp(5));
            active.setBackgroundResource(R.drawable.bg_btn_income_soft);
            footer.addView(active);

            TextView category = new TextView(this);
            category.setText("Operations · Retail");
            category.setTextColor(getColor(R.color.text_secondary));
            category.setTextSize(11);
            LinearLayout.LayoutParams categoryParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            categoryParams.setMarginStart(dp(9));
            footer.addView(category, categoryParams);

            choice.setClickable(true);
            choice.setFocusable(true);
            choice.setOnClickListener(view -> selectWorkspace(workspace));
            AnimationUtils.applyPressScale(choice);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.bottomMargin = dp(10);
            workspaceList.addView(choice, params);
        }
        if (visibleCount == 0) {
            TextView empty = new TextView(this);
            empty.setText("No businesses yet. Create one or join with an invite code.");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setTextSize(15);
            empty.setPadding(0, dp(12), 0, dp(12));
            workspaceList.addView(empty);
        }
    }

    private boolean isMember(Workspace workspace) {
        if (workspace.createdBy == session.getUserId()) {
            return true;
        }
        for (WorkspaceMember member : database.getWorkspaceMembers(workspace.workspaceId)) {
            if (member.userId == session.getUserId()) {
                return true;
            }
        }
        return false;
    }

    private void selectWorkspace(Workspace workspace) {
        session.setActiveWorkspaceId(workspace.workspaceId);
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        AnimationUtils.startDrillDown(this, intent);
    }

    private void open(Class<?> destination) {
        AnimationUtils.startDrillDown(this, new Intent(this, destination));
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
