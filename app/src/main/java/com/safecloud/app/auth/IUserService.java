package com.safecloud.app.auth;

/**
 * User/auth service interface. Used for login, register, session.
 */
public interface IUserService {

    /**
     * Check if user is currently logged in (session persisted).
     */
    boolean isLoggedIn();

    /**
     * Get current user if logged in.
     */
    User getCurrentUser();

    /**
     * Register with email and password. Returns true on success.
     */
    void register(String email, String password, IAuthCallback callback);

    /**
     * Login with email and password. Persists session via SharedPreferences.
     */
    void login(String email, String password, IAuthCallback callback);

    /**
     * Logout and clear persisted session.
     */
    void logout();

    /**
     * Callback for async auth operations.
     */
    interface IAuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }
}
