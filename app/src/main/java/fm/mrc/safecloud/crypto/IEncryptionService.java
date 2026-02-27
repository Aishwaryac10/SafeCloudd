package fm.mrc.safecloud.crypto;

import fm.mrc.safecloud.models.EncryptedFile;
import java.io.File;

/**
 * Encryption Service Interface
 * 
 * Provided by: Member 2 (Cryptography Core)
 * Consumed by: Member 3 (UI & Cloud Integration)
 * 
 * This interface defines the contract for file encryption and decryption
 * operations that Member 3 will use for securing user files.
 */
public interface IEncryptionService {
    
    /**
     * Encrypt a file using AES encryption
     * 
     * @param file The file to encrypt
     * @param aesKey The AES key to use for encryption (256-bit)
     * @return EncryptedFile containing encrypted data and metadata
     * @throws CryptoException if encryption fails
     */
    EncryptedFile encryptFile(File file, byte[] aesKey) throws CryptoException;
    
    /**
     * Decrypt an encrypted file
     * 
     * @param encryptedFile The encrypted file data
     * @param aesKey The AES key to use for decryption
     * @return Decrypted file as a File object
     * @throws CryptoException if decryption fails (wrong key, corrupted data, etc.)
     */
    File decryptFile(EncryptedFile encryptedFile, byte[] aesKey) throws CryptoException;
    
    /**
     * Generate a new AES key (256-bit)
     * 
     * @return A randomly generated AES key
     */
    byte[] generateAESKey();
}

