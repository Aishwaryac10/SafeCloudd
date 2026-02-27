package com.safecloud.app.crypto;

/**
 * Thrown when encryption/decryption or key operations fail.
 */
public class CryptoException extends Exception {
    public CryptoException(String message) { super(message); }
    public CryptoException(String message, Throwable cause) { super(message, cause); }
    public CryptoException(Throwable cause) { super(cause); }
}
