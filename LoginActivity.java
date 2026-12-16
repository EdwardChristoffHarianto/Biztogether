package com.example.biztogether;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

public class LoginActivity extends LifecycleActivity {
    private DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        database = new DatabaseHelper(this);

        EditText email = findViewById(R.id.loginEmail);
        EditText password = findViewById(R.id.loginPassword);
        Button signIn = findViewById(R.id.loginButton);
        Button createAccount = findViewById(R.id.loginCreateAccount);
        Button resetPassword = findViewById(R.id.loginResetPassword);
        ImageButton passwordToggle = findViewById(R.id.loginPasswordToggle);
        AnimationUtils.applyPressScale(signIn);
        AnimationUtils.applyPressScale(createAccount);
        passwordToggle.setOnClickListener(view -> {
            int selection = password.length();
            if (password.getTransformationMethod() instanceof PasswordTransformationMethod) {
                password.setTransformationMethod(null);
                passwordToggle.setContentDescription("Hide password");
            } else {
                password.setTransformationMethod(PasswordTransformationMethod.getInstance());
                passwordToggle.setContentDescription("Show password");
            }
            password.setSelection(selection);
        });

        signIn.setOnClickListener(view -> {
            String emailValue = email.getText().toString().trim();
            String passwordValue = password.getText().toString();
            if (!Patterns.EMAIL_ADDRESS.matcher(emailValue).matches() || passwordValue.isEmpty()) {
                email.setError("Enter a valid email address");
                if (passwordValue.isEmpty()) {
                    password.setError("Enter your password");
                }
                return;
            }
            User user = database.authenticate(emailValue, passwordValue);
            if (user == null) {
                Toast.makeText(this, "Email or password is incorrect.", Toast.LENGTH_SHORT).show();
                return;
            }
            new SessionManager(this).saveSession(user, -1);
            open(WorkspaceActivity.class);
        });
        createAccount.setOnClickListener(view -> open(CreateAccountActivity.class));
        resetPassword.setOnClickListener(view -> open(ResetPasswordActivity.class));
    }

    private void open(Class<?> destination) {
        AnimationUtils.startDrillDown(this, new Intent(this, destination));
    }
}
