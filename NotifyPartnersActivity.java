package com.example.biztogether;

import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.List;

public class NotifyPartnersActivity extends LifecycleActivity {
    public static final String EXTRA_TRANSACTION_ID = "transaction_id";
    private DatabaseHelper database;
    private BusinessTransaction transaction;
    private Workspace workspace;
    private List<WorkspaceMember> members;
    private final List<CheckBox> memberCheckboxes = new ArrayList<>();
    private EditText alertMessage;
    private boolean pushAfterPermission;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notify_partners);
        database = new DatabaseHelper(this);
        transaction = database.getTransaction(getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1));
        if (transaction == null) {
            Toast.makeText(this, "This expense request could not be found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        workspace = database.getWorkspace(transaction.workspaceId);
        members = database.getWorkspaceMembers(transaction.workspaceId);
        String businessName = workspace == null ? "BizTogether" : workspace.businessName;
        ((android.widget.TextView) findViewById(R.id.expenseSummary)).setText(
                transaction.title + " • " + ScreenUtils.money(transaction.amount) + "\nRequested by "
                        + transaction.loggedBy);
        alertMessage = findViewById(R.id.alertMessage);
        alertMessage.setText(PartnerAlertHelper.buildApprovalMessage(businessName, transaction.loggedBy,
                transaction.amount, transaction.title));
        renderMembers();

        findViewById(R.id.formHeader).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.sendBothButton).setOnClickListener(view -> sendBoth());
        findViewById(R.id.sendPushButton).setOnClickListener(view -> sendPush());
        findViewById(R.id.openSmsButton).setOnClickListener(view -> openSms());
    }

    private void renderMembers() {
        LinearLayout container = findViewById(R.id.partnerCheckboxList);
        String currentUser = new SessionManager(this).getUserName();
        for (WorkspaceMember member : members) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(member.memberName + (member.phone == null ? "" : " • " + member.phone));
            checkBox.setTextColor(getColor(R.color.text_primary));
            checkBox.setMinHeight(ScreenUtils.dp(this, 48));
            checkBox.setChecked(!member.memberName.equals(currentUser));
            checkBox.setTag(member);
            memberCheckboxes.add(checkBox);
            container.addView(checkBox);
        }
        if (members.isEmpty()) {
            container.addView(ScreenUtils.text(this, "No partners are attached to this workspace.",
                    13, getColor(R.color.text_secondary), false));
        }
    }

    private List<WorkspaceMember> selectedMembers() {
        List<WorkspaceMember> selected = new ArrayList<>();
        for (CheckBox checkbox : memberCheckboxes) {
            if (checkbox.isChecked()) {
                selected.add((WorkspaceMember) checkbox.getTag());
            }
        }
        return selected;
    }

    private String businessName() {
        return workspace == null ? "BizTogether" : workspace.businessName;
    }

    private void sendBoth() {
        List<WorkspaceMember> selected = selectedMembers();
        if (selected.isEmpty()) {
            Toast.makeText(this, "Select at least one partner.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED && android.os.Build.VERSION.SDK_INT >= 33) {
            pushAfterPermission = true;
            PartnerAlertHelper.requestNotificationPermission(this);
        } else {
            PartnerAlertHelper.showExpenseApprovalNotification(this, businessName(), transaction.loggedBy,
                    transaction.amount, transaction.title);
        }
        PartnerAlertHelper.openSmsComposer(this, selected, alertMessage.getText().toString());
    }

    private void sendPush() {
        if (PartnerAlertHelper.requestNotificationPermission(this)) {
            boolean sent = PartnerAlertHelper.showExpenseApprovalNotification(this, businessName(),
                    transaction.loggedBy, transaction.amount, transaction.title);
            if (!sent) {
                Toast.makeText(this, "Notification permission is not enabled.", Toast.LENGTH_SHORT).show();
            }
        } else if (android.os.Build.VERSION.SDK_INT < 33) {
            PartnerAlertHelper.showExpenseApprovalNotification(this, businessName(),
                    transaction.loggedBy, transaction.amount, transaction.title);
        }
    }

    private void openSms() {
        List<WorkspaceMember> selected = selectedMembers();
        if (selected.isEmpty()) {
            Toast.makeText(this, "Select at least one partner with a phone number.", Toast.LENGTH_SHORT).show();
            return;
        }
        PartnerAlertHelper.openSmsComposer(this, selected, alertMessage.getText().toString());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PartnerAlertHelper.REQUEST_NOTIFICATIONS && pushAfterPermission) {
            pushAfterPermission = false;
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                PartnerAlertHelper.showExpenseApprovalNotification(this, businessName(),
                        transaction.loggedBy, transaction.amount, transaction.title);
            } else {
                Toast.makeText(this, "Notification permission was denied.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
