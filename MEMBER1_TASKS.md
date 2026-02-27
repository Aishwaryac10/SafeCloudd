# Member 1: Authentication & Database Layer - Detailed Tasks

## Overview
You are responsible for all user authentication, database management, and audit logging functionality.

---

## Task 1: Database Setup & Schema Design

### Subtasks:
- [ ] Design database schema for:
  - Users table (userId, username, email, passwordHash, salt, createdAt, lastLogin)
  - Files table (fileId, userId, fileName, fileSize, uploadDate, encryptedKeyReference, cloudStoragePath)
  - AuditLogs table (logId, userId, activity, details, timestamp, ipAddress)
  - UserKeys table (userId, publicKey, privateKeyEncrypted, createdAt)
- [ ] Create SQL schema file (`database/schema.sql`)
- [ ] Set up database connection pooling
- [ ] Implement database migration scripts

### Files to Create:
- `database/schema.sql`
- `src/main/java/fm/mrc/safecloud/database/DatabaseHelper.java`
- `src/main/java/fm/mrc/safecloud/database/DatabaseConfig.java`

### Dependencies:
- MySQL 8.0 or SQLite
- Connection pooling library (HikariCP recommended)

---

## Task 2: User Authentication Service

### Subtasks:
- [ ] Implement user registration:
  - Validate input (username, email, password strength)
  - Generate salt for password hashing
  - Hash password using BCrypt or PBKDF2
  - Store user in database
- [ ] Implement user login:
  - Verify credentials
  - Generate session token (JWT or session ID)
  - Store session information
  - Return authentication token
- [ ] Implement logout:
  - Invalidate session/token
- [ ] Implement password reset functionality (optional)

### Files to Create:
- `src/main/java/fm/mrc/safecloud/auth/UserAuthService.java`
- `src/main/java/fm/mrc/safecloud/auth/PasswordHasher.java`
- `src/main/java/fm/mrc/safecloud/auth/AuthException.java`

### Key Methods:
```java
public class UserAuthService {
    public boolean registerUser(String username, String email, String password);
    public String loginUser(String username, String password);
    public void logoutUser(String sessionToken);
    public boolean validateSession(String sessionToken);
    public String getCurrentUserId(String sessionToken);
}
```

---

## Task 3: Session Management

### Subtasks:
- [ ] Design session storage (in-memory or database)
- [ ] Implement session creation
- [ ] Implement session validation
- [ ] Implement session expiration (e.g., 30 minutes inactivity)
- [ ] Implement session cleanup for expired sessions

### Files to Create:
- `src/main/java/fm/mrc/safecloud/auth/SessionManager.java`
- `src/main/java/fm/mrc/safecloud/auth/Session.java`

### Key Methods:
```java
public class SessionManager {
    public String createSession(String userId);
    public boolean isValidSession(String sessionToken);
    public void invalidateSession(String sessionToken);
    public String getUserIdFromSession(String sessionToken);
    public void extendSession(String sessionToken);
}
```

---

## Task 4: User Repository (Database Access Layer)

### Subtasks:
- [ ] Implement CRUD operations for users
- [ ] Implement user lookup by username/email
- [ ] Implement user information retrieval
- [ ] Add transaction management
- [ ] Handle database exceptions

### Files to Create:
- `src/main/java/fm/mrc/safecloud/database/UserRepository.java`
- `src/main/java/fm/mrc/safecloud/database/FileRepository.java` (for file metadata)

### Key Methods:
```java
public class UserRepository {
    public void createUser(User user);
    public User findByUsername(String username);
    public User findByEmail(String email);
    public User findById(String userId);
    public void updateUser(User user);
    public void deleteUser(String userId);
}
```

---

## Task 5: Audit Logging System

### Subtasks:
- [ ] Design log entry structure
- [ ] Implement logging for:
  - User login/logout events
  - File upload events
  - File download events
  - Encryption key generation
  - Authentication failures
  - System errors
- [ ] Implement log retrieval (with filtering)
- [ ] Implement log rotation/archival
- [ ] Add IP address tracking

### Files to Create:
- `src/main/java/fm/mrc/safecloud/logging/AuditLogger.java`
- `src/main/java/fm/mrc/safecloud/logging/LogEntry.java`
- `src/main/java/fm/mrc/safecloud/logging/LogRepository.java`

### Key Methods:
```java
public class AuditLogger {
    public void logLogin(String userId, String ipAddress);
    public void logLogout(String userId);
    public void logFileUpload(String userId, String fileId, String fileName);
    public void logFileDownload(String userId, String fileId);
    public void logKeyGeneration(String userId);
    public void logError(String userId, String errorMessage, Exception e);
    public List<LogEntry> getLogs(String userId, Date from, Date to);
    public List<LogEntry> getLogsByActivity(String activity);
}
```

---

## Task 6: User Service Interface (for other members)

### Subtasks:
- [ ] Create interface that Member 3 will use
- [ ] Implement user information retrieval
- [ ] Implement activity logging wrapper
- [ ] Document API usage

### Files to Create:
- `src/main/java/fm/mrc/safecloud/auth/IUserService.java`
- `src/main/java/fm/mrc/safecloud/auth/UserService.java` (implementation)

### Interface:
```java
public interface IUserService {
    boolean registerUser(String username, String email, String password);
    User getUserInfo(String userId);
    void logUserActivity(String userId, String activity, String details);
    boolean isUserAuthenticated(String sessionToken);
}
```

---

## Task 7: Testing

### Subtasks:
- [ ] Unit tests for UserAuthService
- [ ] Unit tests for SessionManager
- [ ] Unit tests for UserRepository
- [ ] Unit tests for AuditLogger
- [ ] Integration tests for authentication flow
- [ ] Test password hashing security
- [ ] Test session expiration

### Files to Create:
- `src/test/java/fm/mrc/safecloud/auth/UserAuthServiceTest.java`
- `src/test/java/fm/mrc/safecloud/auth/SessionManagerTest.java`
- `src/test/java/fm/mrc/safecloud/database/UserRepositoryTest.java`
- `src/test/java/fm/mrc/safecloud/logging/AuditLoggerTest.java`

---

## Task 8: Security Considerations

### Subtasks:
- [ ] Implement password strength validation
- [ ] Add rate limiting for login attempts
- [ ] Implement account lockout after failed attempts
- [ ] Secure password storage (never store plaintext)
- [ ] Use HTTPS for all authentication endpoints
- [ ] Implement CSRF protection
- [ ] Sanitize all user inputs

---

## Dependencies to Add

Add these to `app/build.gradle.kts`:
```kotlin
dependencies {
    // Database
    implementation("mysql:mysql-connector-java:8.0.33")
    // OR for SQLite
    // implementation("org.xerial:sqlite-jdbc:3.42.0.0")
    
    // Connection Pooling
    implementation("com.zaxxer:HikariCP:5.0.1")
    
    // Password Hashing
    implementation("org.mindrot:jbcrypt:0.4")
    // OR
    // implementation("org.bouncycastle:bcprov-jdk15on:1.70")
    
    // JWT for tokens (optional)
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")
    implementation("io.jsonwebtoken:jjwt-impl:0.11.5")
    implementation("io.jsonwebtoken:jjwt-jackson:0.11.5")
}
```

---

## Deliverables Checklist

- [ ] Database schema SQL file
- [ ] DatabaseHelper class
- [ ] UserAuthService with registration/login
- [ ] SessionManager
- [ ] UserRepository
- [ ] AuditLogger
- [ ] IUserService interface
- [ ] Unit tests (minimum 80% coverage)
- [ ] Documentation (JavaDoc comments)

---

## Integration Points

### Provide to Member 2:
- User authentication validation (if needed for key storage)

### Provide to Member 3:
- `IUserService` interface
- Authentication endpoints/servlets
- Session validation utilities

---

## Estimated Time: 3-4 weeks

Good luck! 🚀

