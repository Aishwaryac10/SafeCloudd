package fm.mrc.safecloud.models;

/**
 * EncryptedFile model - Shared across modules
 * Defined by Member 2, used by Member 3
 * 
 * Represents an encrypted file with its encrypted key.
 */
public class EncryptedFile {
    private byte[] encryptedData;      // File encrypted with AES
    private byte[] encryptedAESKey;    // AES key encrypted with ECC public key
    private byte[] iv;                 // Initialization Vector for AES
    private byte[] tag;                // Authentication tag (if using GCM mode)
    private String originalFileName;
    private String fileId;
    private long uploadTimestamp;
    
    // Constructors
    public EncryptedFile() {
    }
    
    public EncryptedFile(byte[] encryptedData, byte[] encryptedAESKey, byte[] iv) {
        this.encryptedData = encryptedData;
        this.encryptedAESKey = encryptedAESKey;
        this.iv = iv;
        this.uploadTimestamp = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public byte[] getEncryptedData() {
        return encryptedData;
    }
    
    public void setEncryptedData(byte[] encryptedData) {
        this.encryptedData = encryptedData;
    }
    
    public byte[] getEncryptedAESKey() {
        return encryptedAESKey;
    }
    
    public void setEncryptedAESKey(byte[] encryptedAESKey) {
        this.encryptedAESKey = encryptedAESKey;
    }
    
    public byte[] getIv() {
        return iv;
    }
    
    public void setIv(byte[] iv) {
        this.iv = iv;
    }
    
    public byte[] getTag() {
        return tag;
    }
    
    public void setTag(byte[] tag) {
        this.tag = tag;
    }
    
    public String getOriginalFileName() {
        return originalFileName;
    }
    
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    
    public String getFileId() {
        return fileId;
    }
    
    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
    
    public long getUploadTimestamp() {
        return uploadTimestamp;
    }
    
    public void setUploadTimestamp(long uploadTimestamp) {
        this.uploadTimestamp = uploadTimestamp;
    }
    
    /**
     * Get the total size of encrypted data
     */
    public long getTotalSize() {
        long size = 0;
        if (encryptedData != null) size += encryptedData.length;
        if (encryptedAESKey != null) size += encryptedAESKey.length;
        if (iv != null) size += iv.length;
        if (tag != null) size += tag.length;
        return size;
    }
}

