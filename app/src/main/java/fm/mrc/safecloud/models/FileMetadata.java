package fm.mrc.safecloud.models;

/**
 * FileMetadata model - Shared across modules
 * Defined by Member 3, stored by Member 1
 * 
 * Represents metadata about an uploaded file.
 */
public class FileMetadata {
    private String fileId;
    private String userId;
    private String fileName;
    private String originalFileName;
    private long fileSize;
    private java.util.Date uploadDate;
    private String encryptedKeyReference;  // Reference to encrypted AES key
    private String cloudStoragePath;        // Path in cloud storage
    private String fileType;                // MIME type or extension
    
    // Constructors
    public FileMetadata() {
    }
    
    public FileMetadata(String fileId, String userId, String fileName) {
        this.fileId = fileId;
        this.userId = userId;
        this.fileName = fileName;
        this.uploadDate = new java.util.Date();
    }
    
    // Getters and Setters
    public String getFileId() {
        return fileId;
    }
    
    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public String getOriginalFileName() {
        return originalFileName;
    }
    
    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }
    
    public long getFileSize() {
        return fileSize;
    }
    
    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }
    
    public java.util.Date getUploadDate() {
        return uploadDate;
    }
    
    public void setUploadDate(java.util.Date uploadDate) {
        this.uploadDate = uploadDate;
    }
    
    public String getEncryptedKeyReference() {
        return encryptedKeyReference;
    }
    
    public void setEncryptedKeyReference(String encryptedKeyReference) {
        this.encryptedKeyReference = encryptedKeyReference;
    }
    
    public String getCloudStoragePath() {
        return cloudStoragePath;
    }
    
    public void setCloudStoragePath(String cloudStoragePath) {
        this.cloudStoragePath = cloudStoragePath;
    }
    
    public String getFileType() {
        return fileType;
    }
    
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    
    @Override
    public String toString() {
        return "FileMetadata{" +
                "fileId='" + fileId + '\'' +
                ", userId='" + userId + '\'' +
                ", fileName='" + fileName + '\'' +
                ", fileSize=" + fileSize +
                ", uploadDate=" + uploadDate +
                '}';
    }
}

