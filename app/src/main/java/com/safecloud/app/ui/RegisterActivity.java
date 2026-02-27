package com.safecloud.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.safecloud.app.R;
import com.safecloud.app.auth.SimpleAuthManager;
import com.safecloud.app.auth.IUserService;

/**
 * Register screen. Local email/password registration.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText nameInput, emailInput, passwordInput;
    private TextView errorText;
    private IUserService auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_register);
        } catch (Exception e) {
            android.util.Log.e("RegisterActivity", "CRITICAL: Failed to load layout: " + e.getMessage(), e);
            android.widget.Toast.makeText(this, "App initialization failed. Please reinstall.", android.widget.Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        try {
            auth = new SimpleAuthManager(this);
            if (auth != null && auth.isLoggedIn() && auth.getCurrentUser() != null) {
                startActivity(new Intent(this, HomeActivity.class));
                finish();
                return;
            }

            nameInput = findViewById(R.id.name);
            emailInput = findViewById(R.id.email);
            passwordInput = findViewById(R.id.password);
            errorText = findViewById(R.id.errorText);

            Button btnRegister = findViewById(R.id.btnRegister);
            if (btnRegister != null) {
                btnRegister.setOnClickListener(v -> doRegister(btnRegister));
            }

            TextView btnGoLogin = findViewById(R.id.btnGoLogin);
            if (btnGoLogin != null) {
                btnGoLogin.setOnClickListener(v -> {
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                });
            }
        } catch (Exception e) {
            android.util.Log.e("RegisterActivity", "Error in onCreate: " + e.getMessage(), e);
            android.widget.Toast.makeText(this, "App error. Please restart.", android.widget.Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void doRegister(Button btn) {
        try {
            if (nameInput == null || emailInput == null || passwordInput == null || auth == null) {
                showError("Please try again");
                return;
            }
            
            String name = nameInput.getText() != null ? nameInput.getText().toString().trim() : "";
            String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
            String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError("All fields are required");
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showError("Invalid email format");
                return;
            }

            if (password.length() < 6) {
                showError("Password must be at least 6 characters");
                return;
            }

            showError(null);
            if (btn != null) {
                btn.setEnabled(false);
            }

            auth.register(email, password, new IUserService.IAuthCallback() {
            @Override
            public void onSuccess(com.safecloud.app.auth.User user) {
                runOnUiThread(() -> {
                    btn.setEnabled(true);
                    startActivity(new Intent(RegisterActivity.this, HomeActivity.class));
                    finish();
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    if (btn != null) {
                        btn.setEnabled(true);
                    }
                    showError(message);
                });
            }
        });
        } catch (Exception e) {
            android.util.Log.e("RegisterActivity", "Error during registration: " + e.getMessage(), e);
            if (btn != null) {
                btn.setEnabled(true);
            }
            showError("Registration failed. Please try again.");
        }
    }

    private void showError(String msg) {
        if (errorText != null) {
            if (msg != null) {
                errorText.setText(msg);
                errorText.setVisibility(View.VISIBLE);
            } else {
                errorText.setVisibility(View.GONE);
            }
        }
    }
}
