package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

public class FinancesActivity extends LifecycleActivity {
    private DatabaseHelper database;
    private SessionManager session;
    private long workspaceId;
    private LinearLayout pendingApprovalsList;
    private LinearLayout transactionHistoryList;
    private TextView pendingCount;
    private TextView exportProBadge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finances);
        database = new DatabaseHelper(this);
        database.seedDemoDataIfEmpty();
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();

        pendingApprovalsList = findViewById(R.id.pendingApprovalsList);
        transactionHistoryList = findViewById(R.id.transactionHistoryList);
        pendingCount = findViewById(R.id.pendingCount);
        exportProBadge = findViewById(R.id.exportProBadge);
        findViewById(R.id.exportButton).setOnClickListener(view -> {
            if (!session.isPro()) {
                Toast.makeText(this, "Exporting reports is a Pro feature", Toast.LENGTH_SHORT).show();
                AnimationUtils.startDrillDown(this, new Intent(this, SubscriptionActivity.class));
                return;
            }
            BottomSheetHelper.showExportShareSheet(this, workspaceId);
        });
        findViewById(R.id.addIncomeButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, RecordIncomeActivity.class)));
        findViewById(R.id.addExpenseButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, RecordExpenseActivity.class)));
        BottomNavHelper.setup(this, BottomNavHelper.FINANCES);
        refreshFinances();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) {
            workspaceId = session.getActiveWorkspaceId();
            exportProBadge.setVisibility(session.isPro() ? View.GONE : View.VISIBLE);
            refreshFinances();
        }
    }

    private void refreshFinances() {
        if (workspaceId <= 0) {
            return;
        }
        pendingApprovalsList.removeAllViews();
        transactionHistoryList.removeAllViews();

        List<BusinessTransaction> pending = database.getPendingApprovals(workspaceId);
        pendingCount.setText(pending.size() + (pending.size() == 1 ? " pending" : " pending"));
        if (pending.isEmpty()) {
            TextView empty = ScreenUtils.text(this, "No expense requests need approval.", 13,
                    getColor(R.color.text_secondary), false);
            pendingApprovalsList.addView(empty, ScreenUtils.topMargin(this, 10));
        }
        for (BusinessTransaction transaction : pending) {
            View card = ApprovalAdapter.createCard(this, transaction, this::updateApproval);
            pendingApprovalsList.addView(card, ScreenUtils.topMargin(this, 10));
        }

        for (BusinessTransaction transaction : database.getTransactions(workspaceId)) {
            if ("PENDING".equals(transaction.status)) {
                continue;
            }
            View row = TransactionAdapter.createRow(this, transaction, true, this::refreshFinances);
            transactionHistoryList.addView(row, ScreenUtils.topMargin(this, 8));
        }
        AnimationUtils.applyListEntrance(pendingApprovalsList);
        AnimationUtils.applyListEntrance(transactionHistoryList);
    }

    private void updateApproval(BusinessTransaction transaction, String status) {
        if (!database.updateTransactionStatus(transaction.transactionId, status)) {
            Toast.makeText(this, "The expense request could not be updated.", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, "Expense " + status.toLowerCase(), Toast.LENGTH_SHORT).show();
        refreshFinances();
    }
}
