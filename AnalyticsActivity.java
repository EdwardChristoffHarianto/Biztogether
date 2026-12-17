package com.example.biztogether;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalyticsActivity extends LifecycleActivity {
    private static final int MONTH_COUNT = 6;
    private static final int[] DONUT_COLORS = {
            Color.rgb(108, 59, 170), Color.rgb(59, 130, 246), Color.rgb(245, 158, 11),
            Color.rgb(16, 185, 129), Color.rgb(156, 163, 175), Color.rgb(239, 68, 68)
    };

    private DatabaseHelper database;
    private SessionManager session;
    private long workspaceId;
    private TextView revenueTotal;
    private TextView expensesTotal;
    private TextView profitTotal;
    private TextView periodLabel;
    private LinearLayout proContent;
    private LinearLayout expenseLegend;
    private RevenueAreaChartView revenueChart;
    private ExpenseDonutChartView expenseChart;
    private ProfitTrendsChartView profitChart;
    private TextView bestMonthInsight;
    private TextView expenseInsight;
    private TextView marginInsight;
    private TextView workspaceName;
    private TextView planBadge;
    private TextView exportProBadge;
    private List<BusinessTransaction> approvedTransactions = new ArrayList<>();
    private String selectedStartDate;
    private String selectedEndDate;
    private boolean customRangeApplied;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        database = new DatabaseHelper(this);
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();

        revenueTotal = findViewById(R.id.analyticsRevenueTotal);
        expensesTotal = findViewById(R.id.analyticsExpensesTotal);
        profitTotal = findViewById(R.id.analyticsProfitTotal);
        periodLabel = findViewById(R.id.analyticsPeriodLabel);
        proContent = findViewById(R.id.analyticsProContent);
        expenseLegend = findViewById(R.id.expenseLegend);
        revenueChart = findViewById(R.id.revenueAreaChart);
        expenseChart = findViewById(R.id.expenseDonutChart);
        profitChart = findViewById(R.id.profitTrendsChart);
        bestMonthInsight = findViewById(R.id.bestMonthInsight);
        expenseInsight = findViewById(R.id.expenseInsight);
        marginInsight = findViewById(R.id.marginInsight);
        workspaceName = findViewById(R.id.analyticsWorkspaceName);
        planBadge = findViewById(R.id.analyticsPlanBadge);
        exportProBadge = findViewById(R.id.analyticsExportProBadge);

        findViewById(R.id.analyticsBackButton).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.analyticsDateButton).setOnClickListener(view ->
                BottomSheetHelper.showCustomDateRangeSheet(this, (start, end) -> {
                    selectedStartDate = start;
                    selectedEndDate = end;
                    customRangeApplied = true;
                    renderAnalytics(false);
                }));
        findViewById(R.id.analyticsExportButton).setOnClickListener(view -> {
            if (!session.isPro()) {
                Toast.makeText(this, "Exporting reports is a Pro feature", Toast.LENGTH_SHORT).show();
                AnimationUtils.startDrillDown(this, new Intent(this, SubscriptionActivity.class));
                return;
            }
            BottomSheetHelper.showExportShareSheet(this, workspaceId);
        });
        Button upgradeButton = findViewById(R.id.analyticsUpgradeButton);
        upgradeButton.setOnClickListener(view ->
                AnimationUtils.startDrillDown(this, new Intent(this, SubscriptionActivity.class)));
        AnimationUtils.applyPressScale(upgradeButton);

        boolean isPro = session.isPro();
        exportProBadge.setVisibility(isPro ? View.GONE : View.VISIBLE);
        planBadge.setText(isPro ? "PRO" : "FREE");
        Workspace workspace = database.getWorkspace(workspaceId);
        if (workspace != null) {
            workspaceName.setText(workspace.businessName);
        }
        proContent.setVisibility(isPro ? View.VISIBLE : View.GONE);
        findViewById(R.id.analyticsFreeUpgradeCard).setVisibility(isPro ? View.GONE : View.VISIBLE);
        selectedStartDate = firstDayOfRecentMonths();
        selectedEndDate = formatDate(System.currentTimeMillis());
        renderAnalytics(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null && session != null) {
            workspaceId = session.getActiveWorkspaceId();
            if (proContent != null) {
                boolean isPro = session.isPro();
                exportProBadge.setVisibility(isPro ? View.GONE : View.VISIBLE);
                planBadge.setText(isPro ? "PRO" : "FREE");
                Workspace workspace = database.getWorkspace(workspaceId);
                if (workspace != null) {
                    workspaceName.setText(workspace.businessName);
                }
                proContent.setVisibility(isPro ? View.VISIBLE : View.GONE);
                findViewById(R.id.analyticsFreeUpgradeCard).setVisibility(isPro ? View.GONE : View.VISIBLE);
                renderAnalytics(true);
            }
        }
    }

    private void renderAnalytics(boolean useWorkspaceSummary) {
        if (workspaceId <= 0) {
            setTotals(0, 0, 0, false);
            return;
        }

        FinancialSummary summary = database.getFinancialSummary(workspaceId);
        List<BusinessTransaction> transactions = database.getTransactions(workspaceId);
        approvedTransactions = new ArrayList<>();
        for (BusinessTransaction transaction : transactions) {
            if ("APPROVED".equalsIgnoreCase(transaction.status)) {
                approvedTransactions.add(transaction);
            }
        }

        double revenue = summary.totalRevenue;
        double expenses = summary.totalExpenses;
        if (!useWorkspaceSummary) {
            double[] rangeTotals = totalsForSelectedRange();
            revenue = rangeTotals[0];
            expenses = rangeTotals[1];
        }
        setTotals(revenue, expenses, revenue - expenses, true);

        if (session.isPro()) {
            renderCharts();
        }
    }

    private void setTotals(double revenue, double expenses, double profit, boolean animate) {
        if (animate) {
            AnimationUtils.animateCountUp(revenueTotal, revenue, true);
            AnimationUtils.animateCountUp(expensesTotal, expenses, true);
            AnimationUtils.animateCountUp(profitTotal, profit, true);
        } else {
            revenueTotal.setText(formatMoney(revenue));
            expensesTotal.setText(formatMoney(expenses));
            profitTotal.setText(formatMoney(profit));
        }
        profitTotal.setTextColor(profit < 0 ? getColor(R.color.status_red_text) : getColor(R.color.purple_primary));
    }

    private void renderCharts() {
        long startMillis = parseDate(selectedStartDate);
        long endMillis = parseDate(selectedEndDate);
        periodLabel.setText(startMillis >= 0 && endMillis >= 0
                ? selectedStartDate + " — " + selectedEndDate : "Recent six months");

        double[] monthlyRevenue = new double[MONTH_COUNT];
        double[] monthlyExpenses = new double[MONTH_COUNT];
        String[] monthLabels = new String[MONTH_COUNT];
        Calendar firstMonth = Calendar.getInstance();
        firstMonth.set(Calendar.DAY_OF_MONTH, 1);
        firstMonth.set(Calendar.HOUR_OF_DAY, 0);
        firstMonth.set(Calendar.MINUTE, 0);
        firstMonth.set(Calendar.SECOND, 0);
        firstMonth.set(Calendar.MILLISECOND, 0);
        firstMonth.add(Calendar.MONTH, -(MONTH_COUNT - 1));
        Calendar monthCursor = (Calendar) firstMonth.clone();
        for (int i = 0; i < MONTH_COUNT; i++) {
            monthLabels[i] = new SimpleDateFormat("MMM", Locale.getDefault()).format(monthCursor.getTime());
            monthCursor.add(Calendar.MONTH, 1);
        }

        Map<String, Double> categoryExpenses = new HashMap<>();
        double rangeRevenue = 0;
        double rangeExpenses = 0;
        for (BusinessTransaction transaction : approvedTransactions) {
            long created = parseTimestamp(transaction.createdAt);
            if (created < 0) {
                continue;
            }
            if (startMillis >= 0 && endMillis >= 0 && (created < startMillis || created > endOfDate(endMillis))) {
                continue;
            }
            if ("INCOME".equalsIgnoreCase(transaction.type)) {
                rangeRevenue += transaction.amount;
            } else if ("EXPENSE".equalsIgnoreCase(transaction.type)) {
                rangeExpenses += transaction.amount;
                String category = transaction.category == null || transaction.category.trim().isEmpty()
                        ? "Other" : transaction.category.trim();
                Double current = categoryExpenses.get(category);
                categoryExpenses.put(category, (current == null ? 0 : current) + transaction.amount);
            }

            Calendar transactionMonth = Calendar.getInstance();
            transactionMonth.setTimeInMillis(created);
            int monthIndex = monthIndex(firstMonth, transactionMonth);
            if (monthIndex >= 0 && monthIndex < MONTH_COUNT) {
                if ("INCOME".equalsIgnoreCase(transaction.type)) {
                    monthlyRevenue[monthIndex] += transaction.amount;
                } else if ("EXPENSE".equalsIgnoreCase(transaction.type)) {
                    monthlyExpenses[monthIndex] += transaction.amount;
                }
            }
        }

        if (customRangeApplied) {
            setTotals(rangeRevenue, rangeExpenses, rangeRevenue - rangeExpenses, true);
        } else {
            FinancialSummary summary = database.getFinancialSummary(workspaceId);
            setTotals(summary.totalRevenue, summary.totalExpenses, summary.netProfit, true);
        }

        revenueChart.setData(monthlyRevenue, monthLabels);
        profitChart.setData(monthlyRevenue, monthlyExpenses, monthLabels);
        updateExpenseChart(categoryExpenses, rangeExpenses);
        updateInsights(monthlyRevenue, monthlyExpenses, rangeRevenue, rangeExpenses);
    }

    private void updateExpenseChart(Map<String, Double> categories, double totalExpenses) {
        List<Map.Entry<String, Double>> sorted = new ArrayList<>(categories.entrySet());
        Collections.sort(sorted, (left, right) -> Double.compare(right.getValue(), left.getValue()));
        int count = Math.min(5, sorted.size());
        String[] names = new String[count];
        double[] values = new double[count];
        expenseLegend.removeAllViews();
        for (int i = 0; i < count; i++) {
            Map.Entry<String, Double> entry = sorted.get(i);
            names[i] = entry.getKey();
            values[i] = entry.getValue();
            addLegendRow(names[i], values[i], DONUT_COLORS[i % DONUT_COLORS.length]);
        }
        if (sorted.size() > count && count > 0) {
            double other = 0;
            for (int i = count; i < sorted.size(); i++) {
                other += sorted.get(i).getValue();
            }
            names[count - 1] = "Other";
            values[count - 1] += other;
            if (expenseLegend.getChildCount() > 0) {
                expenseLegend.removeViewAt(expenseLegend.getChildCount() - 1);
                addLegendRow("Other", values[count - 1], DONUT_COLORS[(count - 1) % DONUT_COLORS.length]);
            }
        }
        expenseChart.setSlices(names, values, totalExpenses);
        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("No approved expenses in this range");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setTextSize(12);
            expenseLegend.addView(empty);
        }
    }

    private void addLegendRow(String label, double amount, int color) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(android.view.Gravity.CENTER_VERTICAL);
        row.setOrientation(LinearLayout.HORIZONTAL);
        View swatch = new View(this);
        swatch.setBackgroundColor(color);
        LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(dp(9), dp(9));
        row.addView(swatch, swatchParams);

        TextView text = new TextView(this);
        text.setText(label + "  ·  " + formatMoney(amount));
        text.setTextColor(getColor(R.color.text_secondary));
        text.setTextSize(12);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        textParams.leftMargin = dp(8);
        textParams.topMargin = dp(4);
        textParams.bottomMargin = dp(4);
        row.addView(text, textParams);
        expenseLegend.addView(row);
    }

    private void updateInsights(double[] revenues, double[] expenses, double rangeRevenue, double rangeExpenses) {
        int bestMonth = -1;
        for (int i = 0; i < revenues.length; i++) {
            if (bestMonth < 0 || revenues[i] > revenues[bestMonth]) {
                bestMonth = i;
            }
        }
        if (bestMonth < 0 || revenues[bestMonth] <= 0) {
            bestMonthInsight.setText("No revenue recorded in the recent six months.");
        } else {
            Calendar month = Calendar.getInstance();
            month.set(Calendar.DAY_OF_MONTH, 1);
            month.add(Calendar.MONTH, bestMonth - (MONTH_COUNT - 1));
            String label = new SimpleDateFormat("MMMM", Locale.getDefault()).format(month.getTime());
            bestMonthInsight.setText(label + " led with " + formatMoney(revenues[bestMonth]) + " in revenue.");
        }

        if (rangeRevenue <= 0) {
            expenseInsight.setText("Add approved income to see your expense ratio.");
            marginInsight.setText("Your net margin will appear when income is recorded.");
        } else {
            expenseInsight.setText(String.format(Locale.getDefault(), "Expenses are %.0f%% of revenue.",
                    (rangeExpenses / rangeRevenue) * 100));
            marginInsight.setText(String.format(Locale.getDefault(), "Net margin is %.1f%% for this period.",
                    ((rangeRevenue - rangeExpenses) / rangeRevenue) * 100));
        }
    }

    private double[] totalsForSelectedRange() {
        double revenue = 0;
        double expenses = 0;
        long start = parseDate(selectedStartDate);
        long end = parseDate(selectedEndDate);
        for (BusinessTransaction transaction : approvedTransactions) {
            long created = parseTimestamp(transaction.createdAt);
            if (created < 0 || (start >= 0 && created < start) || (end >= 0 && created > endOfDate(end))) {
                continue;
            }
            if ("INCOME".equalsIgnoreCase(transaction.type)) {
                revenue += transaction.amount;
            } else if ("EXPENSE".equalsIgnoreCase(transaction.type)) {
                expenses += transaction.amount;
            }
        }
        return new double[]{revenue, expenses};
    }

    private int monthIndex(Calendar first, Calendar target) {
        return (target.get(Calendar.YEAR) - first.get(Calendar.YEAR)) * 12
                + target.get(Calendar.MONTH) - first.get(Calendar.MONTH);
    }

    private String firstDayOfRecentMonths() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        calendar.add(Calendar.MONTH, -(MONTH_COUNT - 1));
        return formatDate(calendar.getTimeInMillis());
    }

    private String formatDate(long millis) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(millis));
    }

    private long parseDate(String value) {
        if (value == null) {
            return -1;
        }
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value).getTime();
        } catch (ParseException exception) {
            return -1;
        }
    }

    private long parseTimestamp(String value) {
        if (value == null) {
            return -1;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            try {
                return new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(value).getTime();
            } catch (ParseException ignored) {
                return -1;
            }
        }
    }

    private long endOfDate(long startOfDate) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(startOfDate);
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        return calendar.getTimeInMillis() - 1;
    }

    private String formatMoney(double amount) {
        return String.format(Locale.getDefault(), "RM %,.2f", amount);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
