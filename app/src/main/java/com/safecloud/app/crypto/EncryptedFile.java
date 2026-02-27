package com.safecloud.app.crypto;

/**
 * In-memory representation of an encrypted file.
 * encryptedData = AES-256-GCM ciphertext; encryptedAESKey = AES key wrapped with ECC.
 */
public class EncryptedFile {
    private byte[] encryptedData;
    private byte[] encryptedAESKey;
    private byte[] iv;
    private String originalFileName;
    private String fileId;
    private long uploadTimestamp;

    public EncryptedFile() {}

    public EncryptedFile(byte[] encryptedData, byte[] encryptedAESKey, byte[] iv) {
        this.encryptedData = encryptedData;
        this.encryptedAESKey = encryptedAESKey;
        this.iv = iv;
        this.uploadTimestamp = System.currentTimeMillis();
    }

    public byte[] getEncryptedData() { return encryptedData; }
    public void setEncryptedData(byte[] encryptedData) { this.encryptedData = encryptedData; }
    public byte[] getEncryptedAESKey() { return encryptedAESKey; }
    public void setEncryptedAESKey(byte[] encryptedAESKey) { this.encryptedAESKey = encryptedAESKey; }
    public byte[] getIv() { return iv; }
    public void setIv(byte[] iv) { this.iv = iv; }
    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }
    public String getFileId() { return fileId; }
    public void setFileId(String fileId) { this.fileId = fileId; }
    public long getUploadTimestamp() { return uploadTimestamp; }
    public void setUploadTimestamp(long uploadTimestamp) { this.uploadTimestamp = uploadTimestamp; }
}
