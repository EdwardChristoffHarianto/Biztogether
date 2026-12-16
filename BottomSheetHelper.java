package com.example.biztogether;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatButton;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BottomSheetHelper {
    public interface OnDateRangeSelectedListener {
        void onDateRangeSelected(String startDate, String endDate);
    }

    private BottomSheetHelper() {
    }

    public static void showChooseBusinessSheet(Activity activity) {
        DatabaseHelper database = new DatabaseHelper(activity);
        database.seedDemoDataIfEmpty();
        SessionManager session = new SessionManager(activity);
        List<Workspace> workspaces = database.getWorkspaces();
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        LinearLayout content = createSheetContent(activity, "Choose business");
        for (Workspace workspace : workspaces) {
            Button choice = createButton(activity, workspace.businessName,
                    workspace.workspaceId == session.getActiveWorkspaceId()
                            ? R.drawable.bg_btn_primary : R.drawable.bg_btn_outline);
            if (workspace.workspaceId == session.getActiveWorkspaceId()) {
                choice.setTextColor(Color.WHITE);
            }
            choice.setOnClickListener(view -> {
                session.setActiveWorkspaceId(workspace.workspaceId);
                dialog.dismiss();
                Intent intent = new Intent(activity, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                AnimationUtils.startDrillDown(activity, intent);
            });
            content.addView(choice, buttonLayout(activity));
        }

        Button manage = createButton(activity, "Manage All Businesses", R.drawable.bg_btn_outline);
        manage.setOnClickListener(view -> {
            AnimationUtils.startDrillDown(activity, new Intent(activity, WorkspaceActivity.class));
            dialog.dismiss();
        });
        content.addView(manage, buttonLayout(activity));
        showSheet(dialog, content);
    }

    public static void showCustomDateRangeSheet(Activity activity, OnDateRangeSelectedListener listener) {
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        LinearLayout content = createSheetContent(activity, "Custom date range");
        Calendar today = Calendar.getInstance();
        Calendar firstDay = (Calendar) today.clone();
        firstDay.set(Calendar.DAY_OF_MONTH, 1);
        String[] dates = {
                formatDate(firstDay.getTimeInMillis()),
                formatDate(today.getTimeInMillis())
        };
        Button startButton = createButton(activity, "Start: " + dates[0], R.drawable.bg_btn_outline);
        Button endButton = createButton(activity, "End: " + dates[1], R.drawable.bg_btn_outline);
        startButton.setOnClickListener(view -> showDatePicker(activity, dates, 0, startButton, "Start"));
        endButton.setOnClickListener(view -> showDatePicker(activity, dates, 1, endButton, "End"));
        content.addView(startButton, buttonLayout(activity));
        content.addView(endButton, buttonLayout(activity));

        Button apply = createButton(activity, "Apply date range", R.drawable.bg_btn_primary);
        apply.setTextColor(Color.WHITE);
        apply.setOnClickListener(view -> {
            long start = parseDate(dates[0]);
            long end = parseDate(dates[1]);
            if (start < 0 || end < 0 || start > end) {
                Toast.makeText(activity, "Choose a valid start and end date.", Toast.LENGTH_SHORT).show();
                return;
            }
            listener.onDateRangeSelected(dates[0], dates[1]);
            dialog.dismiss();
        });
        content.addView(apply, buttonLayout(activity));
        showSheet(dialog, content);
    }

    public static void showExportShareSheet(Activity activity, long workspaceId) {
        if (!NetworkUtils.hasInternetConnection(activity)) {
            new AlertDialog.Builder(activity)
                    .setTitle("You're offline")
                    .setMessage("Connect to the internet before exporting or sharing this report.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        DatabaseHelper database = new DatabaseHelper(activity);
        Workspace workspace = database.getWorkspace(workspaceId);
        String businessName = workspace == null ? "BizTogether" : workspace.businessName;
        String report = createCsvReport(businessName, database.getTransactions(workspaceId));
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        LinearLayout content = createSheetContent(activity, "Export & share");
        TextView description = createText(activity, "Share a CSV summary of this workspace's transactions.", 14);
        description.setTextColor(Color.rgb(107, 114, 128));
        content.addView(description, textLayout(activity, 8, 8));

        Button share = createButton(activity, "Share CSV report", R.drawable.bg_btn_primary);
        share.setTextColor(Color.WHITE);
        share.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_SUBJECT, businessName + " financial report");
            intent.putExtra(Intent.EXTRA_TEXT, report);
            activity.startActivity(Intent.createChooser(intent, "Share report"));
        });
        content.addView(share, buttonLayout(activity));

        Button email = createButton(activity, "Email report", R.drawable.bg_btn_outline);
        email.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            intent.putExtra(Intent.EXTRA_SUBJECT, businessName + " financial report");
            intent.putExtra(Intent.EXTRA_TEXT, report);
            if (intent.resolveActivity(activity.getPackageManager()) == null) {
                Toast.makeText(activity, "No email app is available on this device.", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                activity.startActivity(intent);
            } catch (ActivityNotFoundException exception) {
                Toast.makeText(activity, "No email app is available on this device.", Toast.LENGTH_SHORT).show();
            }
        });
        content.addView(email, buttonLayout(activity));
        showSheet(dialog, content);
    }

    public static void showAllSetSheet(Activity activity, String title, String subtitle, Runnable onDone) {
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        LinearLayout content = createSheetContent(activity, title == null ? "All set!" : title);
        ImageView check = new ImageView(activity);
        check.setImageResource(R.drawable.ic_check_purple);
        check.setBackgroundResource(R.drawable.bg_badge_success_circle);
        LinearLayout.LayoutParams checkLayout = new LinearLayout.LayoutParams(dp(activity, 58), dp(activity, 58));
        checkLayout.gravity = Gravity.CENTER_HORIZONTAL;
        checkLayout.topMargin = dp(activity, 10);
        content.addView(check, checkLayout);

        TextView message = createText(activity, subtitle == null ? "Your changes have been saved." : subtitle, 14);
        message.setTextColor(Color.rgb(107, 114, 128));
        message.setGravity(Gravity.CENTER);
        content.addView(message, textLayout(activity, 8, 12));

        Button done = createButton(activity, "Done", R.drawable.bg_btn_primary);
        done.setTextColor(Color.WHITE);
        done.setOnClickListener(view -> {
            dialog.dismiss();
            if (onDone != null) {
                onDone.run();
            }
        });
        content.addView(done, buttonLayout(activity));
        showSheet(dialog, content);
    }

    private static LinearLayout createSheetContent(Activity activity, String title) {
        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(activity, 20), dp(activity, 14), dp(activity, 20), dp(activity, 20));
        content.setBackgroundResource(R.drawable.bg_bottom_sheet);

        View handle = new View(activity);
        handle.setBackgroundColor(Color.rgb(220, 222, 230));
        LinearLayout.LayoutParams handleLayout = new LinearLayout.LayoutParams(dp(activity, 38), dp(activity, 4));
        handleLayout.gravity = Gravity.CENTER_HORIZONTAL;
        handleLayout.bottomMargin = dp(activity, 16);
        content.addView(handle, handleLayout);

        TextView heading = createText(activity, title, 19);
        heading.setTextColor(Color.rgb(17, 24, 39));
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        content.addView(heading, textLayout(activity, 0, 10));
        return content;
    }

    private static Button createButton(Activity activity, String label, int background) {
        AppCompatButton button = new AppCompatButton(activity);
        button.setText(label);
        button.setTextSize(14);
        button.setAllCaps(false);
        button.setMinHeight(dp(activity, 48));
        button.setBackgroundResource(background);
        button.setSupportBackgroundTintList(null);
        button.setTextColor(activity.getColor(R.color.purple_primary));
        AnimationUtils.applyPressScale(button);
        return button;
    }

    private static TextView createText(Activity activity, String value, int size) {
        TextView text = new TextView(activity);
        text.setText(value);
        text.setTextSize(size);
        return text;
    }

    private static LinearLayout.LayoutParams buttonLayout(Activity activity) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(activity, 52));
        params.topMargin = dp(activity, 8);
        return params;
    }

    private static LinearLayout.LayoutParams textLayout(Activity activity, int top, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(activity, top);
        params.bottomMargin = dp(activity, bottom);
        return params;
    }

    private static void showSheet(BottomSheetDialog dialog, View content) {
        dialog.setContentView(content);
        dialog.setOnShowListener(ignored -> {
            View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                sheet.setBackgroundResource(R.drawable.bg_bottom_sheet);
            }
            content.setTranslationY(dp(content.getContext(), 48));
            content.animate().translationY(0).setDuration(280)
                    .setInterpolator(new DecelerateInterpolator()).start();
        });
        dialog.show();
    }

    private static void showDatePicker(Activity activity, String[] dates, int index, Button button, String label) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(parseDate(dates[index]));
        new DatePickerDialog(activity, (picker, year, month, day) -> {
            calendar.set(year, month, day);
            dates[index] = formatDate(calendar.getTimeInMillis());
            button.setText(label + ": " + dates[index]);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private static String createCsvReport(String businessName, List<BusinessTransaction> transactions) {
        StringBuilder report = new StringBuilder();
        report.append("BizTogether - ").append(csvValue(businessName)).append('\n');
        report.append("Type,Category,Title,Amount (RM),Status,Logged by,Created at\n");
        for (BusinessTransaction transaction : transactions) {
            report.append(csvValue(transaction.type)).append(',')
                    .append(csvValue(transaction.category)).append(',')
                    .append(csvValue(transaction.title)).append(',')
                    .append(String.format(Locale.US, "%.2f", transaction.amount)).append(',')
                    .append(csvValue(transaction.status)).append(',')
                    .append(csvValue(transaction.loggedBy)).append(',')
                    .append(csvValue(transaction.createdAt)).append('\n');
        }
        return report.toString();
    }

    private static String csvValue(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }

    private static String formatDate(long time) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(time);
    }

    private static long parseDate(String value) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        format.setLenient(false);
        try {
            java.util.Date date = format.parse(value);
            return date == null ? -1 : date.getTime();
        } catch (ParseException exception) {
            return -1;
        }
    }

    private static int dp(android.content.Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}
