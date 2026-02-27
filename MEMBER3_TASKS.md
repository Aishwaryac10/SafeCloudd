# Member 3: User Interface & Cloud Integration - Detailed Tasks

## Overview
You are responsible for the user interface, file handling operations, and cloud storage integration. You'll integrate with Member 1's authentication and Member 2's cryptography services.

---

## Task 1: Project Setup & Web Application Structure

### Subtasks:
- [ ] Set up web application structure (if using JSP/Servlets)
- [ ] Configure web.xml or use annotations
- [ ] Set up servlet context
- [ ] Configure JSP support
- [ ] Set up static resources (CSS, JS, images)
- [ ] Configure build for web deployment

### Files to Create:
- `webapp/WEB-INF/web.xml` (if using XML config)
- `webapp/WEB-INF/classes/` (compiled classes)
- `webapp/css/` (stylesheets)
- `webapp/js/` (JavaScript files)
- `webapp/images/` (image assets)

### Configuration:
```xml
<!-- web.xml example -->
<web-app>
    <servlet>
        <servlet-name>FileUploadServlet</servlet-name>
        <servlet-class>fm.mrc.safecloud.servlets.FileUploadServlet</servlet-class>
    </servlet>
    <servlet-mapping>
        <servlet-name>FileUploadServlet</servlet-name>
        <url-pattern>/upload</url-pattern>
    </servlet-mapping>
</web-app>
```

---

## Task 2: User Interface - Authentication Pages

### Subtasks:
- [ ] Design and implement login page:
  - Username/email input
  - Password input
  - Login button
  - Error message display
  - "Remember me" option (optional)
- [ ] Design and implement registration page:
  - Username input
  - Email input
  - Password input with strength indicator
  - Confirm password
  - Register button
  - Validation feedback
- [ ] Design and implement logout functionality
- [ ] Add responsive design (mobile-friendly)
- [ ] Add form validation (client-side and server-side)

### Files to Create:
- `webapp/jsp/login.jsp`
- `webapp/jsp/register.jsp`
- `webapp/jsp/error.jsp`
- `webapp/css/auth.css`
- `webapp/js/auth-validation.js`

### Integration:
- Use Member 1's `IUserService` for authentication
- Handle session management
- Redirect to dashboard after successful login

---

## Task 3: User Interface - Dashboard

### Subtasks:
- [ ] Design main dashboard layout:
  - Navigation bar with user info
  - File upload section
  - File list/table
  - Logout button
- [ ] Display user information
- [ ] Show file statistics (total files, total size)
- [ ] Add search/filter functionality for files
- [ ] Implement pagination for large file lists
- [ ] Add responsive design

### Files to Create:
- `webapp/jsp/dashboard.jsp`
- `webapp/jsp/includes/navbar.jsp`
- `webapp/jsp/includes/sidebar.jsp`
- `webapp/css/dashboard.css`
- `webapp/js/dashboard.js`

### Integration:
- Use Member 1's `IUserService` to get user info
- Use Member 1's database to fetch file metadata
- Display files with upload date, size, name

---

## Task 4: File Upload Functionality

### Subtasks:
- [ ] Create file upload form:
  - File selection input
  - Upload button
  - Progress indicator
  - File size validation
  - File type validation (optional)
- [ ] Implement FileUploadServlet:
  - Receive multipart file upload
  - Validate file
  - Get current user from session
  - Call encryption services
  - Upload to cloud storage
  - Save metadata to database
  - Return success/error response
- [ ] Add drag-and-drop support (optional)
- [ ] Add multiple file upload (optional)
- [ ] Implement upload progress tracking

### Files to Create:
- `src/main/java/fm/mrc/safecloud/servlets/FileUploadServlet.java`
- `webapp/jsp/upload.jsp` (or integrate into dashboard)
- `webapp/js/upload.js`

### Integration Flow:
```
1. User selects file → FileUploadServlet
2. Validate user session (Member 1)
3. Generate AES key (Member 2)
4. Encrypt file with AES (Member 2)
5. Get user's ECC public key
6. Encrypt AES key with ECC (Member 2)
7. Upload encrypted file to cloud (Member 3)
8. Save metadata to database (Member 1)
9. Log activity (Member 1)
10. Return success to user
```

### Key Methods:
```java
@WebServlet("/upload")
public class FileUploadServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response) {
        // 1. Get authenticated user
        // 2. Get uploaded file
        // 3. Encrypt file using Member 2's services
        // 4. Upload to cloud storage
        // 5. Save metadata
        // 6. Return response
    }
}
```

---

## Task 5: File Download Functionality

### Subtasks:
- [ ] Create file download interface:
  - File list with download buttons
  - Download confirmation
  - Download progress indicator
- [ ] Implement FileDownloadServlet:
  - Validate user session
  - Verify file ownership
  - Retrieve encrypted file from cloud
  - Get encrypted AES key from database
  - Decrypt AES key with user's ECC private key
  - Decrypt file with AES key
  - Stream decrypted file to user
  - Log download activity
- [ ] Handle large file downloads efficiently
- [ ] Add download speed optimization

### Files to Create:
- `src/main/java/fm/mrc/safecloud/servlets/FileDownloadServlet.java`
- `webapp/js/download.js`

### Integration Flow:
```
1. User clicks download → FileDownloadServlet
2. Validate user session (Member 1)
3. Verify file ownership (Member 1)
4. Retrieve encrypted file from cloud (Member 3)
5. Get encrypted AES key from database (Member 1)
6. Decrypt AES key with ECC private key (Member 2)
7. Decrypt file with AES key (Member 2)
8. Stream file to user
9. Log activity (Member 1)
```

---

## Task 6: File Handler Component

### Subtasks:
- [ ] Create FileHandler class to coordinate operations:
  - Integrate with Member 2's encryption services
  - Coordinate file operations
  - Handle errors gracefully
  - Manage file streams
- [ ] Implement file validation:
  - Size limits
  - File type checks
  - Name sanitization
- [ ] Add file metadata management

### Files to Create:
- `src/main/java/fm/mrc/safecloud/storage/FileHandler.java`
- `src/main/java/fm/mrc/safecloud/storage/FileValidator.java`
- `src/main/java/fm/mrc/safecloud/models/FileMetadata.java`

### Key Methods:
```java
public class FileHandler {
    public EncryptedFile encryptAndPrepareUpload(File file, String userId) throws Exception;
    public File decryptAndPrepareDownload(String fileId, String userId) throws Exception;
    public void validateFile(File file) throws ValidationException;
    public FileMetadata getFileMetadata(String fileId, String userId);
}
```

---

## Task 7: Cloud Storage Service

### Subtasks:
- [ ] Choose cloud storage provider:
  - AWS S3
  - Google Cloud Storage
  - Azure Blob Storage
  - Local file system (for development)
- [ ] Implement CloudStorageService:
  - Upload encrypted files
  - Download encrypted files
  - Delete files
  - List files (optional)
  - Generate secure URLs (optional)
- [ ] Add error handling and retry logic
- [ ] Implement connection pooling
- [ ] Add file integrity verification

### Files to Create:
- `src/main/java/fm/mrc/safecloud/storage/CloudStorageService.java`
- `src/main/java/fm/mrc/safecloud/storage/ICloudStorage.java` (interface)
- `src/main/java/fm/mrc/safecloud/storage/LocalStorageService.java` (for dev)
- `src/main/java/fm/mrc/safecloud/storage/S3StorageService.java` (if using AWS)

### Key Methods:
```java
public interface ICloudStorage {
    String uploadFile(byte[] fileData, String fileName) throws StorageException;
    byte[] downloadFile(String fileId) throws StorageException;
    void deleteFile(String fileId) throws StorageException;
    boolean fileExists(String fileId);
}
```

### Example Implementation (Local Storage for Development):
```java
public class LocalStorageService implements ICloudStorage {
    private String storagePath = "cloud_storage/";
    
    public String uploadFile(byte[] fileData, String fileName) {
        // Save to local directory
        // Return file ID/path
    }
    
    public byte[] downloadFile(String fileId) {
        // Read from local directory
        // Return file bytes
    }
}
```

---

## Task 8: RESTful API (Optional but Recommended)

### Subtasks:
- [ ] Design API endpoints:
  - POST /api/files/upload
  - GET /api/files
  - GET /api/files/{fileId}/download
  - DELETE /api/files/{fileId}
  - GET /api/user/profile
- [ ] Implement API servlets or use JAX-RS
- [ ] Add JSON request/response handling
- [ ] Add API authentication (token-based)
- [ ] Document API (Swagger/OpenAPI optional)

### Files to Create:
- `src/main/java/fm/mrc/safecloud/api/FileUploadAPI.java`
- `src/main/java/fm/mrc/safecloud/api/FileDownloadAPI.java`
- `src/main/java/fm/mrc/safecloud/api/FileListAPI.java`
- `src/main/java/fm/mrc/safecloud/api/ApiResponse.java`

---

## Task 9: User Profile Management

### Subtasks:
- [ ] Create profile page:
  - Display user information
  - Change password functionality
  - Account settings
- [ ] Implement profile update servlet
- [ ] Add password change functionality

### Files to Create:
- `webapp/jsp/profile.jsp`
- `src/main/java/fm/mrc/safecloud/servlets/ProfileServlet.java`

---

## Task 10: Error Handling & User Feedback

### Subtasks:
- [ ] Implement global error handler
- [ ] Create user-friendly error messages
- [ ] Add success/error notifications
- [ ] Implement loading indicators
- [ ] Add form validation feedback

### Files to Create:
- `webapp/jsp/error.jsp`
- `webapp/jsp/success.jsp`
- `webapp/js/notifications.js`

---

## Task 11: Security Features

### Subtasks:
- [ ] Implement CSRF protection
- [ ] Add input sanitization
- [ ] Validate file ownership before operations
- [ ] Implement rate limiting (optional)
- [ ] Secure file paths (prevent directory traversal)
- [ ] Add HTTPS enforcement (in production)

---

## Task 12: Testing

### Subtasks:
- [ ] Integration tests for file upload
- [ ] Integration tests for file download
- [ ] Test UI components
- [ ] Test error scenarios
- [ ] Test with various file types and sizes
- [ ] End-to-end testing

### Files to Create:
- `src/test/java/fm/mrc/safecloud/servlets/FileUploadServletTest.java`
- `src/test/java/fm/mrc/safecloud/servlets/FileDownloadServletTest.java`
- `src/test/java/fm/mrc/safecloud/storage/CloudStorageServiceTest.java`

---

## Dependencies to Add

Add these to `app/build.gradle.kts`:
```kotlin
dependencies {
    // Servlet API
    implementation("javax.servlet:javax.servlet-api:4.0.1")
    implementation("javax.servlet.jsp:jsp-api:2.2")
    
    // JSP Support (if using Tomcat)
    implementation("org.apache.tomcat.embed:tomcat-embed-jasper:9.0.65")
    
    // JSON Processing (for APIs)
    implementation("com.google.code.gson:gson:2.10.1")
    // OR
    // implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")
    
    // AWS S3 (if using)
    // implementation("com.amazonaws:aws-java-sdk-s3:1.12.470")
    
    // Google Cloud Storage (if using)
    // implementation("com.google.cloud:google-cloud-storage:2.22.0")
    
    // File Upload
    implementation("commons-fileupload:commons-fileupload:1.5")
    implementation("commons-io:commons-io:2.11.0")
    
    // For testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.3.1")
}
```

---

## Deliverables Checklist

- [ ] Web application structure
- [ ] Login/Register pages
- [ ] Dashboard with file management
- [ ] FileUploadServlet
- [ ] FileDownloadServlet
- [ ] FileHandler component
- [ ] CloudStorageService implementation
- [ ] User profile page
- [ ] Error handling pages
- [ ] Integration tests
- [ ] UI/UX documentation
- [ ] API documentation (if applicable)

---

## Integration Points

### Consume from Member 1:
- `IUserService` interface
- Authentication servlets/filters
- Database for file metadata
- Audit logging

### Consume from Member 2:
- `IEncryptionService` interface
- `IKeyManagementService` interface
- `EncryptedFile` model

### Provide:
- Complete user-facing application
- File upload/download functionality
- Cloud storage integration

---

## UI/UX Guidelines

1. **Design Principles**:
   - Clean and modern interface
   - Intuitive navigation
   - Clear feedback for user actions
   - Responsive design (mobile-friendly)

2. **Color Scheme**:
   - Use professional color palette
   - Ensure good contrast for accessibility
   - Consider dark mode (optional)

3. **User Experience**:
   - Show loading states
   - Provide clear error messages
   - Confirm destructive actions
   - Show file upload progress

---

## Estimated Time: 3-4 weeks

Good luck! 🎨

