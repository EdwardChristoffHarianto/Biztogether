package com.example.biztogether;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class ResetPasswordActivity extends LifecycleActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);
        DatabaseHelper database = new DatabaseHelper(this);
        EditText email = findViewById(R.id.resetEmail);
        EditText password = findViewById(R.id.resetNewPassword);
        EditText confirm = findViewById(R.id.resetConfirmPassword);
        Button reset = findViewById(R.id.resetButton);
        Button back = findViewById(R.id.resetBackButton);

        reset.setOnClickListener(view -> {
            String emailValue = email.getText().toString().trim();
            String passwordValue = password.getText().toString();
            if (!Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
                email.setError("Enter a valid email address");
                return;
            }
            if (passwordValue.length() < 6) {
                password.setError("Use at least 6 characters");
                return;
            }
            if (!passwordValue.equals(confirm.getText().toString())) {
                confirm.setError("Passwords do not match");
                return;
            }
            if (!database.updatePassword(emailValue, passwordValue)) {
                email.setError("No account found for this email");
                return;
            }
            Toast.makeText(this, "Password updated. Sign in with your new password.", Toast.LENGTH_LONG).show();
            open(LoginActivity.class);
        });
        back.setOnClickListener(view -> open(LoginActivity.class));
    }

    private void open(Class<?> destination) {
        AnimationUtils.startDrillDown(this, new Intent(this, destination));
    }
}
