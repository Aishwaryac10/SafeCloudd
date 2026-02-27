# SafeCloud Quick Start Guide

## Project Overview
SafeCloud is a secure cloud storage application using hybrid AES+ECC encryption. The project is divided among 3 team members.

## Team Members & Responsibilities

### 👤 Member 1: Authentication & Database Layer
- **Focus**: User authentication, database management, audit logging
- **Key Files**: See `MEMBER1_TASKS.md`
- **Main Deliverables**: Authentication service, database schema, session management, audit logging

### 🔐 Member 2: Cryptography Core
- **Focus**: AES encryption, ECC key management, hybrid encryption
- **Key Files**: See `MEMBER2_TASKS.md`
- **Main Deliverables**: Encryption services, key management, cryptographic utilities

### 🎨 Member 3: User Interface & Cloud Integration
- **Focus**: Web UI, file handling, cloud storage integration
- **Key Files**: See `MEMBER3_TASKS.md`
- **Main Deliverables**: Web interface, file upload/download, cloud storage service

## Getting Started

### Prerequisites
1. **Java Development Kit (JDK 11 or above)**
   - Download from: https://adoptium.net/ or Oracle
   - Verify: `java -version`

2. **Apache Tomcat 9.0+** (for web deployment)
   - Download from: https://tomcat.apache.org/
   - Or use embedded Tomcat in development

3. **MySQL 8.0 or SQLite** (for database)
   - MySQL: https://dev.mysql.com/downloads/
   - SQLite: Usually included or https://www.sqlite.org/

4. **IDE** (Eclipse/IntelliJ IDEA)
   - IntelliJ IDEA: https://www.jetbrains.com/idea/
   - Eclipse: https://www.eclipse.org/

5. **Git** (for version control)
   - Download from: https://git-scm.com/

### Initial Setup

1. **Clone/Setup Repository**
   ```bash
   git clone <repository-url>
   cd SafeCloud
   ```

2. **Create Feature Branches**
   ```bash
   git checkout -b feature/member1-auth
   git checkout -b feature/member2-crypto
   git checkout -b feature/member3-ui
   ```

3. **Install Dependencies**
   - Open project in your IDE
   - Let Gradle sync dependencies
   - Or run: `./gradlew build`

4. **Database Setup** (Member 1)
   ```bash
   # Create database
   mysql -u root -p
   CREATE DATABASE safecloud;
   # Then run schema.sql (to be created by Member 1)
   ```

## Project Structure

```
SafeCloud/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── fm/mrc/safecloud/
│       │   │       ├── auth/              # Member 1
│       │   │       ├── database/          # Member 1
│       │   │       ├── logging/           # Member 1
│       │   │       ├── crypto/            # Member 2
│       │   │       │   ├── aes/
│       │   │       │   ├── ecc/
│       │   │       │   └── hybrid/
│       │   │       ├── storage/           # Member 3
│       │   │       ├── servlets/          # Member 3
│       │   │       └── models/            # Shared
│       │   └── resources/
│       └── test/
├── webapp/                                # Member 3
│   ├── WEB-INF/
│   ├── jsp/
│   ├── css/
│   └── js/
├── database/                              # Member 1
│   └── schema.sql
├── PROJECT_DIVISION.md
├── MEMBER1_TASKS.md
├── MEMBER2_TASKS.md
├── MEMBER3_TASKS.md
└── QUICK_START.md
```

## Development Workflow

### Daily Workflow
1. **Pull latest changes**
   ```bash
   git checkout develop
   git pull origin develop
   ```

2. **Work on your feature branch**
   ```bash
   git checkout feature/member1-auth  # or member2-crypto, member3-ui
   # Make changes
   git add .
   git commit -m "Description of changes"
   ```

3. **Push to remote**
   ```bash
   git push origin feature/member1-auth
   ```

4. **Create Pull Request** (when feature is ready)
   - Create PR from your feature branch to `develop`
   - Request review from other team members
   - Merge after approval

### Integration Testing
- Test your module independently first
- Coordinate with other members for integration testing
- Use shared test data/models

## Communication

### Recommended Tools
- **GitHub Issues**: For task tracking and bugs
- **Pull Requests**: For code review
- **Daily Standups**: Brief updates (15 min)
- **Weekly Meetings**: Integration planning

### Communication Channels
- Use project chat/email for quick questions
- Document decisions in project wiki/docs
- Update task files when completing items

## Key Integration Points

### Shared Models (Define Early)
All members should agree on these data structures:

1. **User Model** (Member 1 defines, all use)
2. **EncryptedFile Model** (Member 2 defines, Member 3 uses)
3. **FileMetadata Model** (Member 3 defines, Member 1 stores)

### Interfaces to Define
- `IUserService` (Member 1 provides)
- `IEncryptionService` (Member 2 provides)
- `IKeyManagementService` (Member 2 provides)

## Testing Strategy

### Unit Tests
- Each member writes unit tests for their modules
- Aim for 80%+ code coverage
- Run tests before committing

### Integration Tests
- Test modules together
- Test end-to-end file upload/download
- Test authentication flow

### Running Tests
```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "ClassName"
```

## Common Issues & Solutions

### Issue: Database Connection Failed
- **Solution**: Check database credentials in `DatabaseConfig.java`
- Verify MySQL service is running
- Check firewall settings

### Issue: Cryptographic Operations Fail
- **Solution**: Install JCE Unlimited Strength Policy Files
- Check Bouncy Castle dependencies
- Verify Java version (JDK 11+)

### Issue: Servlet Not Found
- **Solution**: Check `web.xml` configuration
- Verify servlet annotations
- Check Tomcat deployment

## Timeline

### Week 1-2: Foundation
- Member 1: Database + Basic Auth
- Member 2: AES Implementation
- Member 3: Basic UI Structure

### Week 3-4: Core Features
- Member 1: Complete Auth + Logging
- Member 2: ECC + Hybrid Encryption
- Member 3: File Upload/Download

### Week 5-6: Integration
- All: Integration Testing
- All: Bug Fixes
- All: Documentation

## Resources

### Documentation
- Java Cryptography: https://docs.oracle.com/javase/8/docs/technotes/guides/security/crypto/CryptoSpec.html
- Bouncy Castle: https://www.bouncycastle.org/documentation.html
- JSP/Servlet: https://docs.oracle.com/javaee/7/tutorial/servlets.htm
- MySQL: https://dev.mysql.com/doc/

### Libraries
- Bouncy Castle: For ECC support
- HikariCP: For database connection pooling
- JWT: For token-based authentication (optional)

## Next Steps

1. **Read your assigned task file**:
   - Member 1: `MEMBER1_TASKS.md`
   - Member 2: `MEMBER2_TASKS.md`
   - Member 3: `MEMBER3_TASKS.md`

2. **Set up your development environment**

3. **Start with Task 1 in your task file**

4. **Communicate with team members** about interfaces and models

5. **Commit early and often**

## Questions?

- Check your task file first
- Ask team members
- Refer to project documentation
- Search online for specific technical issues

---

**Good luck with the project! 🚀**

