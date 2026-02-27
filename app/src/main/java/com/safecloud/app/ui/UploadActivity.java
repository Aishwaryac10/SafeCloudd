package com.safecloud.app.ui;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.safecloud.app.R;
import com.safecloud.app.auth.SimpleAuthManager;
import com.safecloud.app.storage.R2StorageManager;
import com.safecloud.app.utils.FileUtils;

import android.content.Intent;

/**
 * Upload progress screen. Encrypts file and uploads to Cloudflare R2.
 */
public class UploadActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView percentText;
    private TextView fileNameText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_upload);

            // Check authentication
            SimpleAuthManager auth = new SimpleAuthManager(this);
            if (auth == null || !auth.isLoggedIn() || auth.getCurrentUser() == null) {
                Toast.makeText(this, "Please login first", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, LoginActivity.class));
                finish();
                return;
            }

            MaterialToolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                setSupportActionBar(toolbar);
                toolbar.setNavigationOnClickListener(v -> finish());
            }

            progressBar = findViewById(R.id.uploadProgress);
            percentText = findViewById(R.id.uploadPercent);
            fileNameText = findViewById(R.id.uploadFileName);

            Uri uri = getIntent().getData();
            if (uri == null) {
                Toast.makeText(this, "No file selected", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            String fileName = FileUtils.getDisplayName(this, uri);
            if (fileNameText != null) {
                fileNameText.setText(fileName);
            }

            R2StorageManager cloud = new R2StorageManager(this);
            if (cloud == null) {
                Toast.makeText(this, "Cloud service unavailable", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            
            cloud.uploadFile(uri, fileName,
                    percent -> runOnUiThread(() -> {
                        if (progressBar != null) {
                            progressBar.setProgress(percent);
                        }
                        if (percentText != null) {
                            percentText.setText(percent + "%");
                        }
                    }),
                new R2StorageManager.ICloudCallback<com.safecloud.app.models.FileMetadata>() {
                    @Override
                    public void onSuccess(com.safecloud.app.models.FileMetadata meta) {
                        runOnUiThread(() -> {
                            Toast.makeText(UploadActivity.this, "Upload complete", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            // Notify that files were updated
                            Intent resultIntent = new Intent();
                            resultIntent.putExtra("fileUploaded", true);
                            setResult(RESULT_OK, resultIntent);
                            finish();
                        });
                    }

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> {
                            android.util.Log.e("UploadActivity", "Upload error: " + message);
                            
                            // Show detailed error message in a dialog for better visibility
                            String errorMsg = message != null && !message.isEmpty() ? message : "Upload failed";
                            
                            // For multi-line error messages (R2 config issues), show in dialog
                            if (errorMsg.contains("\n") || errorMsg.length() > 100) {
                                new androidx.appcompat.app.AlertDialog.Builder(UploadActivity.this)
                                        .setTitle("Upload Failed")
                                        .setMessage(errorMsg)
                                        .setPositiveButton("OK", null)
                                        .setNegativeButton("View Logcat", (dialog, which) -> {
                                            Toast.makeText(UploadActivity.this, 
                                                "Check Logcat with tag: R2StorageManager", 
                                                Toast.LENGTH_LONG).show();
                                        })
                                        .show();
                            } else {
                                // Short error messages can use Toast
                                Toast.makeText(UploadActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                            }
                            
                            // Don't finish immediately - let user see the error
                            // finish();
                        });
                    }
                });
        } catch (Exception e) {
            android.util.Log.e("UploadActivity", "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "App error. Please restart.", Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
