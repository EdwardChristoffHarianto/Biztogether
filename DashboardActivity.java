package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

public class DashboardActivity extends LifecycleActivity {
    private DatabaseHelper database;
    private SessionManager session;
    private long workspaceId;
    private TextView workspaceTitle;
    private TextView revenueTotal;
    private TextView expensesTotal;
    private TextView netProfitTotal;
    private TextView dashboardPartnerSummary;
    private TextView pendingApprovalSummary;
    private LinearLayout recentTransactionsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        database = new DatabaseHelper(this);
        database.seedDemoDataIfEmpty();
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();
        if (workspaceId <= 0) {
            List<Workspace> workspaces = database.getWorkspaces();
            if (!workspaces.isEmpty()) {
                workspaceId = workspaces.get(0).workspaceId;
                session.setActiveWorkspaceId(workspaceId);
            }
        }

        workspaceTitle = findViewById(R.id.dashboardHeader);
        revenueTotal = findViewById(R.id.revenueTotal);
        expensesTotal = findViewById(R.id.expensesTotal);
        netProfitTotal = findViewById(R.id.netProfitTotal);
        dashboardPartnerSummary = findViewById(R.id.dashboardPartnerSummary);
        pendingApprovalSummary = findViewById(R.id.pendingApprovalSummary);
        recentTransactionsList = findViewById(R.id.recentTransactionsList);

        findViewById(R.id.dashboardHeader).setOnClickListener(view ->
                BottomSheetHelper.showChooseBusinessSheet(this));
        findViewById(R.id.dashboardPlanButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, SubscriptionActivity.class)));
        findViewById(R.id.analyticsButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, AnalyticsActivity.class)));
        findViewById(R.id.pendingApprovalCard).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, FinancesActivity.class)));
        findViewById(R.id.recordIncomeButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, RecordIncomeActivity.class)));
        findViewById(R.id.recordExpenseButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, RecordExpenseActivity.class)));
        findViewById(R.id.seeAllTransactions).setOnClickListener(view -> {
            Intent intent = new Intent(this, FinancesActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in_tab, R.anim.fade_out_tab);
        });
        BottomNavHelper.setup(this, BottomNavHelper.DASHBOARD);
        refreshDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) {
            workspaceId = session.getActiveWorkspaceId();
            refreshDashboard();
        }
    }

    private void refreshDashboard() {
        if (workspaceId <= 0) {
            return;
        }
        Workspace workspace = database.getWorkspace(workspaceId);
        if (workspace != null) {
            workspaceTitle.setText(workspace.businessName);
        }
        int partnerCount = database.getWorkspaceMembers(workspaceId).size();
        dashboardPartnerSummary.setText(partnerCount + (partnerCount == 1
                ? " partner · All synced" : " partners · All synced"));

        FinancialSummary summary = database.getFinancialSummary(workspaceId);
        AnimationUtils.animateCountUp(revenueTotal, summary.totalRevenue, false);
        AnimationUtils.animateCountUp(expensesTotal, summary.totalExpenses, false);
        AnimationUtils.animateCountUp(netProfitTotal, summary.netProfit, false);
        int pendingCount = database.getPendingApprovals(workspaceId).size();
        pendingApprovalSummary.setText(pendingCount + (pendingCount == 1
                ? " expense needs approval" : " expenses need approval"));

        recentTransactionsList.removeAllViews();
        List<BusinessTransaction> transactions = database.getTransactions(workspaceId);
        int shown = 0;
        for (BusinessTransaction transaction : transactions) {
            if (!"APPROVED".equals(transaction.status)) {
                continue;
            }
            if (shown >= 5) {
                break;
            }
            View row = TransactionAdapter.createRow(this, transaction, false, this::refreshDashboard);
            recentTransactionsList.addView(row, ScreenUtils.topMargin(this, 8));
            shown++;
        }
        AnimationUtils.applyListEntrance(recentTransactionsList);
    }
}
