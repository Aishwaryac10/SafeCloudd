package com.safecloud.app.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.safecloud.app.R;
import com.safecloud.app.auth.SimpleAuthManager;
import com.safecloud.app.auth.User;
import com.safecloud.app.db.AppDatabase;

import java.io.File;

public class SettingsActivity extends AppCompatActivity {

    private SimpleAuthManager auth;
    private TextView tvStorageUsed;
    private TextView tvCacheSize;
    private TextView tvAppVersion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        auth = new SimpleAuthManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvStorageUsed = findViewById(R.id.tvStorageUsed);
        tvCacheSize = findViewById(R.id.tvCacheSize);
        tvAppVersion = findViewById(R.id.tvAppVersion);

        tvAppVersion.setText("1.0");

        findViewById(R.id.layoutEditProfile).setOnClickListener(v ->
                Toast.makeText(this, getString(R.string.edit_profile), Toast.LENGTH_SHORT).show());
        findViewById(R.id.layoutChangePassword).setOnClickListener(v ->
                Toast.makeText(this, getString(R.string.change_password), Toast.LENGTH_SHORT).show());
        findViewById(R.id.layoutClearCache).setOnClickListener(v -> clearCache());
        findViewById(R.id.layoutPrivacyPolicy).setOnClickListener(v -> openUrl("https://example.com/privacy"));
        findViewById(R.id.layoutTerms).setOnClickListener(v -> openUrl("https://example.com/terms"));
        findViewById(R.id.layoutDeleteAccount).setOnClickListener(v -> showDeleteAccountDialog());

        loadStorageAndCache();
    }

    private void loadStorageAndCache() {
        new Thread(() -> {
            try {
                User u = auth.getCurrentUser();
                long used = 0;
                if (u != null) {
                    AppDatabase db = AppDatabase.getInstance(this);
                    if (db != null) used = db.fileMetadataDao().totalSizeByUser(u.getUserId());
                }
                long usedBytes = used;
                runOnUiThread(() -> {
                    tvStorageUsed.setText(formatSize(usedBytes));
                    tvCacheSize.setText(formatSize(getCacheDir().length()));
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    tvStorageUsed.setText("0 KB");
                    tvCacheSize.setText("0 KB");
                });
            }
        }).start();
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return "0 KB";
        long kb = bytes / 1024;
        if (kb < 1024) return kb + " KB";
        long mb = bytes / (1024 * 1024);
        if (mb < 1024) return mb + " MB";
        return (bytes / (1024L * 1024 * 1024)) + " GB";
    }

    private void clearCache() {
        new Thread(() -> {
            long size = 0;
            try {
                size = dirSize(getCacheDir());
                File[] files = getCacheDir().listFiles();
                if (files != null) for (File f : files) deleteRecursive(f);
                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.clear_cache) + " - cleared", Toast.LENGTH_SHORT).show();
                    tvCacheSize.setText("0 KB");
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error clearing cache", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private long dirSize(File d) {
        long s = 0;
        File[] files = d.listFiles();
        if (files == null) return 0;
        for (File f : files) s += f.isDirectory() ? dirSize(f) : f.length();
        return s;
    }

    private void deleteRecursive(File f) {
        if (f.isDirectory()) for (File c : f.listFiles()) deleteRecursive(c);
        f.delete();
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "Cannot open link", Toast.LENGTH_SHORT).show();
        }
    }

    private void showDeleteAccountDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_account)
                .setMessage("Log out and remove local data?")
                .setPositiveButton(android.R.string.ok, (d, w) -> {
                    auth.logout();
                    startActivity(new Intent(this, LoginActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                    finish();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
