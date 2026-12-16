package com.example.biztogether;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PartnerAlertHelper {
    public static final String CHANNEL_EXPENSE_ALERTS = "expense_approval_alerts";
    public static final int REQUEST_NOTIFICATIONS = 7301;

    private PartnerAlertHelper() {
    }

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_EXPENSE_ALERTS,
                    "Expense Approval Alerts", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("Alerts when a partner requests expense approval.");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    public static boolean requestNotificationPermission(Activity activity) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU
                || ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED) {
            return true;
        }
        ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQUEST_NOTIFICATIONS);
        return false;
    }

    public static boolean showExpenseApprovalNotification(Context context, String businessName, String requester,
                                                          double amount, String title) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        createNotificationChannel(context);
        Intent intent = new Intent(context, FinancesActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int notificationId = (int) (System.currentTimeMillis() & 0x7fffffff);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, notificationId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String content = String.format(Locale.US, "%s requested RM %.2f for %s. Tap to Approve or Reject.",
                requester, amount, title);
        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_EXPENSE_ALERTS)
                .setSmallIcon(R.drawable.ic_biztogether_monogram)
                .setColor(ContextCompat.getColor(context, R.color.purple_primary))
                .setContentTitle("Expense Approval Needed • " + businessName)
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setCategory(NotificationCompat.CATEGORY_SOCIAL)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);
        NotificationManagerCompat.from(context).notify(notificationId, notification.build());
        return true;
    }

    public static String buildApprovalMessage(String businessName, String requester, double amount, String title) {
        return String.format(Locale.US,
                "[BizTogether - %s] Expense Approval Request: %s requested RM %.2f for %s. Please review and Approve/Reject in BizTogether.",
                businessName, requester, amount, title);
    }

    public static boolean openSmsComposer(Context context, List<WorkspaceMember> members, String message) {
        List<String> numbers = new ArrayList<>();
        for (WorkspaceMember member : members) {
            if (member.phone != null && !member.phone.trim().isEmpty()) {
                numbers.add(member.phone.trim());
            }
        }
        if (numbers.isEmpty()) {
            Toast.makeText(context, "No partner phone numbers are available.", Toast.LENGTH_SHORT).show();
            return false;
        }
        Intent intent = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("smsto:" + TextUtils.join(";", numbers)));
        intent.putExtra("sms_body", message);
        if (intent.resolveActivity(context.getPackageManager()) == null) {
            Toast.makeText(context, "No SMS app is available on this device.", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            context.startActivity(intent);
            return true;
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(context, "No SMS app is available on this device.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    public static void sendApprovalAlert(Activity activity, String businessName, String requester,
                                         double amount, String title, List<WorkspaceMember> members) {
        boolean permissionAvailable = requestNotificationPermission(activity);
        if (permissionAvailable) {
            showExpenseApprovalNotification(activity, businessName, requester, amount, title);
        }
        String message = buildApprovalMessage(businessName, requester, amount, title);
        openSmsComposer(activity, members, message);
    }
}
