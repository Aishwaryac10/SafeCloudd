package com.safecloud.app.crypto;

import java.security.KeyPair;
import java.security.PublicKey;

/**
 * ECC key management. Uses Android Keystore for private key.
 * Encrypts/decrypts AES keys with ECC (hybrid).
 */
public interface IKeyManagementService {

    /**
     * Ensure ECC key pair exists for user (create if not). Store private key in Keystore.
     */
    void ensureKeyPairForUser(String userId) throws CryptoException;

    /**
     * Get public key for user. Used to encrypt AES key before upload.
     */
    PublicKey getPublicKey(String userId) throws CryptoException;

    /**
     * Encrypt AES key with user's ECC public key. Returns bytes to store in metadata.
     */
    byte[] encryptAESKey(byte[] aesKey, String userId) throws CryptoException;

    /**
     * Decrypt AES key using user's ECC private key from Keystore.
     */
    byte[] decryptAESKey(byte[] encryptedAESKey, String userId) throws CryptoException;
}
