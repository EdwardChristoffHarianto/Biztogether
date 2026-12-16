package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;

public class ApprovalAdapter {
    public interface OnApprovalActionListener {
        void onApprovalAction(BusinessTransaction transaction, String status);
    }

    private ApprovalAdapter() {
    }

    public static View createCard(Activity activity, BusinessTransaction transaction,
                                  OnApprovalActionListener listener) {
        LinearLayout card = ScreenUtils.card(activity);
        card.setPadding(ScreenUtils.dp(activity, 16), ScreenUtils.dp(activity, 14),
                ScreenUtils.dp(activity, 16), ScreenUtils.dp(activity, 14));
        card.setElevation(ScreenUtils.dp(activity, 1));

        LinearLayout header = ScreenUtils.horizontal(activity);
        card.addView(header);

        TextView pending = ScreenUtils.text(activity, "Pending", 10,
                activity.getColor(R.color.status_amber_text), true);
        pending.setPadding(ScreenUtils.dp(activity, 10), ScreenUtils.dp(activity, 5),
                ScreenUtils.dp(activity, 10), ScreenUtils.dp(activity, 5));
        pending.setBackgroundResource(R.drawable.bg_pill_badge);
        header.addView(pending, ScreenUtils.weightedRowParam());

        AppCompatButton alert = button(activity, "Alert Partners",
                R.drawable.bg_kpi_profit, R.drawable.ic_bell_alert);
        alert.setMinHeight(ScreenUtils.dp(activity, 36));
        alert.setTextSize(11);
        alert.setOnClickListener(view -> {
            Intent intent = new Intent(activity, NotifyPartnersActivity.class);
            intent.putExtra(NotifyPartnersActivity.EXTRA_TRANSACTION_ID, transaction.transactionId);
            AnimationUtils.startDrillDown(activity, intent);
        });
        header.addView(alert);

        TextView title = ScreenUtils.text(activity, transaction.title, 15,
                activity.getColor(R.color.text_primary), true);
        LinearLayout.LayoutParams titleParams = ScreenUtils.topMargin(activity, 10);
        card.addView(title, titleParams);

        TextView amount = ScreenUtils.text(activity, ScreenUtils.money(transaction.amount), 22,
                activity.getColor(R.color.text_primary), true);
        amount.setFontFeatureSettings("tnum");
        card.addView(amount, ScreenUtils.topMargin(activity, 4));

        LinearLayout metadata = ScreenUtils.horizontal(activity);
        TextView requester = ScreenUtils.text(activity, "Requested by " + transaction.loggedBy, 11,
                activity.getColor(R.color.text_secondary), false);
        metadata.addView(requester, ScreenUtils.weightedRowParam());

        if (transaction.receiptUri != null && !transaction.receiptUri.trim().isEmpty()) {
            AppCompatButton receipt = button(activity, "Receipt attached",
                    R.drawable.bg_pill_badge, R.drawable.ic_receipt);
            receipt.setTextSize(10);
            receipt.setOnClickListener(view -> openReceipt(activity, transaction));
            metadata.addView(receipt);
        } else {
            boolean isPro = new SessionManager(activity).isPro();
            AppCompatButton receipt = button(activity, "Take Receipt",
                    R.drawable.bg_btn_outline, R.drawable.ic_camera);
            receipt.setTextSize(10);
            receipt.setOnClickListener(view -> {
                if (!new SessionManager(activity).isPro()) {
                    Toast.makeText(activity, "Receipt photos are a Pro feature", Toast.LENGTH_SHORT).show();
                    AnimationUtils.startDrillDown(activity, new Intent(activity, SubscriptionActivity.class));
                    return;
                }
                openReceipt(activity, transaction);
            });
            metadata.addView(receipt);
            if (!isPro) {
                TextView proBadge = ScreenUtils.text(activity, "PRO", 9,
                        activity.getColor(R.color.purple_primary), true);
                proBadge.setPadding(ScreenUtils.dp(activity, 7), ScreenUtils.dp(activity, 4),
                        ScreenUtils.dp(activity, 7), ScreenUtils.dp(activity, 4));
                proBadge.setBackgroundResource(R.drawable.bg_pill_badge);
                LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                badgeParams.setMarginStart(ScreenUtils.dp(activity, 5));
                metadata.addView(proBadge, badgeParams);
            }
        }
        card.addView(metadata, ScreenUtils.topMargin(activity, 5));

        LinearLayout actions = ScreenUtils.horizontal(activity);
        card.addView(actions, ScreenUtils.topMargin(activity, 12));
        AppCompatButton approve = button(activity, "Approve", R.drawable.bg_btn_income_soft);
        approve.setTextColor(activity.getColor(R.color.status_green_text));
        approve.setOnClickListener(view -> listener.onApprovalAction(transaction, "APPROVED"));
        actions.addView(approve, ScreenUtils.rowButtonParam(activity, 5));

        AppCompatButton reject = button(activity, "Reject", R.drawable.bg_btn_expense_soft);
        reject.setTextColor(activity.getColor(R.color.status_red_text));
        reject.setOnClickListener(view -> listener.onApprovalAction(transaction, "REJECTED"));
        LinearLayout.LayoutParams rejectParams = ScreenUtils.rowButtonParam(activity, 0);
        rejectParams.setMarginStart(ScreenUtils.dp(activity, 5));
        actions.addView(reject, rejectParams);
        return card;
    }

    private static void openReceipt(Activity activity, BusinessTransaction transaction) {
        Intent intent = new Intent(activity, ExpenseReceiptActivity.class);
        intent.putExtra(ExpenseReceiptActivity.EXTRA_TRANSACTION_ID, transaction.transactionId);
        AnimationUtils.startDrillDown(activity, intent);
    }

    private static AppCompatButton button(Activity activity, String label, int background) {
        return button(activity, label, background, 0);
    }

    private static AppCompatButton button(Activity activity, String label, int background, int icon) {
        AppCompatButton button = new AppCompatButton(activity);
        button.setText(label);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(ScreenUtils.dp(activity, 44));
        button.setPadding(ScreenUtils.dp(activity, 10), 0, ScreenUtils.dp(activity, 10), 0);
        button.setBackgroundResource(background);
        button.setSupportBackgroundTintList(null);
        button.setTextColor(activity.getColor(R.color.purple_primary));
        if (icon != 0) {
            button.setCompoundDrawablesWithIntrinsicBounds(icon, 0, 0, 0);
            button.setCompoundDrawablePadding(ScreenUtils.dp(activity, 5));
        }
        AnimationUtils.applyPressScale(button);
        return button;
    }
}
