package com.safecloud.app;

import android.app.Application;
import android.util.Log;

/**
 * Application class. No Firebase - using Cloudflare R2 instead.
 */
public class SafeCloudApp extends Application {
    
    private static final String TAG = "SafeCloudApp";
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "SafeCloudApp initialized - using Cloudflare R2");
    }
}
