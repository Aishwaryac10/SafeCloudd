# Member 2: Cryptography Core - Detailed Tasks

## Overview
You are responsible for all cryptographic operations including AES encryption/decryption, ECC key management, and hybrid encryption implementation.

---

## Task 1: AES Encryption Module

### Subtasks:
- [ ] Research and choose AES mode (GCM recommended for authenticated encryption)
- [ ] Implement AES-256 encryption:
  - Generate random IV (Initialization Vector)
  - Use proper padding (PKCS5Padding)
  - Support different file sizes
  - Handle large files efficiently (streaming)
- [ ] Implement AES-256 decryption:
  - Extract IV from encrypted data
  - Decrypt and unpad correctly
  - Verify data integrity
- [ ] Add error handling for corrupted data
- [ ] Optimize for performance

### Files to Create:
- `src/main/java/fm/mrc/safecloud/crypto/aes/AESEncryptionService.java`
- `src/main/java/fm/mrc/safecloud/crypto/aes/AESConstants.java`
- `src/main/java/fm/mrc/safecloud/crypto/CryptoException.java`

### Key Methods:
```java
public class AESEncryptionService {
    public EncryptedData encrypt(byte[] plaintext, byte[] key) throws CryptoException;
    public byte[] decrypt(EncryptedData encryptedData, byte[] key) throws CryptoException;
    public byte[] generateKey(); // Generate 256-bit AES key
    public EncryptedData encryptFile(File file, byte[] key) throws CryptoException;
    public void decryptToFile(EncryptedData encryptedData, File outputFile, byte[] key) throws CryptoException;
}
```

### Data Structure:
```java
public class EncryptedData {
    private byte[] iv;           // Initialization Vector
    private byte[] ciphertext;   // Encrypted data
    private byte[] tag;          // Authentication tag (if using GCM)
    // getters/setters
}
```

---

## Task 2: ECC Key Management Module

### Subtasks:
- [ ] Choose ECC curve (P-256 or brainpoolP256r1)
- [ ] Implement ECC key pair generation:
  - Generate public/private key pair
  - Store keys securely (private key should be encrypted)
- [ ] Implement key serialization/deserialization
- [ ] Implement key storage and retrieval
- [ ] Add key rotation capability (optional)

### Files to Create:
- `src/main/java/fm/mrc/safecloud/crypto/ecc/ECCKeyManager.java`
- `src/main/java/fm/mrc/safecloud/crypto/ecc/ECCKeyPair.java`
- `src/main/java/fm/mrc/safecloud/crypto/ecc/KeyStorage.java`

### Key Methods:
```java
public class ECCKeyManager {
    public KeyPair generateKeyPair() throws CryptoException;
    public byte[] serializePublicKey(PublicKey publicKey);
    public PublicKey deserializePublicKey(byte[] keyBytes);
    public byte[] serializePrivateKey(PrivateKey privateKey);
    public PrivateKey deserializePrivateKey(byte[] keyBytes);
    public void storeKeyPair(String userId, KeyPair keyPair) throws CryptoException;
    public KeyPair retrieveKeyPair(String userId) throws CryptoException;
}
```

---

## Task 3: Hybrid Encryption (AES + ECC)

### Subtasks:
- [ ] Implement AES key encryption using ECC public key:
  - Generate random AES session key
  - Encrypt AES key with ECC public key
  - Use ECIES (Elliptic Curve Integrated Encryption Scheme) or ECDH
- [ ] Implement AES key decryption using ECC private key:
  - Decrypt encrypted AES key
  - Return plain AES key for file decryption
- [ ] Ensure secure key exchange protocol
- [ ] Handle key wrapping/unwrapping

### Files to Create:
- `src/main/java/fm/mrc/safecloud/crypto/hybrid/HybridEncryptionService.java`
- `src/main/java/fm/mrc/safecloud/crypto/hybrid/KeyExchangeService.java`

### Key Methods:
```java
public class HybridEncryptionService {
    // Encrypt file with hybrid approach
    public HybridEncryptedFile encryptFile(File file, PublicKey recipientPublicKey) throws CryptoException;
    
    // Decrypt file with hybrid approach
    public File decryptFile(HybridEncryptedFile encryptedFile, PrivateKey recipientPrivateKey) throws CryptoException;
    
    // Encrypt AES key with ECC
    public byte[] encryptAESKeyWithECC(byte[] aesKey, PublicKey eccPublicKey) throws CryptoException;
    
    // Decrypt AES key with ECC
    public byte[] decryptAESKeyWithECC(byte[] encryptedAESKey, PrivateKey eccPrivateKey) throws CryptoException;
}
```

### Data Structure:
```java
public class HybridEncryptedFile {
    private byte[] encryptedFileData;      // File encrypted with AES
    private byte[] encryptedAESKey;        // AES key encrypted with ECC
    private byte[] iv;                     // IV for AES encryption
    private String originalFileName;
    // getters/setters
}
```

---

## Task 4: Key Generation Utilities

### Subtasks:
- [ ] Implement secure random number generation
- [ ] Implement AES key generation (256-bit)
- [ ] Implement IV generation
- [ ] Add entropy validation
- [ ] Ensure cryptographically secure randomness

### Files to Create:
- `src/main/java/fm/mrc/safecloud/crypto/utils/SecureRandomGenerator.java`
- `src/main/java/fm/mrc/safecloud/crypto/utils/KeyGenerator.java`

### Key Methods:
```java
public class KeyGenerator {
    public static byte[] generateAESKey(); // 256-bit key
    public static byte[] generateIV(int size); // Typically 12-16 bytes
    public static KeyPair generateECCKeyPair();
}
```

---

## Task 5: Encryption Service Interface (for Member 3)

### Subtasks:
- [ ] Create high-level interface that Member 3 will use
- [ ] Hide complexity of hybrid encryption
- [ ] Provide simple encrypt/decrypt methods
- [ ] Document API usage
- [ ] Add comprehensive error handling

### Files to Create:
- `src/main/java/fm/mrc/safecloud/crypto/IEncryptionService.java`
- `src/main/java/fm/mrc/safecloud/crypto/IKeyManagementService.java`

### Interface:
```java
public interface IEncryptionService {
    // Encrypt file - returns encrypted file with encrypted key
    EncryptedFile encryptFile(File file, byte[] aesKey) throws CryptoException;
    
    // Decrypt file - requires decrypted AES key
    File decryptFile(EncryptedFile encryptedFile, byte[] aesKey) throws CryptoException;
    
    // Generate new AES key
    byte[] generateAESKey();
}

public interface IKeyManagementService {
    // Generate ECC key pair for user
    KeyPair generateECCKeyPair() throws CryptoException;
    
    // Encrypt AES key with user's ECC public key
    byte[] encryptAESKeyWithECC(byte[] aesKey, PublicKey eccPublicKey) throws CryptoException;
    
    // Decrypt AES key with user's ECC private key
    byte[] decryptAESKeyWithECC(byte[] encryptedAESKey, PrivateKey eccPrivateKey) throws CryptoException;
    
    // Store user's key pair (private key should be encrypted)
    void storeUserKeys(String userId, KeyPair keyPair) throws CryptoException;
    
    // Retrieve user's key pair
    KeyPair getUserKeys(String userId) throws CryptoException;
}
```

---

## Task 6: Security Best Practices Implementation

### Subtasks:
- [ ] Never store plaintext keys
- [ ] Use secure random number generators
- [ ] Implement constant-time operations where needed
- [ ] Clear sensitive data from memory after use
- [ ] Validate all inputs
- [ ] Handle cryptographic exceptions properly
- [ ] Implement key derivation if needed (PBKDF2)

### Security Checklist:
- [ ] Keys are never logged or exposed
- [ ] Private keys are encrypted at rest
- [ ] Use approved cryptographic algorithms only
- [ ] IVs are unique and random
- [ ] Proper error messages (don't leak information)

---

## Task 7: Performance Optimization

### Subtasks:
- [ ] Implement streaming encryption for large files
- [ ] Optimize memory usage
- [ ] Add parallel processing where possible
- [ ] Benchmark encryption/decryption speeds
- [ ] Optimize key operations

### Files to Create:
- `src/main/java/fm/mrc/safecloud/crypto/utils/StreamingEncryption.java`
- `src/test/java/fm/mrc/safecloud/crypto/PerformanceBenchmark.java`

---

## Task 8: Testing

### Subtasks:
- [ ] Unit tests for AES encryption/decryption
- [ ] Unit tests for ECC key operations
- [ ] Unit tests for hybrid encryption
- [ ] Test with various file sizes (small, medium, large)
- [ ] Test with different file types
- [ ] Test error handling (corrupted data, invalid keys)
- [ ] Test key generation randomness
- [ ] Integration tests with sample files

### Files to Create:
- `src/test/java/fm/mrc/safecloud/crypto/aes/AESEncryptionServiceTest.java`
- `src/test/java/fm/mrc/safecloud/crypto/ecc/ECCKeyManagerTest.java`
- `src/test/java/fm/mrc/safecloud/crypto/hybrid/HybridEncryptionServiceTest.java`
- `src/test/java/fm/mrc/safecloud/crypto/KeyGeneratorTest.java`

### Test Cases:
- Encrypt and decrypt small text file
- Encrypt and decrypt large binary file (10MB+)
- Encrypt and decrypt image file
- Test key generation uniqueness
- Test that decryption fails with wrong key
- Test that decryption fails with corrupted data
- Performance test: encrypt 100MB file

---

## Dependencies to Add

Add these to `app/build.gradle.kts`:
```kotlin
dependencies {
    // Bouncy Castle for ECC support
    implementation("org.bouncycastle:bcprov-jdk15on:1.70")
    implementation("org.bouncycastle:bcpkix-jdk15on:1.70")
    
    // Java Cryptography Extension (usually included in JDK)
    // But may need to enable unlimited strength policy
    
    // For testing
    testImplementation("junit:junit:4.13.2")
}
```

### Note on JCE Unlimited Strength:
You may need to install Java Cryptography Extension (JCE) Unlimited Strength Jurisdiction Policy Files for AES-256. This is usually available from Oracle or OpenJDK.

---

## Deliverables Checklist

- [ ] AESEncryptionService (AES-256 with GCM/CBC)
- [ ] ECCKeyManager (key generation and management)
- [ ] HybridEncryptionService (AES + ECC integration)
- [ ] IEncryptionService interface
- [ ] IKeyManagementService interface
- [ ] Secure key generation utilities
- [ ] Unit tests (minimum 80% coverage)
- [ ] Performance benchmarks
- [ ] Documentation (JavaDoc comments)
- [ ] Security audit checklist

---

## Integration Points

### Consume from Member 1:
- User authentication (if needed for key storage validation)

### Provide to Member 3:
- `IEncryptionService` interface
- `IKeyManagementService` interface
- `EncryptedFile` data model
- Error handling documentation

---

## Important Notes

1. **Security First**: Never compromise on security for performance
2. **Key Storage**: Private keys must be encrypted before storage
3. **Randomness**: Always use `SecureRandom` for cryptographic operations
4. **Error Handling**: Don't expose sensitive information in error messages
5. **Testing**: Test edge cases (empty files, very large files, corrupted data)

---

## Estimated Time: 3-4 weeks

Good luck! 🔐

