package com.example.biztogether;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TransactionAdapter {
    public interface OnChangedListener {
        void onChanged();
    }

    private TransactionAdapter() {
    }

    public static View createRow(Activity activity, BusinessTransaction transaction, boolean allowDelete,
                                 OnChangedListener listener) {
        LinearLayout row = ScreenUtils.horizontal(activity);
        row.setMinimumHeight(ScreenUtils.dp(activity, 66));
        row.setPadding(ScreenUtils.dp(activity, 12), ScreenUtils.dp(activity, 10),
                ScreenUtils.dp(activity, 12), ScreenUtils.dp(activity, 10));
        row.setBackgroundResource(R.drawable.bg_card_rounded);
        row.setElevation(ScreenUtils.dp(activity, 1));

        ImageView icon = new ImageView(activity);
        icon.setImageResource(transaction.type.equals("INCOME")
                ? R.drawable.ic_arrow_up_green : R.drawable.ic_arrow_down_red);
        icon.setPadding(ScreenUtils.dp(activity, 9), ScreenUtils.dp(activity, 9),
                ScreenUtils.dp(activity, 9), ScreenUtils.dp(activity, 9));
        icon.setBackgroundResource(transaction.type.equals("INCOME")
                ? R.drawable.bg_btn_income_soft : R.drawable.bg_btn_expense_soft);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                ScreenUtils.dp(activity, 40), ScreenUtils.dp(activity, 40));
        iconParams.setMarginEnd(ScreenUtils.dp(activity, 10));
        row.addView(icon, iconParams);

        LinearLayout details = new LinearLayout(activity);
        details.setOrientation(LinearLayout.VERTICAL);
        row.addView(details, ScreenUtils.weightedRowParam());
        details.addView(ScreenUtils.text(activity, transaction.title, 14,
                activity.getColor(R.color.text_primary), true));
        String metadata = formatDate(transaction.createdAt) + " · " + transaction.loggedBy;
        if ("PENDING".equals(transaction.status)) {
            metadata += " • Pending";
        }
        details.addView(ScreenUtils.text(activity, metadata, 11,
                activity.getColor(R.color.text_secondary), false));

        String prefix = transaction.type.equals("INCOME") ? "+" : "-";
        TextView amount = ScreenUtils.text(activity,
                String.format(Locale.US, "%sRM %,.2f", prefix, transaction.amount), 13,
                activity.getColor(transaction.type.equals("INCOME")
                        ? R.color.status_green_text : R.color.status_red_text), true);
        amount.setFontFeatureSettings("tnum");
        row.addView(amount);

        if (transaction.receiptUri != null && !transaction.receiptUri.trim().isEmpty()) {
            row.setOnClickListener(view -> {
                Intent intent = new Intent(activity, ExpenseReceiptActivity.class);
                intent.putExtra(ExpenseReceiptActivity.EXTRA_TRANSACTION_ID, transaction.transactionId);
                AnimationUtils.startDrillDown(activity, intent);
            });
        }
        if (allowDelete) {
            row.setOnLongClickListener(view -> {
                new AlertDialog.Builder(activity)
                        .setTitle("Delete transaction?")
                        .setMessage("This transaction will be removed from the workspace ledger.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete", (dialog, which) -> {
                            new DatabaseHelper(activity).deleteTransaction(transaction.transactionId);
                            listener.onChanged();
                        })
                        .show();
                return true;
            });
        }
        return row;
    }

    private static String formatDate(String value) {
        try {
            long timestamp = Long.parseLong(value);
            return new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date(timestamp));
        } catch (NumberFormatException exception) {
            return value == null ? "" : value;
        }
    }
}
