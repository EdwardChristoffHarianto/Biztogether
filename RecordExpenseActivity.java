package com.example.biztogether;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RecordExpenseActivity extends LifecycleActivity {
    private static final int REQUEST_CAMERA = 4101;

    private DatabaseHelper database;
    private SessionManager session;
    private EditText amountInput;
    private EditText titleInput;
    private Spinner categoryInput;
    private CheckBox requireApprovalToggle;
    private CheckBox notifyPartnersToggle;
    private ImageView receiptPreview;
    private Uri receiptUri;
    private Uri pendingCameraUri;
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private Button dateButton;
    private String selectedDate;
    private long workspaceId;
    private String pendingAlertBusinessName;
    private String pendingAlertRequester;
    private String pendingAlertTitle;
    private double pendingAlertAmount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_expense);
        database = new DatabaseHelper(this);
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();

        amountInput = findViewById(R.id.amountInput);
        titleInput = findViewById(R.id.titleInput);
        categoryInput = findViewById(R.id.categoryInput);
        requireApprovalToggle = findViewById(R.id.requireApprovalToggle);
        notifyPartnersToggle = findViewById(R.id.notifyPartnersToggle);
        receiptPreview = findViewById(R.id.receiptPreview);
        dateButton = findViewById(R.id.dateButton);
        categoryInput.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Inventory", "Equipment", "Marketing", "Transportation", "Packaging", "Others"}));
        selectedDate = today();
        dateButton.setText("Date: " + selectedDate);
        dateButton.setOnClickListener(view -> selectDate());

        takePictureLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
            if (success && pendingCameraUri != null) {
                receiptUri = pendingCameraUri;
                receiptPreview.setVisibility(ImageView.VISIBLE);
                if (!ReceiptImageUtils.display(this, receiptPreview, receiptUri)) {
                    Toast.makeText(this, "Receipt photo could not be displayed.", Toast.LENGTH_SHORT).show();
                }
            } else {
                pendingCameraUri = null;
                Toast.makeText(this, "Receipt photo was not captured.", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.takeReceiptButton).setOnClickListener(view -> {
            if (!session.isPro()) {
                Toast.makeText(this, "Receipt photos are a Pro feature", Toast.LENGTH_SHORT).show();
                AnimationUtils.startDrillDown(this, new Intent(this, SubscriptionActivity.class));
                return;
            }
            takeReceiptPhoto();
        });
        findViewById(R.id.removeReceiptButton).setOnClickListener(view -> {
            receiptUri = null;
            pendingCameraUri = null;
            receiptPreview.setImageDrawable(null);
            receiptPreview.setVisibility(ImageView.GONE);
        });
        findViewById(R.id.expenseHeader).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.saveEntryButton).setOnClickListener(view -> saveExpense());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session != null) {
            android.widget.TextView receiptProBadge = findViewById(R.id.receiptProBadge);
            receiptProBadge.setVisibility(session.isPro() ? View.GONE : View.VISIBLE);
        }
    }

    private void takeReceiptPhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
            return;
        }
        launchCamera();
    }

    private void launchCamera() {
        File pictures = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (pictures == null) {
            Toast.makeText(this, "Receipt storage is unavailable.", Toast.LENGTH_SHORT).show();
            return;
        }
        File directory = new File(pictures, "Receipts");
        if (!directory.exists() && !directory.mkdirs()) {
            Toast.makeText(this, "Could not prepare receipt storage.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File photo = File.createTempFile("receipt_", ".jpg", directory);
            pendingCameraUri = FileProvider.getUriForFile(this,
                    getPackageName() + ".fileprovider", photo);
            takePictureLauncher.launch(pendingCameraUri);
        } catch (IOException | IllegalArgumentException exception) {
            Toast.makeText(this, "Could not open the receipt camera.", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveExpense() {
        String title = titleInput.getText().toString().trim();
        double amount;
        try {
            amount = Double.parseDouble(amountInput.getText().toString().trim());
        } catch (NumberFormatException exception) {
            amount = 0;
        }
        if (amount <= 0) {
            amountInput.setError("Enter an amount greater than zero.");
            return;
        }
        if (title.isEmpty()) {
            titleInput.setError("Enter an expense title.");
            return;
        }
        if (workspaceId <= 0) {
            Toast.makeText(this, "Choose a business workspace first.", Toast.LENGTH_SHORT).show();
            return;
        }

        String status = requireApprovalToggle.isChecked() ? "PENDING" : "APPROVED";
        String member = session.getUserName().isEmpty() ? "Weiji" : session.getUserName();
        long id = database.insertTransaction(workspaceId, "EXPENSE", categoryInput.getSelectedItem().toString(),
                title, amount, status, receiptUri == null ? null : receiptUri.toString(), member,
                String.valueOf(parseSelectedDate()));
        if (id < 0) {
            Toast.makeText(this, "Expense could not be saved.", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("PENDING".equals(status) && notifyPartnersToggle.isChecked()) {
            Workspace workspace = database.getWorkspace(workspaceId);
            List<WorkspaceMember> members = database.getWorkspaceMembers(workspaceId);
            pendingAlertBusinessName = workspace == null ? "BizTogether" : workspace.businessName;
            pendingAlertRequester = member;
            pendingAlertTitle = title;
            pendingAlertAmount = amount;
            if (PartnerAlertHelper.requestNotificationPermission(this)) {
                PartnerAlertHelper.showExpenseApprovalNotification(this, pendingAlertBusinessName,
                        member, amount, title);
            }
            String message = PartnerAlertHelper.buildApprovalMessage(pendingAlertBusinessName,
                    member, amount, title);
            PartnerAlertHelper.openSmsComposer(this, members, message);
        }

        BottomSheetHelper.showAllSetSheet(this, "Expense submitted",
                "Your " + ("PENDING".equals(status) ? "approval request" : "expense") + " was saved.", () -> {
                    if (!isFinishing()) {
                        AnimationUtils.finishDrillDown(this);
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PartnerAlertHelper.REQUEST_NOTIFICATIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                PartnerAlertHelper.showExpenseApprovalNotification(this, pendingAlertBusinessName,
                        pendingAlertRequester, pendingAlertAmount, pendingAlertTitle);
            } else {
                Toast.makeText(this, "Notification permission was denied.", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                Toast.makeText(this, "Camera permission is needed to take a receipt photo.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void selectDate() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (picker, year, month, day) -> {
            calendar.set(year, month, day);
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    .format(calendar.getTime());
            dateButton.setText("Date: " + selectedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
    }

    private long parseSelectedDate() {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate).getTime();
        } catch (java.text.ParseException exception) {
            return System.currentTimeMillis();
        }
    }
}
