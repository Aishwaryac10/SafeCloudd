# Interface Contracts Between Team Members

This document defines the interfaces that each member must provide and consume.

## Member 1 → Member 3

### IUserService
**Location**: `app/src/main/java/fm/mrc/safecloud/auth/IUserService.java`

**Methods**:
- `boolean registerUser(String username, String email, String password)`
- `User getUserInfo(String userId)`
- `void logUserActivity(String userId, String activity, String details)`
- `boolean isUserAuthenticated(String sessionToken)`
- `String getCurrentUserId(String sessionToken)`

**Usage**: Member 3 will use this interface for:
- User registration and authentication
- Getting user information
- Logging user activities
- Validating user sessions

---

## Member 2 → Member 3

### IEncryptionService
**Location**: `app/src/main/java/fm/mrc/safecloud/crypto/IEncryptionService.java`

**Methods**:
- `EncryptedFile encryptFile(File file, byte[] aesKey)`
- `File decryptFile(EncryptedFile encryptedFile, byte[] aesKey)`
- `byte[] generateAESKey()`

**Usage**: Member 3 will use this interface for:
- Encrypting files before upload
- Decrypting files after download
- Generating AES keys

### IKeyManagementService
**Location**: `app/src/main/java/fm/mrc/safecloud/crypto/IKeyManagementService.java`

**Methods**:
- `KeyPair generateECCKeyPair()`
- `byte[] encryptAESKeyWithECC(byte[] aesKey, PublicKey eccPublicKey)`
- `byte[] decryptAESKeyWithECC(byte[] encryptedAESKey, PrivateKey eccPrivateKey)`
- `void storeUserKeys(String userId, KeyPair keyPair)`
- `KeyPair getUserKeys(String userId)`

**Usage**: Member 3 will use this interface for:
- Managing ECC key pairs for users
- Encrypting/decrypting AES keys with ECC
- Storing and retrieving user keys

---

## Shared Models

All members use these shared models:

### User
**Location**: `app/src/main/java/fm/mrc/safecloud/models/User.java`
- Defined by: Member 1
- Used by: All members

### FileMetadata
**Location**: `app/src/main/java/fm/mrc/safecloud/models/FileMetadata.java`
- Defined by: Member 3
- Used by: Member 1 (storage), Member 3 (display)

### EncryptedFile
**Location**: `app/src/main/java/fm/mrc/safecloud/models/EncryptedFile.java`
- Defined by: Member 2
- Used by: Member 2 (encryption), Member 3 (file handling)

---

## Implementation Guidelines

1. **Do not modify interfaces without team consensus**
2. **Implement interfaces in your respective modules**
3. **Throw appropriate exceptions** (CryptoException for Member 2, standard exceptions for others)
4. **Document any additional methods** you add to implementations
5. **Test interfaces thoroughly** before integration

---

## Integration Flow Example

### File Upload Flow:
```
Member 3 (UI) 
  → Calls IUserService.isUserAuthenticated() [Member 1]
  → Calls IEncryptionService.generateAESKey() [Member 2]
  → Calls IEncryptionService.encryptFile() [Member 2]
  → Calls IKeyManagementService.getUserKeys() [Member 2]
  → Calls IKeyManagementService.encryptAESKeyWithECC() [Member 2]
  → Uploads to cloud storage [Member 3]
  → Calls IUserService.logUserActivity() [Member 1]
```

### File Download Flow:
```
Member 3 (UI)
  → Calls IUserService.isUserAuthenticated() [Member 1]
  → Downloads from cloud storage [Member 3]
  → Calls IKeyManagementService.getUserKeys() [Member 2]
  → Calls IKeyManagementService.decryptAESKeyWithECC() [Member 2]
  → Calls IEncryptionService.decryptFile() [Member 2]
  → Returns file to user [Member 3]
  → Calls IUserService.logUserActivity() [Member 1]
```

---

## Notes

- All interfaces are defined but not yet implemented
- Each member should implement their respective interfaces
- Test interfaces with mock implementations before full integration
- Update this document if interfaces change

