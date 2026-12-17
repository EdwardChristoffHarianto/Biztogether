package com.example.biztogether;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.IOException;

public class ExpenseReceiptActivity extends LifecycleActivity {
    public static final String EXTRA_TRANSACTION_ID = "transaction_id";
    private static final int REQUEST_CAMERA = 6301;

    private DatabaseHelper database;
    private SessionManager session;
    private BusinessTransaction transaction;
    private ImageView receiptImage;
    private Uri pendingUri;
    private ActivityResultLauncher<Uri> takePictureLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_receipt);
        database = new DatabaseHelper(this);
        session = new SessionManager(this);
        long transactionId = getIntent().getLongExtra(EXTRA_TRANSACTION_ID, -1);
        transaction = database.getTransaction(transactionId);
        receiptImage = findViewById(R.id.receiptImage);
        TextView metadata = findViewById(R.id.receiptMetadata);
        if (transaction == null) {
            Toast.makeText(this, "This expense could not be found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        metadata.setText(transaction.title + " • " + ScreenUtils.money(transaction.amount)
                + " • " + transaction.loggedBy);
        showReceipt();

        takePictureLauncher = registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
            if (success && pendingUri != null) {
                if (database.updateReceiptUri(transaction.transactionId, pendingUri.toString())) {
                    transaction = database.getTransaction(transaction.transactionId);
                    showReceipt();
                    Toast.makeText(this, "Receipt photo updated.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Receipt photo was not captured.", Toast.LENGTH_SHORT).show();
            }
        });
        findViewById(R.id.formHeader).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.retakeReceiptButton).setOnClickListener(view -> {
            if (!session.isPro()) {
                Toast.makeText(this, "Receipt photos are a Pro feature", Toast.LENGTH_SHORT).show();
                AnimationUtils.startDrillDown(this, new Intent(this, SubscriptionActivity.class));
                return;
            }
            requestCamera();
        });
        findViewById(R.id.shareReceiptButton).setOnClickListener(view -> shareReceipt());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (session != null) {
            TextView retakeButton = findViewById(R.id.retakeReceiptButton);
            retakeButton.setText(session.isPro() ? "Retake Photo" : "Retake Photo · PRO");
        }
    }

    private void showReceipt() {
        if (transaction.receiptUri == null || transaction.receiptUri.trim().isEmpty()) {
            receiptImage.setImageDrawable(null);
            receiptImage.setBackgroundColor(getColor(R.color.bg_app));
            return;
        }
        Uri uri = Uri.parse(transaction.receiptUri);
        receiptImage.post(() -> {
            if (!ReceiptImageUtils.display(this, receiptImage, uri)) {
                Toast.makeText(this, "Receipt photo could not be opened.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void requestCamera() {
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
            pendingUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", photo);
            takePictureLauncher.launch(pendingUri);
        } catch (IOException | IllegalArgumentException exception) {
            Toast.makeText(this, "Could not open the receipt camera.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                launchCamera();
            } else {
                Toast.makeText(this, "Camera permission is needed to retake a receipt.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void shareReceipt() {
        if (transaction.receiptUri == null || transaction.receiptUri.trim().isEmpty()) {
            Toast.makeText(this, "There is no receipt photo to share.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/jpeg");
        intent.putExtra(Intent.EXTRA_STREAM, Uri.parse(transaction.receiptUri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(Intent.createChooser(intent, "Share receipt"));
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "No app is available to share this receipt.", Toast.LENGTH_SHORT).show();
        }
    }
}
