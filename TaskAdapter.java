package com.example.biztogether;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatButton;

public class TaskAdapter {
    public interface OnChangedListener {
        void onChanged();
    }

    private TaskAdapter() {
    }

    public static View createCard(Activity activity, BusinessTask task, OnChangedListener listener) {
        LinearLayout card = ScreenUtils.card(activity);
        card.setElevation(ScreenUtils.dp(activity, 1));
        TextView title = ScreenUtils.text(activity, task.title, 15,
                activity.getColor(R.color.text_primary), true);
        card.addView(title);

        LinearLayout row = ScreenUtils.horizontal(activity);
        row.setPadding(0, ScreenUtils.dp(activity, 8), 0, 0);
        String assignee = task.assignedTo == null ? "" : task.assignedTo;
        TextView avatar = ScreenUtils.text(activity,
                assignee.isEmpty() ? "?" : assignee.substring(0, 1).toUpperCase(java.util.Locale.ROOT), 12,
                activity.getColor(R.color.purple_primary), true);
        avatar.setGravity(android.view.Gravity.CENTER);
        avatar.setBackgroundResource(avatarBackground(assignee));
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(
                ScreenUtils.dp(activity, 30), ScreenUtils.dp(activity, 30));
        avatarParams.setMarginEnd(ScreenUtils.dp(activity, 8));
        row.addView(avatar, avatarParams);
        row.addView(ScreenUtils.text(activity, assignee, 12,
                activity.getColor(R.color.text_secondary), false), ScreenUtils.weightedRowParam());

        int textColor = "COMPLETED".equals(task.status) ? R.color.status_green_text
                : "ONGOING".equals(task.status) ? R.color.status_amber_text : R.color.status_red_text;
        TextView status = ScreenUtils.text(activity, titleCase(task.status), 11,
                activity.getColor(textColor), true);
        status.setPadding(ScreenUtils.dp(activity, 9), ScreenUtils.dp(activity, 5),
                ScreenUtils.dp(activity, 9), ScreenUtils.dp(activity, 5));
        status.setBackgroundResource("COMPLETED".equals(task.status)
                ? R.drawable.bg_btn_income_soft
                : "ONGOING".equals(task.status) ? R.drawable.bg_status_amber : R.drawable.bg_btn_expense_soft);
        row.addView(status);
        card.addView(row);

        if (task.latitude != 0.0) {
            AppCompatButton location = new AppCompatButton(activity);
            location.setText("Delivery Location Tagged • View Pin");
            location.setTextSize(11);
            location.setAllCaps(false);
            location.setMinHeight(ScreenUtils.dp(activity, 44));
            location.setBackgroundResource(R.drawable.bg_pill_badge);
            location.setSupportBackgroundTintList(null);
            location.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_location_pin, 0, 0, 0);
            location.setCompoundDrawablePadding(ScreenUtils.dp(activity, 6));
            location.setTextColor(activity.getColor(R.color.purple_primary));
            location.setOnClickListener(view -> {
                Intent intent = new Intent(activity, DeliveryLocationActivity.class);
                intent.putExtra(DeliveryLocationActivity.EXTRA_LATITUDE, task.latitude);
                intent.putExtra(DeliveryLocationActivity.EXTRA_LONGITUDE, task.longitude);
                AnimationUtils.startDrillDown(activity, intent);
            });
            card.addView(location, ScreenUtils.topMargin(activity, 8));
        }

        card.setOnClickListener(view -> new AlertDialog.Builder(activity)
                .setTitle("Update task status")
                .setItems(new String[]{"Pending", "Ongoing", "Completed"}, (dialog, selected) -> {
                    String[] values = {"PENDING", "ONGOING", "COMPLETED"};
                    new DatabaseHelper(activity).updateTaskStatus(task.taskId, values[selected]);
                    listener.onChanged();
                })
                .setNegativeButton("Cancel", null)
                .show());
        card.setOnLongClickListener(view -> {
            new AlertDialog.Builder(activity)
                    .setTitle("Delete task?")
                    .setMessage(task.title + " will be removed.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete", (dialog, which) -> {
                        new DatabaseHelper(activity).deleteTask(task.taskId);
                        listener.onChanged();
                    })
                    .show();
            return true;
        });
        return card;
    }

    private static int avatarBackground(String name) {
        if (name.isEmpty()) {
            return R.drawable.bg_avatar_w;
        }
        switch (Character.toUpperCase(name.charAt(0))) {
            case 'A':
                return R.drawable.bg_avatar_a;
            case 'B':
                return R.drawable.bg_avatar_b;
            case 'C':
                return R.drawable.bg_avatar_c;
            default:
                return R.drawable.bg_avatar_w;
        }
    }

    private static String titleCase(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        return value.charAt(0) + value.substring(1).toLowerCase(java.util.Locale.ROOT);
    }
}
