package com.safecloud.app.crypto;

/**
 * File encryption/decryption interface. AES-256 for content.
 */
public interface IEncryptionService {

    /**
     * Encrypt plaintext bytes. Returns EncryptedFile (iv + ciphertext).
     * Caller wraps AES key via IKeyManagementService.
     */
    EncryptedFile encrypt(byte[] plaintext, byte[] aesKey, String originalFileName) throws CryptoException;

    /**
     * Decrypt EncryptedFile using AES key. Returns plaintext.
     */
    byte[] decrypt(EncryptedFile encrypted, byte[] aesKey) throws CryptoException;

    /**
     * Generate a new 256-bit AES key.
     */
    byte[] generateAESKey();
}
