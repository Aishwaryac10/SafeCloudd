package com.safecloud.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import com.safecloud.app.R;
import com.safecloud.app.auth.SimpleAuthManager;
import com.safecloud.app.auth.IUserService;
import com.safecloud.app.auth.User;
import com.safecloud.app.storage.R2StorageManager;
import com.safecloud.app.db.AppDatabase;
import com.safecloud.app.models.FileMetadata;

import java.util.ArrayList;
import java.util.List;

/**
 * Home / Dashboard with circular storage indicators and category file list.
 */
public class HomeActivity extends AppCompatActivity {

    private IUserService auth;
    private ProgressBar progressFree;
    private ProgressBar progressUsed;
    private TextView textFreeGB;
    private TextView textUsedGB;
    private TextView textTotalGB;
    private TextView textUsedTotalGB;
    private TextView emptyText;
    private RecyclerView categoryRecycler;
    private CategoryAdapter categoryAdapter;
    private R2StorageManager cloud;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;

    private static final long TOTAL_STORAGE_GB = 120L; // 120 GB
    private static final long TOTAL_STORAGE_BYTES = TOTAL_STORAGE_GB * 1024 * 1024 * 1024;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            // CRITICAL FIX: Check authentication BEFORE loading layout or accessing views
            auth = new SimpleAuthManager(this);
            
            // Double-check auth state
            boolean isLoggedIn = false;
            com.safecloud.app.auth.User currentUser = null;
            
            if (auth != null) {
                try {
                    isLoggedIn = auth.isLoggedIn();
                    if (isLoggedIn) {
                        currentUser = auth.getCurrentUser();
                        // If getCurrentUser returns null, we're NOT logged in
                        if (currentUser == null) {
                            isLoggedIn = false;
                            android.util.Log.w("HomeActivity", "isLoggedIn=true but getCurrentUser=null - redirecting to login");
                        }
                    }
                } catch (Exception e) {
                    android.util.Log.e("HomeActivity", "Auth check exception: " + e.getMessage(), e);
                    isLoggedIn = false;
                    currentUser = null;
                }
            }
            
            android.util.Log.d("HomeActivity", "Auth check - isLoggedIn: " + isLoggedIn + ", currentUser: " + (currentUser != null ? currentUser.getEmail() : "null"));
            
            // CRITICAL: If NOT logged in OR user is null, IMMEDIATELY redirect to Login
            if (!isLoggedIn || currentUser == null || currentUser.getUserId() == null) {
                android.util.Log.w("HomeActivity", "User not authenticated - redirecting to LoginActivity");
                try {
                    startActivity(new Intent(this, LoginActivity.class));
                } catch (Exception e) {
                    android.util.Log.e("HomeActivity", "Failed to start LoginActivity: " + e.getMessage(), e);
                }
                finish();
                return;
            }
            
            // User is authenticated - load layout
            setContentView(R.layout.activity_home);
        } catch (Exception e) {
            android.util.Log.e("HomeActivity", "CRITICAL: Error in onCreate: " + e.getMessage(), e);
            // On ANY error, go to login - NEVER crash
            try {
                startActivity(new Intent(this, LoginActivity.class));
            } catch (Exception e2) {
                android.util.Log.e("HomeActivity", "Failed to start LoginActivity: " + e2.getMessage(), e2);
            }
            finish();
            return;
        }
        
        try {
            cloud = new R2StorageManager(this);

            // Initialize views with null checks
            try {
                progressFree = findViewById(R.id.progressFree);
                progressUsed = findViewById(R.id.progressUsed);
                textFreeGB = findViewById(R.id.textFreeGB);
                textUsedGB = findViewById(R.id.textUsedGB);
                textTotalGB = findViewById(R.id.textTotalGB);
                textUsedTotalGB = findViewById(R.id.textUsedTotalGB);
                emptyText = findViewById(R.id.emptyText);
                
                // Try both RecyclerView IDs (categoryRecycler and recentFilesRecycler)
                categoryRecycler = findViewById(R.id.categoryRecycler);
                if (categoryRecycler == null) {
                    categoryRecycler = findViewById(R.id.recentFilesRecycler);
                }

                // Setup RecyclerView for categories
                if (categoryRecycler != null) {
                    categoryRecycler.setLayoutManager(new LinearLayoutManager(this));
                    categoryAdapter = new CategoryAdapter();
                    categoryRecycler.setAdapter(categoryAdapter);
                } else {
                    categoryAdapter = new CategoryAdapter();
                }
            } catch (Exception e) {
                android.util.Log.e("HomeActivity", "Error initializing views: " + e.getMessage(), e);
                // Continue anyway - some views might be optional
                categoryAdapter = new CategoryAdapter();
            }

            if (categoryAdapter != null) {
                categoryAdapter.setOnCategoryClickListener(item -> {
                    // Navigate to file list filtered by category
                    startActivity(new Intent(this, FileListActivity.class));
                });
            }

            // Upload buttons - try both IDs
            View fabUpload = findViewById(R.id.fabUpload);
            if (fabUpload == null) {
                fabUpload = findViewById(R.id.uploadButton);
            }
            if (fabUpload != null) {
                fabUpload.setClickable(true);
                fabUpload.setFocusable(true);
                fabUpload.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "Upload button clicked");
                    try {
                        openFilePicker();
                    } catch (Exception e) {
                        android.util.Log.e("HomeActivity", "Error in upload button click: " + e.getMessage(), e);
                        android.widget.Toast.makeText(HomeActivity.this, "Error: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                    }
                });
                android.util.Log.d("HomeActivity", "Upload button listener set successfully");
            } else {
                android.util.Log.e("HomeActivity", "CRITICAL: Upload button not found (checked fabUpload and uploadButton)");
            }

            // Nav Sync button (center FAB in bottom nav)
            View navSync = findViewById(R.id.navSync);
            if (navSync != null) {
                navSync.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "Sync button clicked");
                    openFilePicker();
                });
            }

            // Navigation
            View navHome = findViewById(R.id.navHome);
            if (navHome != null) {
                navHome.setClickable(true);
                navHome.setFocusable(true);
                navHome.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "NavHome clicked");
                    try {
                        // Already on home - refresh data
                        updateStorageUi();
                        loadCategories();
                    } catch (Exception e) {
                        android.util.Log.e("HomeActivity", "Error refreshing: " + e.getMessage(), e);
                    }
                });
                android.util.Log.d("HomeActivity", "NavHome listener set successfully");
            } else {
                android.util.Log.e("HomeActivity", "CRITICAL: NavHome not found");
            }

            View navClock = findViewById(R.id.navClock);
            if (navClock != null) {
                navClock.setClickable(true);
                navClock.setFocusable(true);
                navClock.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "Clock nav clicked - navigating to FileListActivity");
                    try {
                        startActivity(new Intent(this, FileListActivity.class));
                    } catch (Exception e) {
                        android.util.Log.e("HomeActivity", "Error navigating to FileList: " + e.getMessage(), e);
                        android.widget.Toast.makeText(HomeActivity.this, "Navigation error: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                    }
                });
                android.util.Log.d("HomeActivity", "NavClock listener set successfully");
            } else {
                android.util.Log.e("HomeActivity", "CRITICAL: NavClock not found");
            }

            drawerLayout = findViewById(R.id.drawerLayout);
            navigationView = findViewById(R.id.navigationView);
            if (navigationView != null) {
                View header = navigationView.getHeaderView(0);
                if (header != null) {
                    TextView name = header.findViewById(R.id.navHeaderName);
                    TextView email = header.findViewById(R.id.navHeaderEmail);
                    User u = auth.getCurrentUser();
                    if (name != null) name.setText(u != null ? u.getEmail() : getString(R.string.safecloud_user));
                    if (email != null) email.setText(u != null ? u.getEmail() : "");
                }
                navigationView.setNavigationItemSelectedListener(item -> {
                    int id = item.getItemId();
                    if (id == R.id.nav_home) {
                        if (drawerLayout != null) drawerLayout.closeDrawer(GravityCompat.END);
                        return true;
                    }
                    if (id == R.id.nav_settings) {
                        if (drawerLayout != null) drawerLayout.closeDrawer(GravityCompat.END);
                        startActivity(new Intent(HomeActivity.this, SettingsActivity.class));
                        return true;
                    }
                    if (id == R.id.nav_trash) {
                        if (drawerLayout != null) drawerLayout.closeDrawer(GravityCompat.END);
                        startActivity(new Intent(HomeActivity.this, TrashActivity.class));
                        return true;
                    }
                    if (id == R.id.nav_logout) {
                        if (drawerLayout != null) drawerLayout.closeDrawer(GravityCompat.END);
                        showLogoutDialog();
                        return true;
                    }
                    if (id == R.id.nav_help) {
                        if (drawerLayout != null) drawerLayout.closeDrawer(GravityCompat.END);
                        return true;
                    }
                    return false;
                });
            }
            View menuButton = findViewById(R.id.menuButton);
            if (menuButton != null && drawerLayout != null) {
                menuButton.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.END));
            }

            // Quick access buttons
            View quickAccessAll = findViewById(R.id.quickAccessAll);
            if (quickAccessAll != null) {
                quickAccessAll.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "Quick access All clicked");
                    startActivity(new Intent(this, FileListActivity.class));
                });
            }

            View quickAccessFolders = findViewById(R.id.quickAccessFolders);
            if (quickAccessFolders != null) {
                quickAccessFolders.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "Quick access Folders clicked");
                    startActivity(new Intent(this, FileListActivity.class));
                });
            }

            View quickAccessDocuments = findViewById(R.id.quickAccessDocuments);
            if (quickAccessDocuments != null) {
                quickAccessDocuments.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "Quick access Documents clicked");
                    startActivity(new Intent(this, FileListActivity.class));
                });
            }

            View quickAccessArchives = findViewById(R.id.quickAccessArchives);
            if (quickAccessArchives != null) {
                quickAccessArchives.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "Quick access Archives clicked");
                    startActivity(new Intent(this, FileListActivity.class));
                });
            }

            // See Details text - refresh storage view
            TextView seeDetailsText = findViewById(R.id.seeDetailsText);
            if (seeDetailsText != null) {
                seeDetailsText.setClickable(true);
                seeDetailsText.setFocusable(true);
                seeDetailsText.setOnClickListener(v -> {
                    android.util.Log.d("HomeActivity", "See Details clicked - refreshing storage");
                    try {
                        updateStorageUi();
                        loadCategories();
                    } catch (Exception e) {
                        android.util.Log.e("HomeActivity", "Error refreshing storage: " + e.getMessage(), e);
                    }
                });
            }
            
            android.util.Log.d("HomeActivity", "=== ALL BUTTON LISTENERS SETUP COMPLETE ===");

            // Load data safely - wrap in try-catch to prevent crashes
            try {
                updateStorageUi();
            } catch (Exception e) {
                android.util.Log.e("HomeActivity", "Error updating storage UI: " + e.getMessage(), e);
            }
            
            try {
                loadCategories();
            } catch (Exception e) {
                android.util.Log.e("HomeActivity", "Error loading categories: " + e.getMessage(), e);
            }
        } catch (Exception e) {
            android.util.Log.e("HomeActivity", "CRITICAL: Error setting up HomeActivity: " + e.getMessage(), e);
            // On critical error, redirect to login instead of crashing
            try {
                startActivity(new Intent(this, LoginActivity.class));
            } catch (Exception e2) {
                android.util.Log.e("HomeActivity", "Failed to redirect to login: " + e2.getMessage(), e2);
            }
            finish();
        }
    }

    private void showLogoutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    auth.logout();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStorageUi();
        loadCategories();
    }

    private void updateStorageUi() {
        try {
            User u = auth.getCurrentUser();
            if (u == null) {
                updateStorageViews(0, 0);
                return;
            }
            
            // CRITICAL FIX: Room database operations must run on background thread
            new Thread(() -> {
                try {
                    AppDatabase db = AppDatabase.getInstance(HomeActivity.this);
                    if (db != null) {
                        long usedBytes = db.fileMetadataDao().totalSizeByUser(u.getUserId());
                        int fileCount = db.fileMetadataDao().countByUser(u.getUserId());
                        runOnUiThread(() -> updateStorageViews(usedBytes, fileCount));
                    } else {
                        runOnUiThread(() -> updateStorageViews(0, 0));
                    }
                } catch (Exception e) {
                    android.util.Log.e("HomeActivity", "Error getting storage size: " + e.getMessage(), e);
                    runOnUiThread(() -> updateStorageViews(0, 0));
                }
            }).start();
        } catch (Exception e) {
            android.util.Log.e("HomeActivity", "Error updating storage UI: " + e.getMessage(), e);
            updateStorageViews(0, 0);
        }
    }

    /** Format size as KB when &lt; 1 MB, MB when &lt; 1 GB, GB otherwise. Never show bare "0". */
    private String formatStorageSize(long bytes) {
        if (bytes < 1024) {
            return "0 KB";
        }
        long kb = bytes / 1024;
        if (kb < 1024) {
            return kb + " KB";
        }
        long mb = bytes / (1024L * 1024);
        if (mb < 1024) {
            return mb + " MB";
        }
        long gb = bytes / (1024L * 1024 * 1024);
        return gb + " GB";
    }
    
    private void updateStorageViews(long usedBytes, int fileCount) {
        try {
            long usedGB = usedBytes / (1024L * 1024 * 1024);
            long freeGB = TOTAL_STORAGE_GB - usedGB;
            if (freeGB < 0) freeGB = 0;

            int usedPct = TOTAL_STORAGE_BYTES > 0
                    ? (int) Math.min(100, (usedBytes * 100) / TOTAL_STORAGE_BYTES)
                    : 0;
            int freePct = 100 - usedPct;

            // Update circular progress bars
            if (progressFree != null) {
                progressFree.setProgress(freePct);
            }
            if (progressUsed != null) {
                progressUsed.setProgress(usedPct);
            }

            // Update text views
            if (textFreeGB != null) {
                textFreeGB.setText(freeGB + " GB");
            }
            if (textUsedGB != null) {
                textUsedGB.setText(usedGB + " GB");
            }
            if (textTotalGB != null) {
                textTotalGB.setText(TOTAL_STORAGE_GB + " GB");
            }
            if (textUsedTotalGB != null) {
                textUsedTotalGB.setText(usedGB + " GB");
            }

            // Update storage progress bar (horizontal bar in header)
            ProgressBar storageProgressBar = findViewById(R.id.storageProgressBar);
            if (storageProgressBar != null) {
                storageProgressBar.setProgress(usedPct);
            }

            // Main page: storage used in KB/MB/GB (never bare 0)
            String sizeStr = formatStorageSize(usedBytes);
            TextView storageUsedText = findViewById(R.id.storageUsedText);
            if (storageUsedText != null) {
                storageUsedText.setText(sizeStr + " used");
            }

            // See details row: show file count and storage amount
            TextView seeDetailsText = findViewById(R.id.seeDetailsText);
            if (seeDetailsText != null) {
                String filesAndStorage = fileCount + " " + getString(R.string.files) + " · " + sizeStr;
                seeDetailsText.setText(filesAndStorage + " · " + getString(R.string.see_details));
            }
        } catch (Exception e) {
            android.util.Log.e("HomeActivity", "Error updating storage views: " + e.getMessage(), e);
        }
    }

    private void loadCategories() {
        try {
            User user = auth.getCurrentUser();
            if (user == null || cloud == null) {
                if (categoryAdapter != null) {
                    categoryAdapter.setItems(new ArrayList<>());
                }
                return;
            }

            // Load real files from R2 and categorize them
            cloud.fetchFileList(user.getUserId(), new R2StorageManager.ICloudCallback<List<FileMetadata>>() {
            @Override
            public void onSuccess(List<FileMetadata> allFiles) {
                runOnUiThread(() -> {
                    // Categorize files by extension
                    int musicCount = 0;
                    int documentCount = 0;
                    int pictureCount = 0;
                    
                    for (FileMetadata file : allFiles) {
                        String fileName = file.getOriginalFileName();
                        if (fileName == null) continue;
                        
                        String ext = fileName.toLowerCase();
                        if (ext.endsWith(".mp3") || ext.endsWith(".wav") || ext.endsWith(".flac") || 
                            ext.endsWith(".aac") || ext.endsWith(".m4a") || ext.endsWith(".ogg")) {
                            musicCount++;
                        } else if (ext.endsWith(".pdf") || ext.endsWith(".doc") || ext.endsWith(".docx") || 
                                   ext.endsWith(".txt") || ext.endsWith(".xls") || ext.endsWith(".xlsx") ||
                                   ext.endsWith(".ppt") || ext.endsWith(".pptx")) {
                            documentCount++;
                        } else if (ext.endsWith(".png") || ext.endsWith(".jpg") || ext.endsWith(".jpeg") || 
                                   ext.endsWith(".gif") || ext.endsWith(".webp") || ext.endsWith(".bmp")) {
                            pictureCount++;
                        }
                    }
                    
                    List<CategoryAdapter.CategoryItem> categories = new ArrayList<>();
                    
                    if (musicCount > 0) {
                        categories.add(new CategoryAdapter.CategoryItem(
                                getString(R.string.music),
                                musicCount, musicCount,
                                R.drawable.ic_music,
                                0xFF4CAF50, // Green
                                100
                        ));
                    }
                    
                    if (documentCount > 0) {
                        categories.add(new CategoryAdapter.CategoryItem(
                                getString(R.string.documents),
                                documentCount, documentCount,
                                R.drawable.ic_document,
                                0xFFFF9800, // Orange
                                100
                        ));
                    }
                    
                    if (pictureCount > 0) {
                        categories.add(new CategoryAdapter.CategoryItem(
                                getString(R.string.pictures),
                                pictureCount, pictureCount,
                                R.drawable.ic_image,
                                0xFFE91E63, // Pink
                                100
                        ));
                    }
                    
                    categoryAdapter.setItems(categories);
                    
                    if (emptyText != null) {
                        emptyText.setVisibility(allFiles.isEmpty() ? View.VISIBLE : View.GONE);
                    }
                });
            }

            @Override
            public void onError(String message) {
                // CRITICAL FIX: Room database operations must run on background thread
                new Thread(() -> {
                    try {
                        List<FileMetadata> cached = AppDatabase.getInstance(HomeActivity.this)
                                .fileMetadataDao().getByUserId(user.getUserId());
                        
                        // Categorize cached files
                        int musicCount = 0, documentCount = 0, pictureCount = 0;
                        for (FileMetadata file : cached) {
                            String fileName = file.getOriginalFileName();
                            if (fileName == null) continue;
                            String ext = fileName.toLowerCase();
                            if (ext.endsWith(".mp3") || ext.endsWith(".wav") || ext.endsWith(".flac") || 
                                ext.endsWith(".aac") || ext.endsWith(".m4a")) {
                                musicCount++;
                            } else if (ext.endsWith(".pdf") || ext.endsWith(".doc") || ext.endsWith(".docx") || 
                                       ext.endsWith(".txt") || ext.endsWith(".xls") || ext.endsWith(".xlsx")) {
                                documentCount++;
                            } else if (ext.endsWith(".png") || ext.endsWith(".jpg") || ext.endsWith(".jpeg") || 
                                       ext.endsWith(".gif") || ext.endsWith(".webp")) {
                                pictureCount++;
                            }
                        }
                        
                        List<CategoryAdapter.CategoryItem> categories = new ArrayList<>();
                        if (musicCount > 0) {
                            categories.add(new CategoryAdapter.CategoryItem(
                                    getString(R.string.music), musicCount, musicCount,
                                    R.drawable.ic_music, 0xFF4CAF50, 100));
                        }
                        if (documentCount > 0) {
                            categories.add(new CategoryAdapter.CategoryItem(
                                    getString(R.string.documents), documentCount, documentCount,
                                    R.drawable.ic_document, 0xFFFF9800, 100));
                        }
                        if (pictureCount > 0) {
                            categories.add(new CategoryAdapter.CategoryItem(
                                    getString(R.string.pictures), pictureCount, pictureCount,
                                    R.drawable.ic_image, 0xFFE91E63, 100));
                        }
                        
                        // Update UI on main thread
                        runOnUiThread(() -> {
                            categoryAdapter.setItems(categories);
                            if (emptyText != null) {
                                emptyText.setVisibility(cached.isEmpty() ? View.VISIBLE : View.GONE);
                            }
                        });
                    } catch (Exception e) {
                        android.util.Log.e("HomeActivity", "Error loading cached files: " + e.getMessage(), e);
                        runOnUiThread(() -> {
                            categoryAdapter.setItems(new ArrayList<>());
                            if (emptyText != null) {
                                emptyText.setVisibility(View.VISIBLE);
                            }
                        });
                    }
                }).start();
            }
        });
        } catch (Exception e) {
            android.util.Log.e("HomeActivity", "Error loading categories: " + e.getMessage(), e);
            if (categoryAdapter != null) {
                categoryAdapter.setItems(new ArrayList<>());
            }
        }
    }

    private void openFilePicker() {
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("*/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(i, getString(R.string.select_file)), 100);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Intent i = new Intent(this, UploadActivity.class);
            i.setData(data.getData());
            startActivityForResult(i, 200);
        } else if (requestCode == 200 && resultCode == RESULT_OK) {
            // File was uploaded, refresh storage and categories
            updateStorageUi();
            loadCategories();
        }
    }
}
