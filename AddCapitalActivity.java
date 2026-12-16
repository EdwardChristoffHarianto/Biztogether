package com.example.biztogether;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddCapitalActivity extends LifecycleActivity {
    private DatabaseHelper database;
    private SessionManager session;
    private EditText amountInput;
    private Spinner partnerInput;
    private long workspaceId;
    private String selectedDate;
    private final List<String> partners = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_capital);
        database = new DatabaseHelper(this);
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();
        amountInput = findViewById(R.id.amountInput);
        partnerInput = findViewById(R.id.partnerInput);

        for (WorkspaceMember member : database.getWorkspaceMembers(workspaceId)) {
            partners.add(member.memberName);
        }
        if (partners.isEmpty()) {
            partners.add(session.getUserName().isEmpty() ? "Weiji" : session.getUserName());
        }
        partnerInput.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, partners));
        selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Calendar.getInstance().getTime());
        ((android.widget.Button) findViewById(R.id.dateButton)).setText("Date: " + selectedDate);
        findViewById(R.id.formHeader).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.dateButton).setOnClickListener(view -> selectDate());
        findViewById(R.id.saveEntryButton).setOnClickListener(view -> saveCapital());
    }

    private void saveCapital() {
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
        long id = database.insertCapital(workspaceId, partnerInput.getSelectedItem().toString(), amount,
                String.valueOf(parseSelectedDate()));
        if (id < 0) {
            Toast.makeText(this, "Capital could not be saved.", Toast.LENGTH_SHORT).show();
            return;
        }
        BottomSheetHelper.showAllSetSheet(this, "Capital added",
                ScreenUtils.money(amount) + " was added to the capital pool.", () -> AnimationUtils.finishDrillDown(this));
    }

    private void selectDate() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(this, (picker, year, month, day) -> {
            calendar.set(year, month, day);
            String date = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.getTime());
            selectedDate = date;
            ((android.widget.Button) findViewById(R.id.dateButton)).setText("Date: " + date);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private long parseSelectedDate() {
        try {
            return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate).getTime();
        } catch (java.text.ParseException exception) {
            return System.currentTimeMillis();
        }
    }
}
