package com.safecloud.app.auth;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.safecloud.app.utils.Constants;

import java.security.SecureRandom;
import java.util.UUID;

/**
 * Lightweight authentication manager.
 * Uses locally stored user ID and email (no Firebase).
 * Keys never leave the device.
 */
public class SimpleAuthManager implements IUserService {

    private static final String TAG = "SimpleAuthManager";
    
    private final Context context;
    private final SharedPreferences prefs;

    public SimpleAuthManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public boolean isLoggedIn() {
        try {
            String userId = prefs.getString(Constants.KEY_USER_ID, null);
            String email = prefs.getString(Constants.KEY_USER_EMAIL, null);
            boolean loggedIn = prefs.getBoolean(Constants.KEY_LOGGED_IN, false);
            
            boolean result = loggedIn && userId != null && !userId.isEmpty() && 
                           email != null && !email.isEmpty();
            Log.d(TAG, "isLoggedIn check: " + result + " (userId=" + userId + ", email=" + email + ")");
            return result;
        } catch (Exception e) {
            Log.e(TAG, "Error checking login status: " + e.getMessage(), e);
            return false;
        }
    }

    @Override
    public User getCurrentUser() {
        try {
            if (!isLoggedIn()) {
                return null;
            }
            
            String userId = prefs.getString(Constants.KEY_USER_ID, null);
            String email = prefs.getString(Constants.KEY_USER_EMAIL, null);
            
            if (userId == null || email == null) {
                return null;
            }
            
            return new User(userId, email);
        } catch (Exception e) {
            Log.e(TAG, "Error getting current user: " + e.getMessage(), e);
            return null;
        }
    }

    @Override
    public void register(String email, String password, IUserService.IAuthCallback callback) {
        Log.d(TAG, "Registering user: " + email);
        new Thread(() -> {
            try {
                // Validate input
                if (email == null || email.isEmpty() || !email.contains("@")) {
                    callback.onError("Invalid email address");
                    return;
                }
                if (password == null || password.length() < 6) {
                    callback.onError("Password must be at least 6 characters");
                    return;
                }
                
                // Check if user already exists (simple check - in production, use server)
                String existingUserId = prefs.getString(Constants.KEY_USER_ID, null);
                String existingEmail = prefs.getString(Constants.KEY_USER_EMAIL, null);
                if (existingEmail != null && existingEmail.equalsIgnoreCase(email)) {
                    callback.onError("Email already registered");
                    return;
                }
                
                // Generate user ID
                String userId = UUID.randomUUID().toString();
                
                // Hash password (simple hash - in production, use proper password hashing)
                String passwordHash = hashPassword(password);
                
                // Save user data
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString(Constants.KEY_USER_ID, userId);
                editor.putString(Constants.KEY_USER_EMAIL, email);
                editor.putString("password_hash", passwordHash); // Store hash locally
                editor.putBoolean(Constants.KEY_LOGGED_IN, true);
                editor.apply();
                
                Log.d(TAG, "User registered successfully: " + userId);
                callback.onSuccess(new User(userId, email));
            } catch (Exception e) {
                Log.e(TAG, "Registration error: " + e.getMessage(), e);
                callback.onError("Registration failed: " + e.getMessage());
            }
        }).start();
    }

    @Override
    public void login(String email, String password, IUserService.IAuthCallback callback) {
        Log.d(TAG, "Login attempt for: " + email);
        new Thread(() -> {
            try {
                // Validate input
                if (email == null || email.isEmpty()) {
                    callback.onError("Email is required");
                    return;
                }
                if (password == null || password.isEmpty()) {
                    callback.onError("Password is required");
                    return;
                }
                
                // Get stored user data
                String storedEmail = prefs.getString(Constants.KEY_USER_EMAIL, null);
                String storedPasswordHash = prefs.getString("password_hash", null);
                String userId = prefs.getString(Constants.KEY_USER_ID, null);
                
                // Verify credentials
                if (storedEmail == null || !storedEmail.equalsIgnoreCase(email)) {
                    callback.onError("Invalid email or password");
                    return;
                }
                
                String inputPasswordHash = hashPassword(password);
                if (storedPasswordHash == null || !storedPasswordHash.equals(inputPasswordHash)) {
                    callback.onError("Invalid email or password");
                    return;
                }
                
                // Login successful
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean(Constants.KEY_LOGGED_IN, true);
                editor.apply();
                
                Log.d(TAG, "Login successful: " + userId);
                callback.onSuccess(new User(userId, email));
            } catch (Exception e) {
                Log.e(TAG, "Login error: " + e.getMessage(), e);
                callback.onError("Login failed: " + e.getMessage());
            }
        }).start();
    }

    @Override
    public void logout() {
        Log.d(TAG, "Logging out user");
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(Constants.KEY_LOGGED_IN, false);
        // Keep user ID and email for next login
        editor.apply();
    }

    /**
     * Simple password hashing (for demo - use proper hashing in production).
     */
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            Log.e(TAG, "Password hashing error: " + e.getMessage(), e);
            return password; // Fallback (not secure)
        }
    }

}
