package com.safecloud.app.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.safecloud.app.models.FileMetadata;

/**
 * Room database for local file metadata cache and upload history.
 */
@Database(entities = { FileMetadata.class }, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract FileMetadataDao fileMetadataDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    try {
                        INSTANCE = Room.databaseBuilder(
                                context.getApplicationContext(),
                                AppDatabase.class,
                                "safecloud_db"
                        ).fallbackToDestructiveMigration() // Allow schema changes
                         .build();
                    } catch (Exception e) {
                        android.util.Log.e("AppDatabase", "Failed to create database: " + e.getMessage(), e);
                        throw e;
                    }
                }
            }
        }
        return INSTANCE;
    }
}
