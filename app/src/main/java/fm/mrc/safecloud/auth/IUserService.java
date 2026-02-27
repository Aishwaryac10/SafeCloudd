package fm.mrc.safecloud.auth;

import fm.mrc.safecloud.models.User;

/**
 * User Service Interface
 * 
 * Provided by: Member 1 (Authentication & Database Layer)
 * Consumed by: Member 3 (UI & Cloud Integration)
 * 
 * This interface defines the contract for user-related operations
 * that Member 3 will use for authentication and user management.
 */
public interface IUserService {
    
    /**
     * Register a new user in the system
     * 
     * @param username User's chosen username
     * @param email User's email address
     * @param password User's password (will be hashed)
     * @return true if registration successful, false otherwise
     * @throws Exception if registration fails
     */
    boolean registerUser(String username, String email, String password) throws Exception;
    
    /**
     * Get user information by user ID
     * 
     * @param userId The unique user identifier
     * @return User object if found, null otherwise
     */
    User getUserInfo(String userId);
    
    /**
     * Log a user activity for audit purposes
     * 
     * @param userId The user performing the activity
     * @param activity Type of activity (e.g., "FILE_UPLOAD", "FILE_DOWNLOAD")
     * @param details Additional details about the activity
     */
    void logUserActivity(String userId, String activity, String details);
    
    /**
     * Check if a user session is authenticated
     * 
     * @param sessionToken The session token to validate
     * @return true if session is valid and authenticated, false otherwise
     */
    boolean isUserAuthenticated(String sessionToken);
    
    /**
     * Get the current user ID from session token
     * 
     * @param sessionToken The session token
     * @return User ID if session is valid, null otherwise
     */
    String getCurrentUserId(String sessionToken);
}

