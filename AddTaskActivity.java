package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class AddTaskActivity extends LifecycleActivity {
    private static final int REQUEST_DELIVERY_LOCATION = 6101;

    private DatabaseHelper database;
    private SessionManager session;
    private EditText titleInput;
    private Spinner partnerInput;
    private RadioGroup statusInput;
    private TextView locationLabel;
    private long workspaceId;
    private double latitude;
    private double longitude;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);
        database = new DatabaseHelper(this);
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();
        titleInput = findViewById(R.id.titleInput);
        partnerInput = findViewById(R.id.partnerInput);
        statusInput = findViewById(R.id.statusInput);
        locationLabel = findViewById(R.id.locationLabel);

        List<String> names = new ArrayList<>();
        for (WorkspaceMember member : database.getWorkspaceMembers(workspaceId)) {
            names.add(member.memberName);
        }
        if (names.isEmpty()) {
            names.add(session.getUserName().isEmpty() ? "Weiji" : session.getUserName());
        }
        partnerInput.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, names));
        findViewById(R.id.formHeader).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.locationButton).setOnClickListener(view -> {
            Intent intent = new Intent(this, DeliveryLocationActivity.class);
            startActivityForResult(intent, REQUEST_DELIVERY_LOCATION);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        findViewById(R.id.saveEntryButton).setOnClickListener(view -> saveTask());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_DELIVERY_LOCATION && resultCode == RESULT_OK && data != null) {
            latitude = data.getDoubleExtra(DeliveryLocationActivity.EXTRA_LATITUDE, 0);
            longitude = data.getDoubleExtra(DeliveryLocationActivity.EXTRA_LONGITUDE, 0);
            locationLabel.setText(String.format(java.util.Locale.US, "Location tagged • %.5f, %.5f",
                    latitude, longitude));
        }
    }

    private void saveTask() {
        String title = titleInput.getText().toString().trim();
        if (title.isEmpty()) {
            titleInput.setError("Enter a task title.");
            return;
        }
        int selected = statusInput.getCheckedRadioButtonId();
        String status = selected == R.id.statusOngoing ? "ONGOING"
                : selected == R.id.statusCompleted ? "COMPLETED" : "PENDING";
        long id = database.insertTask(workspaceId, title,
                partnerInput.getSelectedItem().toString(), status, latitude, longitude);
        if (id < 0) {
            Toast.makeText(this, "Task could not be saved.", Toast.LENGTH_SHORT).show();
            return;
        }
        BottomSheetHelper.showAllSetSheet(this, "Task created",
                "The task has been added to your workspace.", () -> AnimationUtils.finishDrillDown(this));
    }
}
