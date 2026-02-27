package com.safecloud.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.safecloud.app.R;
import com.safecloud.app.auth.SimpleAuthManager;
import com.safecloud.app.storage.R2StorageManager;
import com.safecloud.app.db.AppDatabase;
import com.safecloud.app.models.FileMetadata;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * File list screen. Fetches from local database (synced with R2), shows RecyclerView.
 * Download and file-details bottom sheet.
 */
public class FileListActivity extends AppCompatActivity {

    private FileListAdapter adapter;
    private TextView emptyText;
    private R2StorageManager cloud;
    private com.safecloud.app.auth.User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            // CRITICAL: Check authentication BEFORE loading layout
            SimpleAuthManager authManager = new SimpleAuthManager(this);
            if (authManager == null || !authManager.isLoggedIn()) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            user = authManager.getCurrentUser();
            if (user == null) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            setContentView(R.layout.activity_file_list);

            cloud = new R2StorageManager(this);

            RecyclerView recycler = findViewById(R.id.recycler);
            if (recycler != null) {
                recycler.setLayoutManager(new LinearLayoutManager(this));
                adapter = new FileListAdapter();
                recycler.setAdapter(adapter);
            } else {
                adapter = new FileListAdapter();
            }

            emptyText = findViewById(R.id.emptyText);

            if (adapter != null) {
                adapter.setOnItemClickListener(this::showBottomSheet);
                adapter.setOnMoreClickListener(this::showBottomSheet);
            }

            // FAB Upload
            View fabUpload = findViewById(R.id.fabUpload);
            if (fabUpload != null) {
                fabUpload.setClickable(true);
                fabUpload.setFocusable(true);
                fabUpload.setOnClickListener(v -> {
                    android.util.Log.d("FileListActivity", "FAB Upload clicked");
                    try {
                        openFilePicker();
                    } catch (Exception e) {
                        android.util.Log.e("FileListActivity", "Error in FAB click: " + e.getMessage(), e);
                        Toast.makeText(FileListActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
                android.util.Log.d("FileListActivity", "FAB Upload listener set successfully");
            } else {
                android.util.Log.e("FileListActivity", "CRITICAL: FAB Upload button not found");
            }

            // Navigation
            View navStorage = findViewById(R.id.navStorage);
            if (navStorage != null) {
                navStorage.setClickable(true);
                navStorage.setFocusable(true);
                navStorage.setOnClickListener(v -> {
                    android.util.Log.d("FileListActivity", "Nav Storage clicked - navigating to HomeActivity");
                    try {
                        startActivity(new Intent(this, HomeActivity.class));
                        finish();
                    } catch (Exception e) {
                        android.util.Log.e("FileListActivity", "Error navigating: " + e.getMessage(), e);
                        Toast.makeText(FileListActivity.this, "Navigation error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
                android.util.Log.d("FileListActivity", "NavStorage listener set successfully");
            } else {
                android.util.Log.e("FileListActivity", "CRITICAL: Nav Storage button not found");
            }

            View navClock = findViewById(R.id.navClock);
            if (navClock != null) {
                navClock.setClickable(true);
                navClock.setFocusable(true);
                navClock.setOnClickListener(v -> {
                    android.util.Log.d("FileListActivity", "Nav Clock clicked - already on file list");
                    try {
                        // Already on file list / clock view - refresh
                        loadFiles();
                    } catch (Exception e) {
                        android.util.Log.e("FileListActivity", "Error refreshing files: " + e.getMessage(), e);
                    }
                });
                android.util.Log.d("FileListActivity", "NavClock listener set successfully");
            } else {
                android.util.Log.e("FileListActivity", "CRITICAL: Nav Clock button not found");
            }

            // Menu button - show logout option
            View menuButton = findViewById(R.id.menuButton);
            if (menuButton != null) {
                menuButton.setClickable(true);
                menuButton.setFocusable(true);
                menuButton.setOnClickListener(v -> {
                    android.util.Log.d("FileListActivity", "Menu button clicked");
                    try {
                        showLogoutDialog();
                    } catch (Exception e) {
                        android.util.Log.e("FileListActivity", "Error showing logout dialog: " + e.getMessage(), e);
                    }
                });
                android.util.Log.d("FileListActivity", "Menu button listener set successfully");
            } else {
                android.util.Log.e("FileListActivity", "CRITICAL: Menu button not found");
            }
            
            android.util.Log.d("FileListActivity", "=== ALL BUTTON LISTENERS SETUP COMPLETE ===");

            loadFiles();
        } catch (Exception e) {
            android.util.Log.e("FileListActivity", "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "App error. Please restart.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void showLogoutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    new SimpleAuthManager(this).logout();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openFilePicker() {
        try {
            android.util.Log.d("FileListActivity", "Opening file picker...");
            Intent i = new Intent(Intent.ACTION_GET_CONTENT);
            i.setType("*/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(i, getString(R.string.select_file)), 100);
        } catch (Exception e) {
            android.util.Log.e("FileListActivity", "Error opening file picker: " + e.getMessage(), e);
            Toast.makeText(this, "Cannot open file picker: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadFiles() {
        if (cloud == null || user == null) {
            if (adapter != null) {
                adapter.setItems(new ArrayList<>());
            }
            if (emptyText != null) {
                emptyText.setVisibility(View.VISIBLE);
            }
            return;
        }
        
        try {
            cloud.fetchFileList(user.getUserId(), new R2StorageManager.ICloudCallback<List<FileMetadata>>() {
            @Override
            public void onSuccess(List<FileMetadata> result) {
                runOnUiThread(() -> {
                    adapter.setItems(result);
                    emptyText.setVisibility(result.isEmpty() ? View.VISIBLE : View.GONE);
                });
            }

            @Override
            public void onError(String message) {
                // CRITICAL FIX: Room database operations must run on background thread
                new Thread(() -> {
                    try {
                        List<FileMetadata> cached = AppDatabase.getInstance(FileListActivity.this)
                                .fileMetadataDao().getByUserId(user.getUserId());
                        // Update UI on main thread
                        runOnUiThread(() -> {
                            adapter.setItems(cached);
                            emptyText.setVisibility(cached.isEmpty() ? View.VISIBLE : View.GONE);
                            Toast.makeText(FileListActivity.this, "Sync failed: " + message, Toast.LENGTH_SHORT).show();
                        });
                    } catch (Exception e) {
                        android.util.Log.e("FileListActivity", "Error loading cached files: " + e.getMessage(), e);
                        runOnUiThread(() -> {
                            adapter.setItems(new ArrayList<>());
                            emptyText.setVisibility(View.VISIBLE);
                            Toast.makeText(FileListActivity.this, "Sync failed: " + message, Toast.LENGTH_SHORT).show();
                        });
                    }
                }).start();
            }
        });
        } catch (Exception e) {
            android.util.Log.e("FileListActivity", "Error loading files: " + e.getMessage(), e);
            if (adapter != null) {
                adapter.setItems(new ArrayList<>());
            }
            if (emptyText != null) {
                emptyText.setVisibility(View.VISIBLE);
            }
        }
    }

    private void showBottomSheet(FileMetadata m) {
        try {
            if (m == null) {
                android.util.Log.w("FileListActivity", "showBottomSheet called with null FileMetadata");
                Toast.makeText(this, "File information unavailable", Toast.LENGTH_SHORT).show();
                return;
            }
            
            android.util.Log.d("FileListActivity", "Showing bottom sheet for file: " + m.getOriginalFileName());
            
            View sheetView = getLayoutInflater().inflate(R.layout.bottom_sheet_file_details, null);
            BottomSheetDialog dialog = new BottomSheetDialog(this);
            dialog.setContentView(sheetView);

            TextView name = sheetView.findViewById(R.id.sheetFileName);
            TextView size = sheetView.findViewById(R.id.sheetFileSize);
            if (name != null) {
                name.setText(m.getOriginalFileName() != null ? m.getOriginalFileName() : "Unknown file");
            }
            if (size != null) {
                size.setText(formatBytes(m.getFileSize()));
            }

            View btnDownload = sheetView.findViewById(R.id.btnDownload);
            if (btnDownload != null) {
                btnDownload.setOnClickListener(v -> {
                    android.util.Log.d("FileListActivity", "Download button clicked for: " + m.getOriginalFileName());
                    dialog.dismiss();
                    downloadFile(m);
                });
            } else {
                android.util.Log.w("FileListActivity", "Download button not found in bottom sheet");
            }
            
            View btnDelete = sheetView.findViewById(R.id.btnDelete);
            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> {
                    android.util.Log.d("FileListActivity", "Delete button clicked for: " + m.getOriginalFileName());
                    dialog.dismiss();
                    deleteFile(m);
                });
            } else {
                android.util.Log.w("FileListActivity", "Delete button not found in bottom sheet");
            }
            
            dialog.show();
        } catch (Exception e) {
            android.util.Log.e("FileListActivity", "Error showing bottom sheet: " + e.getMessage(), e);
            Toast.makeText(this, "Error displaying file options: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void deleteFile(FileMetadata m) {
        if (cloud == null) {
            Toast.makeText(this, "Storage service unavailable", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Show confirmation dialog
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete File")
                .setMessage("Are you sure you want to delete \"" + m.getOriginalFileName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    Toast.makeText(this, "Deleting...", Toast.LENGTH_SHORT).show();
                    
                    cloud.deleteFile(m, new R2StorageManager.ICloudCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            runOnUiThread(() -> {
                                loadFiles();
                                Toast.makeText(FileListActivity.this, "File deleted", Toast.LENGTH_SHORT).show();
                            });
                        }

                        @Override
                        public void onError(String message) {
                            runOnUiThread(() -> {
                                Toast.makeText(FileListActivity.this, "Delete failed: " + message, 
                                        Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void downloadFile(FileMetadata m) {
        if (m == null || cloud == null) {
            android.util.Log.e("FileListActivity", "Cannot download: m=" + (m == null ? "null" : m.getOriginalFileName()) + ", cloud=" + (cloud == null ? "null" : "OK"));
            Toast.makeText(this, "Cannot download file", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            android.util.Log.d("FileListActivity", "Starting download for: " + m.getOriginalFileName());
            Toast.makeText(this, "Downloading…", Toast.LENGTH_SHORT).show();
            cloud.downloadFile(m, new R2StorageManager.ICloudCallback<byte[]>() {
            @Override
            public void onSuccess(byte[] data) {
                android.util.Log.d("FileListActivity", "Download successful, saving file...");
                runOnUiThread(() -> {
                    try {
                        File dir = new File(getExternalFilesDir(null), "SafeCloud");
                        if (!dir.exists()) {
                            boolean created = dir.mkdirs();
                            android.util.Log.d("FileListActivity", "Created SafeCloud directory: " + created);
                        }
                        File out = new File(dir, m.getOriginalFileName() != null ? m.getOriginalFileName() : "download.bin");
                        try (FileOutputStream fos = new FileOutputStream(out)) {
                            fos.write(data);
                        }
                        android.util.Log.d("FileListActivity", "File saved to: " + out.getAbsolutePath());
                        Toast.makeText(FileListActivity.this, "Saved to SafeCloud folder: " + out.getName(), Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        android.util.Log.e("FileListActivity", "Save failed: " + e.getMessage(), e);
                        Toast.makeText(FileListActivity.this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
            }

            @Override
            public void onError(String message) {
                android.util.Log.e("FileListActivity", "Download error: " + message);
                runOnUiThread(() -> Toast.makeText(FileListActivity.this, "Download failed: " + message, Toast.LENGTH_LONG).show());
            }
        });
        } catch (Exception e) {
            android.util.Log.e("FileListActivity", "Error downloading file: " + e.getMessage(), e);
            Toast.makeText(this, "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return (bytes / (1024 * 1024)) + " MB";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Intent i = new Intent(this, UploadActivity.class);
            i.setData(data.getData());
            startActivityForResult(i, 200);
        } else if (requestCode == 200 && resultCode == RESULT_OK) {
            // File was uploaded, refresh file list
            loadFiles();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFiles();
    }
}
