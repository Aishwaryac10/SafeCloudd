package com.safecloud.app.crypto;

import com.safecloud.app.utils.Constants;

import java.security.SecureRandom;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * AES-256-GCM file encryption/decryption. No hardcoded keys.
 */
public class EncryptionService implements IEncryptionService {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final SecureRandom RNG = new SecureRandom();

    @Override
    public EncryptedFile encrypt(byte[] plaintext, byte[] aesKey, String originalFileName) throws CryptoException {
        try {
            byte[] iv = new byte[Constants.GCM_IV_LENGTH];
            RNG.nextBytes(iv);

            SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
            Cipher c = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(Constants.GCM_TAG_LENGTH, iv);
            c.init(Cipher.ENCRYPT_MODE, keySpec, spec);
            byte[] ciphertext = c.doFinal(plaintext);

            EncryptedFile ef = new EncryptedFile();
            ef.setIv(iv);
            ef.setEncryptedData(ciphertext);
            ef.setOriginalFileName(originalFileName);
            ef.setUploadTimestamp(System.currentTimeMillis());
            return ef;
        } catch (Exception e) {
            throw new CryptoException("Encryption failed", e);
        }
    }

    @Override
    public byte[] decrypt(EncryptedFile encrypted, byte[] aesKey) throws CryptoException {
        try {
            byte[] iv = encrypted.getIv();
            byte[] ct = encrypted.getEncryptedData();
            if (iv == null || ct == null) throw new CryptoException("Missing IV or ciphertext");

            SecretKeySpec keySpec = new SecretKeySpec(aesKey, "AES");
            Cipher c = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(Constants.GCM_TAG_LENGTH, iv);
            c.init(Cipher.DECRYPT_MODE, keySpec, spec);
            return c.doFinal(ct);
        } catch (Exception e) {
            throw new CryptoException("Decryption failed", e);
        }
    }

    @Override
    public byte[] generateAESKey() {
        byte[] key = new byte[Constants.AES_KEY_SIZE];
        RNG.nextBytes(key);
        return key;
    }
}
