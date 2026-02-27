package com.safecloud.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.safecloud.app.R;
import com.safecloud.app.auth.SimpleAuthManager;
import com.safecloud.app.auth.IUserService;

/**
 * Login screen. Firebase email/password auth.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;
    private TextView errorText;
    private IUserService auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_login);
        } catch (Exception e) {
            android.util.Log.e("LoginActivity", "CRITICAL: Failed to load layout: " + e.getMessage(), e);
            // Show error and exit gracefully
            android.widget.Toast.makeText(this, "App initialization failed. Please reinstall.", android.widget.Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        try {
            auth = new SimpleAuthManager(this);
            
            // Check if already logged in
            if (auth != null) {
                try {
                    if (auth.isLoggedIn() && auth.getCurrentUser() != null) {
                        startActivity(new Intent(this, HomeActivity.class));
                        finish();
                        return;
                    }
                } catch (Exception e) {
                    // Auth check failed - stay on login screen
                    android.util.Log.w("LoginActivity", "Auth check failed, staying on login: " + e.getMessage());
                }
            }

            emailInput = findViewById(R.id.email);
            passwordInput = findViewById(R.id.password);
            errorText = findViewById(R.id.errorText);

            Button btnLogin = findViewById(R.id.btnLogin);
            if (btnLogin != null) {
                btnLogin.setOnClickListener(v -> doLogin(btnLogin));
            }

            TextView forgotPassword = findViewById(R.id.forgotPassword);
            if (forgotPassword != null) {
                forgotPassword.setOnClickListener(v -> 
                    Toast.makeText(this, "Forgot password feature coming soon", Toast.LENGTH_SHORT).show()
                );
            }

            TextView btnGoRegister = findViewById(R.id.btnGoRegister);
            if (btnGoRegister != null) {
                btnGoRegister.setOnClickListener(v -> {
                    startActivity(new Intent(this, RegisterActivity.class));
                    finish();
                });
            }
        } catch (Exception e) {
            android.util.Log.e("LoginActivity", "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "App error. Please restart.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void doLogin(Button btn) {
        try {
            if (emailInput == null || passwordInput == null || auth == null) {
                showError("Please try again");
                return;
            }
            
            String email = emailInput.getText() != null ? emailInput.getText().toString().trim() : "";
            String password = passwordInput.getText() != null ? passwordInput.getText().toString() : "";

            if (email.isEmpty() || password.isEmpty()) {
                showError("Email and password are required");
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                showError("Invalid email format");
                return;
            }

            showError(null);
            if (btn != null) {
                btn.setEnabled(false);
            }

            auth.login(email, password, new IUserService.IAuthCallback() {
            @Override
            public void onSuccess(com.safecloud.app.auth.User user) {
                runOnUiThread(() -> {
                    btn.setEnabled(true);
                    startActivity(new Intent(LoginActivity.this, HomeActivity.class));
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
            android.util.Log.e("LoginActivity", "Error during login: " + e.getMessage(), e);
            if (btn != null) {
                btn.setEnabled(true);
            }
            showError("Login failed. Please try again.");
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
