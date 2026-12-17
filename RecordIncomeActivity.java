package com.example.biztogether;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class RecordIncomeActivity extends LifecycleActivity {
    private DatabaseHelper database;
    private SessionManager session;
    private EditText amountInput;
    private EditText titleInput;
    private EditText notesInput;
    private Spinner categoryInput;
    private Button dateButton;
    private long workspaceId;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record_income);
        database = new DatabaseHelper(this);
        session = new SessionManager(this);
        workspaceId = session.getActiveWorkspaceId();

        amountInput = findViewById(R.id.amountInput);
        titleInput = findViewById(R.id.titleInput);
        notesInput = findViewById(R.id.notesInput);
        categoryInput = findViewById(R.id.categoryInput);
        dateButton = findViewById(R.id.dateButton);
        categoryInput.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Product Sale", "Service Fee", "Design Fee", "Other"}));
        selectedDate = today();
        dateButton.setText("Date: " + selectedDate);
        dateButton.setOnClickListener(view -> selectDate());
        findViewById(R.id.incomeHeader).setOnClickListener(view -> AnimationUtils.finishDrillDown(this));
        findViewById(R.id.saveEntryButton).setOnClickListener(view -> saveIncome());
    }

    private void saveIncome() {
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
            titleInput.setError("Enter an income title.");
            return;
        }
        if (workspaceId <= 0) {
            Toast.makeText(this, "Choose a business workspace first.", Toast.LENGTH_SHORT).show();
            return;
        }
        String member = session.getUserName().isEmpty() ? "Weiji" : session.getUserName();
        long id = database.insertTransaction(workspaceId, "INCOME",
                categoryInput.getSelectedItem().toString(), title, amount, "APPROVED", null, member,
                String.valueOf(parseSelectedDate()));
        if (id < 0) {
            Toast.makeText(this, "Income could not be saved.", Toast.LENGTH_SHORT).show();
            return;
        }
        BottomSheetHelper.showAllSetSheet(this, "Income recorded",
                ScreenUtils.money(amount) + " was added to your workspace.", () -> AnimationUtils.finishDrillDown(this));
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
