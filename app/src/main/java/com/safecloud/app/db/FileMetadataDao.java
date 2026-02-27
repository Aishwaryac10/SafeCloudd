package com.safecloud.app.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.safecloud.app.models.FileMetadata;

import java.util.List;

/**
 * Room DAO for file metadata local cache.
 */
@Dao
public interface FileMetadataDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(FileMetadata m);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<FileMetadata> list);

    @Query("SELECT * FROM file_metadata WHERE ownerUserId = :userId ORDER BY uploadTimestamp DESC")
    List<FileMetadata> getByUserId(String userId);

    @Query("SELECT * FROM file_metadata WHERE fileId = :fileId LIMIT 1")
    FileMetadata getByFileId(String fileId);

    @Query("DELETE FROM file_metadata WHERE fileId = :fileId")
    void delete(String fileId);

    @Query("SELECT COALESCE(SUM(fileSize), 0) FROM file_metadata WHERE ownerUserId = :userId")
    long totalSizeByUser(String userId);

    @Query("SELECT COUNT(*) FROM file_metadata WHERE ownerUserId = :userId")
    int countByUser(String userId);
}
