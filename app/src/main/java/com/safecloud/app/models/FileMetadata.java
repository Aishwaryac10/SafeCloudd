package com.safecloud.app.models;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * File metadata model. Stored in Firestore and cached locally in Room.
 * Firestore fields: fileId, originalFileName, encryptedFilePath, fileSize,
 * uploadTimestamp, ownerUserId, encryptionVersion.
 */
@Entity(tableName = "file_metadata")
public class FileMetadata {

    @PrimaryKey
    @NonNull
    private String fileId;
    private String originalFileName;
    private String encryptedFilePath;  // e.g. safecloud/userId/fileId.enc
    private long fileSize;
    private long uploadTimestamp;
    private String ownerUserId;
    private int encryptionVersion;

    public FileMetadata() {}

    @Ignore
    public FileMetadata(@NonNull String fileId, String originalFileName, String encryptedFilePath,
                        long fileSize, long uploadTimestamp, String ownerUserId, int encryptionVersion) {
        this.fileId = fileId;
        this.originalFileName = originalFileName;
        this.encryptedFilePath = encryptedFilePath;
        this.fileSize = fileSize;
        this.uploadTimestamp = uploadTimestamp;
        this.ownerUserId = ownerUserId;
        this.encryptionVersion = encryptionVersion;
    }

    @NonNull
    public String getFileId() { return fileId; }
    public void setFileId(@NonNull String fileId) { this.fileId = fileId; }
    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String originalFileName) { this.originalFileName = originalFileName; }
    public String getEncryptedFilePath() { return encryptedFilePath; }
    public void setEncryptedFilePath(String encryptedFilePath) { this.encryptedFilePath = encryptedFilePath; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }
    public long getUploadTimestamp() { return uploadTimestamp; }
    public void setUploadTimestamp(long uploadTimestamp) { this.uploadTimestamp = uploadTimestamp; }
    public String getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(String ownerUserId) { this.ownerUserId = ownerUserId; }
    public int getEncryptionVersion() { return encryptionVersion; }
    public void setEncryptionVersion(int encryptionVersion) { this.encryptionVersion = encryptionVersion; }
}
