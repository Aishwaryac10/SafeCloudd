package fm.mrc.safecloud.crypto;

import java.security.KeyPair;

/**
 * Key Management Service Interface
 * 
 * Provided by: Member 2 (Cryptography Core)
 * Consumed by: Member 3 (UI & Cloud Integration)
 * 
 * This interface defines the contract for ECC key management operations
 * that Member 3 will use for secure key exchange.
 */
public interface IKeyManagementService {
    
    /**
     * Generate a new ECC key pair for a user
     * 
     * @return A new ECC key pair (public and private keys)
     * @throws CryptoException if key generation fails
     */
    KeyPair generateECCKeyPair() throws CryptoException;
    
    /**
     * Encrypt an AES key using an ECC public key
     * 
     * @param aesKey The AES key to encrypt
     * @param eccPublicKey The ECC public key to use for encryption
     * @return Encrypted AES key as byte array
     * @throws CryptoException if encryption fails
     */
    byte[] encryptAESKeyWithECC(byte[] aesKey, java.security.PublicKey eccPublicKey) throws CryptoException;
    
    /**
     * Decrypt an encrypted AES key using an ECC private key
     * 
     * @param encryptedAESKey The encrypted AES key
     * @param eccPrivateKey The ECC private key to use for decryption
     * @return Decrypted AES key as byte array
     * @throws CryptoException if decryption fails
     */
    byte[] decryptAESKeyWithECC(byte[] encryptedAESKey, java.security.PrivateKey eccPrivateKey) throws CryptoException;
    
    /**
     * Store a user's ECC key pair securely
     * Note: Private key should be encrypted before storage
     * 
     * @param userId The user ID
     * @param keyPair The key pair to store
     * @throws CryptoException if storage fails
     */
    void storeUserKeys(String userId, KeyPair keyPair) throws CryptoException;
    
    /**
     * Retrieve a user's ECC key pair
     * 
     * @param userId The user ID
     * @return The user's key pair, or null if not found
     * @throws CryptoException if retrieval fails
     */
    KeyPair getUserKeys(String userId) throws CryptoException;
}

