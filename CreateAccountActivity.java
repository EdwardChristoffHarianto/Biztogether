package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class CreateAccountActivity extends LifecycleActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);
        DatabaseHelper database = new DatabaseHelper(this);

        EditText name = findViewById(R.id.accountName);
        EditText email = findViewById(R.id.accountEmail);
        EditText phone = findViewById(R.id.accountPhone);
        EditText password = findViewById(R.id.accountPassword);
        EditText confirmPassword = findViewById(R.id.accountConfirmPassword);
        Button create = findViewById(R.id.accountCreateButton);
        Button signIn = findViewById(R.id.accountSignInButton);
        AnimationUtils.applyPressScale(create);

        create.setOnClickListener(view -> {
            String fullName = name.getText().toString().trim();
            String emailValue = email.getText().toString().trim();
            String passwordValue = password.getText().toString();
            if (fullName.isEmpty()) {
                name.setError("Enter your name");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
                email.setError("Enter a valid email address");
                return;
            }
            if (passwordValue.length() < 6) {
                password.setError("Use at least 6 characters");
                return;
            }
            if (!passwordValue.equals(confirmPassword.getText().toString())) {
                confirmPassword.setError("Passwords do not match");
                return;
            }
            long userId = database.createUser(fullName, emailValue, passwordValue,
                    phone.getText().toString().trim());
            if (userId <= 0) {
                email.setError("An account with this email already exists");
                return;
            }
            User user = database.authenticate(emailValue, passwordValue);
            if (user == null) {
                Toast.makeText(this, "Account created. Please sign in.", Toast.LENGTH_SHORT).show();
                open(LoginActivity.class);
                return;
            }
            new SessionManager(this).saveSession(user, -1);
            open(WorkspaceActivity.class);
        });
        signIn.setOnClickListener(view -> open(LoginActivity.class));
    }

    private void open(Class<?> destination) {
        AnimationUtils.startDrillDown(this, new Intent(this, destination));
    }
}
