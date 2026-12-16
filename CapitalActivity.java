package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CapitalActivity extends LifecycleActivity {
    private DatabaseHelper database;
    private SessionManager session;
    private long workspaceId;
    private TextView capitalTotal;
    private TextView allocationHeader;
    private LinearLayout capitalPartnerList;
    private LinearLayout profitPartnerList;
    private StackedEquityBarView equityBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_capital);
        database = new DatabaseHelper(this);
        database.seedDemoDataIfEmpty();
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();
        capitalTotal = findViewById(R.id.capitalTotal);
        allocationHeader = findViewById(R.id.allocationHeader);
        capitalPartnerList = findViewById(R.id.capitalPartnerList);
        profitPartnerList = findViewById(R.id.profitPartnerList);
        FrameLayout equityContainer = findViewById(R.id.equityBarContainer);
        equityBar = new StackedEquityBarView(this);
        equityContainer.addView(equityBar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        AppCompatButton ratioButton = findViewById(R.id.capitalRatioButton);
        AppCompatButton customButton = findViewById(R.id.customSplitButton);
        ratioButton.setSupportBackgroundTintList(null);
        customButton.setSupportBackgroundTintList(null);
        ratioButton.setOnClickListener(view -> {
            ratioButton.setBackgroundResource(R.drawable.bg_segmented_active);
            ratioButton.setTextColor(getColor(R.color.purple_primary));
            customButton.setBackgroundResource(R.drawable.bg_segmented_track);
            customButton.setTextColor(getColor(R.color.text_secondary));
            refreshCapital();
        });
        customButton.setOnClickListener(view -> Toast.makeText(this,
                "Custom split rules are coming soon.", Toast.LENGTH_SHORT).show());
        findViewById(R.id.addCapitalButton).setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, AddCapitalActivity.class)));
        BottomNavHelper.setup(this, BottomNavHelper.CAPITAL);
        refreshCapital();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null) {
            workspaceId = session.getActiveWorkspaceId();
            refreshCapital();
        }
    }

    private void refreshCapital() {
        if (workspaceId <= 0) {
            return;
        }
        Map<String, Double> totalsByPartner = new LinkedHashMap<>();
        for (CapitalEntry entry : database.getCapitalEntries(workspaceId)) {
            double previous = totalsByPartner.containsKey(entry.userName) ? totalsByPartner.get(entry.userName) : 0;
            totalsByPartner.put(entry.userName, previous + entry.amount);
        }
        double total = database.getCapitalTotal(workspaceId);
        double profit = database.getFinancialSummary(workspaceId).netProfit;
        allocationHeader.setText("Net Profit Allocation (" + ScreenUtils.money(profit) + ")");
        AnimationUtils.animateCountUp(capitalTotal, total, false);
        capitalPartnerList.removeAllViews();
        profitPartnerList.removeAllViews();

        List<Double> shares = new ArrayList<>();
        for (Map.Entry<String, Double> entry : totalsByPartner.entrySet()) {
            shares.add(entry.getValue());
            capitalPartnerList.addView(PartnerShareAdapter.createRow(this, entry.getKey(),
                    entry.getValue(), total, 0, false));
            profitPartnerList.addView(PartnerShareAdapter.createRow(this, entry.getKey(),
                    entry.getValue(), total, profit, true));
        }
        equityBar.setShares(shares);
    }
}
