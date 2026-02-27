package fm.mrc.safecloud.crypto;

/**
 * Custom exception for cryptographic operations
 * 
 * Thrown by Member 2's cryptographic services when operations fail.
 */
public class CryptoException extends Exception {
    
    public CryptoException(String message) {
        super(message);
    }
    
    public CryptoException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public CryptoException(Throwable cause) {
        super(cause);
    }
}

