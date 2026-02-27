# SafeCloud Project Division Plan
## Three-Member Team Assignment

---

## Overview
This document divides the SafeCloud project into three distinct work packages, each assigned to one team member. Each package is designed to be relatively independent with clear interfaces for integration.

---

## **MEMBER 1: Authentication & Database Layer**
**Primary Responsibilities:** User management, security, and data persistence

### Modules Assigned:
1. **Module 1: User Authentication and Access Control**
   - User registration functionality
   - Login/logout mechanisms
   - Password hashing (salted hashing algorithms)
   - Session/token management
   - Access control validation
   - User state management

2. **Module 7: Database Management**
   - MySQL database schema design
   - User information storage
   - Authentication credentials storage
   - File metadata storage (filenames, timestamps, encrypted key references)
   - Database connection management
   - Query optimization
   - Sensitive field encryption at database level

3. **Module 6: Audit Logging and Activity Monitoring**
   - Event logging system
   - User login tracking
   - File upload/download logging
   - Encryption key generation logging
   - Error logging
   - Log storage and retrieval
   - Administrative log viewing interface

### Deliverables:
- `UserAuthService.java` - Authentication service
- `UserRepository.java` - Database access for users
- `SessionManager.java` - Session/token management
- `AuditLogger.java` - Logging service
- `DatabaseHelper.java` - Database connection and utilities
- Database schema SQL files
- Unit tests for authentication and database operations

### Key Interfaces to Provide:
```java
// For Member 2 (Cryptography)
public interface IUserAuth {
    boolean authenticateUser(String username, String password);
    String getCurrentUserId();
    boolean isUserAuthenticated();
}

// For Member 3 (UI & Cloud)
public interface IUserService {
    boolean registerUser(String username, String email, String password);
    User getUserInfo(String userId);
    void logUserActivity(String userId, String activity, String details);
}
```

### Dependencies:
- MySQL 8.0 or SQLite
- Java Cryptography Extension (JCE) for password hashing
- Apache Tomcat 9.0+ (for servlet context if needed)

---

## **MEMBER 2: Cryptography Core**
**Primary Responsibilities:** Encryption, decryption, and key management

### Modules Assigned:
1. **Module 2: File Encryption and Decryption (AES Module)**
   - AES-256 encryption implementation
   - AES-256 decryption implementation
   - GCM or CBC mode selection and implementation
   - Proper padding handling
   - Support for diverse file sizes and formats
   - Client-side encryption processing

2. **Module 3: Key Management and Hybrid Encryption (ECC Module)**
   - ECC key pair generation (P-256 or brainpoolP256)
   - AES session key generation
   - ECC public key encryption of AES keys
   - ECC private key decryption of AES keys
   - Key storage and retrieval mechanisms
   - Secure key exchange implementation

### Deliverables:
- `AESEncryptionService.java` - AES encryption/decryption
- `ECCKeyManager.java` - ECC key pair management
- `HybridEncryptionService.java` - Hybrid AES+ECC encryption
- `KeyExchangeService.java` - Secure key exchange
- `CryptoUtils.java` - Cryptographic utilities
- Unit tests for all cryptographic operations
- Performance benchmarks

### Key Interfaces to Provide:
```java
// For Member 3 (UI & Cloud)
public interface IEncryptionService {
    EncryptedFile encryptFile(File file, byte[] aesKey) throws CryptoException;
    File decryptFile(EncryptedFile encryptedFile, byte[] aesKey) throws CryptoException;
    byte[] generateAESKey();
}

public interface IKeyManagementService {
    KeyPair generateECCKeyPair();
    byte[] encryptAESKeyWithECC(byte[] aesKey, PublicKey eccPublicKey);
    byte[] decryptAESKeyWithECC(byte[] encryptedAESKey, PrivateKey eccPrivateKey);
    void storeUserKeys(String userId, KeyPair keyPair);
    KeyPair getUserKeys(String userId);
}
```

### Dependencies:
- Java Cryptography Extension (JCE)
- Bouncy Castle API (for ECC support)
- No direct database access (keys stored via Member 1's interfaces)

---

## **MEMBER 3: User Interface & Cloud Integration**
**Primary Responsibilities:** User experience, file operations, and cloud storage

### Modules Assigned:
1. **Module 5: User Interface**
   - Web application UI (JSP with servlets)
   - User registration/login forms
   - File upload interface
   - File download interface
   - File management dashboard
   - User profile management
   - Operation status displays
   - RESTful API endpoints or servlet handlers

2. **Module 4: File Handling and Cloud Storage**
   - File reading and processing
   - Integration with AES and ECC modules
   - File upload coordination
   - File download coordination
   - Cloud storage service integration
   - Encrypted file storage
   - Metadata management
   - HTTP API for file transactions
   - Data integrity verification

### Deliverables:
- `FileUploadServlet.java` - File upload handler
- `FileDownloadServlet.java` - File download handler
- `CloudStorageService.java` - Cloud storage integration
- `FileHandler.java` - File operations coordinator
- JSP pages (login.jsp, register.jsp, dashboard.jsp, upload.jsp, etc.)
- CSS/JavaScript for UI enhancement
- RESTful API documentation
- Integration tests

### Key Interfaces to Consume:
- Uses `IUserService` from Member 1
- Uses `IEncryptionService` and `IKeyManagementService` from Member 2

### Dependencies:
- Apache Tomcat 9.0+
- JSP/Servlet API
- Integration with Member 1's authentication
- Integration with Member 2's cryptography services
- Cloud storage SDK (AWS S3, Google Cloud Storage, or local file system)

---

## Integration Points & Communication

### Shared Data Models:
All three members should agree on these common models:

```java
// User.java - Defined by Member 1, used by all
public class User {
    private String userId;
    private String username;
    private String email;
    private String passwordHash;
    // getters/setters
}

// EncryptedFile.java - Defined by Member 2, used by Member 3
public class EncryptedFile {
    private byte[] encryptedData;
    private byte[] encryptedAESKey;
    private String originalFileName;
    private String fileId;
    private long uploadTimestamp;
    // getters/setters
}

// FileMetadata.java - Defined by Member 3, stored by Member 1
public class FileMetadata {
    private String fileId;
    private String userId;
    private String fileName;
    private long fileSize;
    private Date uploadDate;
    private String encryptedKeyReference;
    // getters/setters
}
```

### Integration Sequence:
1. **Member 1** sets up database and authentication foundation
2. **Member 2** implements cryptography modules (can work in parallel)
3. **Member 3** builds UI and integrates with both Member 1 and Member 2's services

### Testing Strategy:
- **Member 1**: Unit tests for auth, database operations, logging
- **Member 2**: Unit tests for encryption/decryption, key management
- **Member 3**: Integration tests for end-to-end file operations
- **All**: Integration testing together before final deployment

---

## Project Structure Recommendation

```
SafeCloud/
├── app/
│   └── src/
│       └── main/
│           └── java/
│               └── fm/
│                   └── mrc/
│                       └── safecloud/
│                           ├── auth/              # Member 1
│                           │   ├── UserAuthService.java
│                           │   ├── SessionManager.java
│                           │   └── ...
│                           ├── database/           # Member 1
│                           │   ├── DatabaseHelper.java
│                           │   ├── UserRepository.java
│                           │   └── ...
│                           ├── logging/            # Member 1
│                           │   ├── AuditLogger.java
│                           │   └── ...
│                           ├── crypto/             # Member 2
│                           │   ├── aes/
│                           │   │   └── AESEncryptionService.java
│                           │   ├── ecc/
│                           │   │   └── ECCKeyManager.java
│                           │   └── hybrid/
│                           │       └── HybridEncryptionService.java
│                           ├── storage/            # Member 3
│                           │   ├── CloudStorageService.java
│                           │   ├── FileHandler.java
│                           │   └── ...
│                           ├── servlets/           # Member 3
│                           │   ├── FileUploadServlet.java
│                           │   ├── FileDownloadServlet.java
│                           │   └── ...
│                           └── models/             # Shared
│                               ├── User.java
│                               ├── EncryptedFile.java
│                               └── FileMetadata.java
├── webapp/                      # Member 3
│   ├── WEB-INF/
│   │   ├── web.xml
│   │   └── ...
│   └── jsp/
│       ├── login.jsp
│       ├── register.jsp
│       ├── dashboard.jsp
│       └── ...
└── database/                    # Member 1
    └── schema.sql
```

---

## Timeline & Milestones

### Week 1-2: Foundation
- **Member 1**: Database schema, basic authentication
- **Member 2**: AES encryption implementation
- **Member 3**: Basic UI structure, servlet setup

### Week 3-4: Core Features
- **Member 1**: Complete authentication, audit logging
- **Member 2**: ECC implementation, hybrid encryption
- **Member 3**: File upload/download, cloud integration

### Week 5-6: Integration & Testing
- **All**: Integration testing
- **All**: Bug fixes and optimization
- **All**: Documentation and deployment preparation

---

## Communication Guidelines

1. **Daily Standups**: Brief updates on progress and blockers
2. **Shared Repository**: Use Git with feature branches
3. **API Contracts**: Define and document interfaces early
4. **Code Reviews**: Review each other's code before merging
5. **Issue Tracking**: Use GitHub Issues or similar for task management

---

## Notes

- Each member should create their own feature branch: `feature/member1-auth`, `feature/member2-crypto`, `feature/member3-ui`
- Merge to `develop` branch after code review
- Master/main branch should always be stable
- Regular integration testing is crucial to catch issues early

---

**Last Updated:** [Current Date]
**Version:** 1.0

