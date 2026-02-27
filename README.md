# SafeCloud - Secure Cloud Storage Application

## Project Description

SafeCloud is a robust and efficient cloud data security application that combines Advanced Encryption Standard (AES) and Elliptic Curve Cryptography (ECC) in a hybrid cryptographic model. The system ensures secure data storage in the cloud by encrypting files locally before upload, using AES for fast symmetric encryption and ECC for secure key management.

## Key Features

- 🔐 **Hybrid Encryption**: AES-256 for file encryption + ECC for key management
- 👤 **User Authentication**: Secure registration, login, and session management
- 📁 **File Management**: Secure upload and download of encrypted files
- ☁️ **Cloud Storage**: Integration with cloud storage providers
- 📊 **Audit Logging**: Comprehensive activity monitoring and logging
- 🗄️ **Database Management**: Secure storage of user data and metadata

## Technology Stack

- **Language**: Java (JDK 11+)
- **Framework**: JSP/Servlets
- **Database**: MySQL 8.0 or SQLite
- **Server**: Apache Tomcat 9.0+
- **Cryptography**: 
  - Java Cryptography Extension (JCE)
  - Bouncy Castle API (for ECC)
- **IDE**: Eclipse/IntelliJ IDEA

## Project Structure

```
SafeCloud/
├── app/                    # Android/Java application
├── webapp/                 # Web application (JSP/Servlets)
├── database/              # Database schemas and scripts
├── PROJECT_DIVISION.md    # Overall project division plan
├── MEMBER1_TASKS.md       # Tasks for Member 1
├── MEMBER2_TASKS.md       # Tasks for Member 2
├── MEMBER3_TASKS.md       # Tasks for Member 3
└── QUICK_START.md         # Quick start guide
```

## Team Division

This project is divided among **3 team members**:

1. **Member 1**: Authentication & Database Layer
   - User authentication and access control
   - Database management
   - Audit logging

2. **Member 2**: Cryptography Core
   - AES encryption/decryption
   - ECC key management
   - Hybrid encryption implementation

3. **Member 3**: User Interface & Cloud Integration
   - Web user interface
   - File handling
   - Cloud storage integration

See `PROJECT_DIVISION.md` for detailed division of work.

## Getting Started

1. **Read the documentation**:
   - Start with `QUICK_START.md`
   - Review `PROJECT_DIVISION.md`
   - Check your assigned task file (`MEMBER1_TASKS.md`, `MEMBER2_TASKS.md`, or `MEMBER3_TASKS.md`)

2. **Set up development environment**:
   - Install JDK 11+
   - Install Apache Tomcat 9.0+
   - Install MySQL 8.0 or SQLite
   - Set up your IDE

3. **Clone and setup**:
   ```bash
   git clone <repository-url>
   cd SafeCloud
   ./gradlew build
   ```

4. **Create your feature branch**:
   ```bash
   git checkout -b feature/member1-auth    # or member2-crypto, member3-ui
   ```

## Module Overview

### Module 1: User Authentication and Access Control
Handles user registration, login, session management, and access control.

### Module 2: File Encryption and Decryption (AES Module)
Implements AES-256 encryption/decryption with secure modes (GCM/CBC).

### Module 3: Key Management and Hybrid Encryption (ECC Module)
Manages ECC key pairs and implements hybrid AES+ECC encryption.

### Module 4: File Handling and Cloud Storage
Manages file operations and integrates with cloud storage services.

### Module 5: User Interface
Web-based UI for file management and user operations.

### Module 6: Audit Logging and Activity Monitoring
Logs all critical system events and user activities.

### Module 7: Database Management
Manages database schema, connections, and data persistence.

## Security Features

- ✅ AES-256 encryption for file data
- ✅ ECC-based key management
- ✅ Salted password hashing
- ✅ Secure session management
- ✅ Client-side encryption (data never unencrypted in cloud)
- ✅ Audit logging for compliance
- ✅ Input validation and sanitization

## Development Guidelines

- Follow Java coding standards
- Write unit tests for all modules
- Document code with JavaDoc
- Use Git for version control
- Review code before merging
- Test integration points regularly

## Dependencies

Key dependencies (see individual task files for complete lists):

- `org.bouncycastle:bcprov-jdk15on:1.70` - ECC support
- `mysql:mysql-connector-java:8.0.33` - MySQL driver
- `com.zaxxer:HikariCP:5.0.1` - Connection pooling
- `javax.servlet:javax.servlet-api:4.0.1` - Servlet API

## Testing

Run tests with:
```bash
./gradlew test
```

Each member is responsible for unit tests of their modules. Integration tests should be coordinated among all members.

## Documentation

- `PROJECT_DIVISION.md` - Overall project structure and division
- `MEMBER1_TASKS.md` - Detailed tasks for Member 1
- `MEMBER2_TASKS.md` - Detailed tasks for Member 2
- `MEMBER3_TASKS.md` - Detailed tasks for Member 3
- `QUICK_START.md` - Quick start guide

## License

[Specify your license here]

## Contributors

- Member 1: Authentication & Database
- Member 2: Cryptography Core
- Member 3: UI & Cloud Integration

---

**For detailed task breakdown, see the individual member task files.**

