package com.safecloud.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.safecloud.app.R;
import com.safecloud.app.auth.SimpleAuthManager;
import com.safecloud.app.auth.IUserService;

/**
 * Splash screen. Redirects to Home if logged in, else Login.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_splash);
        } catch (Exception e) {
            android.util.Log.e("SplashActivity", "Failed to load layout: " + e.getMessage(), e);
            // Continue anyway - go to login
        }

        Handler h = new Handler(Looper.getMainLooper());
        h.postDelayed(() -> {
            try {
                IUserService auth = new SimpleAuthManager(this);
                
                // CRITICAL FIX: Always check auth state, but default to Login if ANY doubt
                boolean loggedIn = false;
                com.safecloud.app.auth.User currentUser = null;
                
                if (auth != null) {
                    try {
                        // Check if user is logged in
                        loggedIn = auth.isLoggedIn();
                        
                        // If logged in, get the current user
                        if (loggedIn) {
                            currentUser = auth.getCurrentUser();
                            // If getCurrentUser returns null, we're NOT logged in
                            if (currentUser == null) {
                                loggedIn = false;
                                android.util.Log.w("SplashActivity", "isLoggedIn=true but getCurrentUser=null - forcing loggedIn=false");
                            }
                        }
                    } catch (Exception e) {
                        android.util.Log.e("SplashActivity", "Auth check failed: " + e.getMessage(), e);
                        loggedIn = false;
                        currentUser = null;
                    }
                }
                
                android.util.Log.d("SplashActivity", "Final auth check - loggedIn: " + loggedIn + ", currentUser: " + (currentUser != null ? currentUser.getEmail() : "null"));
                
                // CRITICAL: Only go to Home if BOTH loggedIn=true AND currentUser exists
                if (loggedIn && currentUser != null && currentUser.getUserId() != null) {
                    android.util.Log.d("SplashActivity", "User authenticated: " + currentUser.getEmail() + " - going to HomeActivity");
                    startActivity(new Intent(this, HomeActivity.class));
                } else {
                    android.util.Log.d("SplashActivity", "User NOT authenticated - going to LoginActivity");
                    startActivity(new Intent(this, LoginActivity.class));
                }
                finish();
            } catch (Exception e) {
                android.util.Log.e("SplashActivity", "CRITICAL: Error in splash logic: " + e.getMessage(), e);
                // On ANY error, ALWAYS go to login - NEVER crash
                try {
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                } catch (Exception e2) {
                    android.util.Log.e("SplashActivity", "CRITICAL: Failed to start LoginActivity: " + e2.getMessage(), e2);
                    finish();
                }
            }
        }, SPLASH_DELAY_MS);
    }
}
