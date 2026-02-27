# Cloudflare R2 Setup Guide - Complete Step-by-Step

## 🎯 Overview

This guide will help you migrate from Firebase Storage to Cloudflare R2, which is **free** and S3-compatible.

---

## 📋 Part 1: Cloudflare R2 Setup

### Step 1: Create Cloudflare Account

1. **Go to Cloudflare:**
   - Visit: https://www.cloudflare.com/
   - Click **"Sign Up"** (top right)
   - Create a free account (no credit card required for R2)

2. **Verify Email:**
   - Check your email
   - Click verification link

### Step 2: Enable R2 Storage

1. **Login to Cloudflare Dashboard:**
   - Go to: https://dash.cloudflare.com/
   - Login with your account

2. **Navigate to R2:**
   - In the left sidebar, click **"R2"**
   - If you don't see it, click **"Workers & Pages"** → **"R2"**

3. **Enable R2 (if prompted):**
   - Click **"Enable R2"** or **"Get Started"**
   - Accept terms (R2 is free up to 10GB storage + 1M operations/month)

### Step 3: Create R2 Bucket

1. **Create Bucket:**
   - Click **"Create bucket"** button
   - **Bucket name:** `safecloud-files` (or any name you prefer)
   - **Location:** Choose closest to you (e.g., `WNAM` for US West)
   - Click **"Create bucket"**

2. **Note Your Bucket Details:**
   - Bucket name: `safecloud-files`
   - Account ID: (shown in dashboard URL or settings)
   - Endpoint URL format: `https://[account-id].r2.cloudflarestorage.com`

### Step 4: Generate S3-Compatible Access Keys

1. **Go to R2 Dashboard:**
   - Click **"Manage R2 API Tokens"** (or **"API Tokens"**)

2. **Create API Token:**
   - Click **"Create API Token"**
   - **Token name:** `SafeCloud Android App`
   - **Permissions:** 
     - ✅ **Object Read & Write** (for upload/download)
     - ✅ **Bucket Read & Write** (for listing files)
   - **TTL:** Leave empty (no expiration) or set to 1 year
   - Click **"Create API Token"**

3. **Save Credentials (IMPORTANT):**
   - **Access Key ID:** Copy and save securely
   - **Secret Access Key:** Copy and save securely (shown only once!)
   - **Endpoint URL:** `https://[your-account-id].r2.cloudflarestorage.com`
   - **Bucket Name:** `safecloud-files`

   ⚠️ **SECURITY WARNING:** Never commit these to Git! Store them securely.

### Step 5: Configure Bucket Permissions

1. **Go to Your Bucket:**
   - Click on your bucket name (`safecloud-files`)

2. **Set as Private:**
   - By default, R2 buckets are private (good!)
   - No public access needed (files are encrypted anyway)

3. **Verify Settings:**
   - Bucket should be **private**
   - Access only via API tokens

---

## 📋 Part 2: Android Project Setup

### Step 1: Remove Firebase Dependencies

**File:** `SafeCloud/app/build.gradle.kts`

**Remove these lines:**
```kotlin
implementation(platform(libs.firebase.bom))
implementation(libs.firebase.auth)
implementation(libs.firebase.storage)
implementation(libs.firebase.firestore)
implementation(libs.firebase.app.check.play.integrity)
```

**Remove Firebase plugin:**
```kotlin
plugins {
    // Remove: alias(libs.plugins.google.services)
}
```

### Step 2: Add AWS S3 SDK (for R2 compatibility)

**File:** `SafeCloud/app/build.gradle.kts`

**Add to `dependencies` block:**
```kotlin
// AWS S3 SDK for Cloudflare R2 (S3-compatible)
implementation("com.amazonaws:aws-android-sdk-s3:2.72.0")
implementation("com.amazonaws:aws-android-sdk-core:2.72.0")
```

### Step 3: Add Network Permission

**File:** `SafeCloud/app/src/main/AndroidManifest.xml`

**Verify this permission exists:**
```xml
<uses-permission android:name="android.permission.INTERNET" />
```

### Step 4: Remove Firebase Configuration Files

**Delete:**
- `SafeCloud/app/google-services.json` (if exists)

**Remove from `build.gradle.kts`:**
- `apply plugin: 'com.google.gms.google-services'` (if exists)

---

## 📋 Part 3: Secure Credential Storage

### Step 1: Create Credentials Configuration File

**File:** `SafeCloud/app/src/main/res/values/r2_config.xml`

**Create this file:**
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Cloudflare R2 Configuration -->
    <!-- Replace these with YOUR actual values from Cloudflare dashboard -->
    <string name="r2_access_key_id">YOUR_ACCESS_KEY_ID_HERE</string>
    <string name="r2_secret_access_key">YOUR_SECRET_ACCESS_KEY_HERE</string>
    <string name="r2_endpoint_url">https://YOUR_ACCOUNT_ID.r2.cloudflarestorage.com</string>
    <string name="r2_bucket_name">safecloud-files</string>
</resources>
```

**⚠️ IMPORTANT:** 
- Replace `YOUR_ACCESS_KEY_ID_HERE` with your actual Access Key ID
- Replace `YOUR_SECRET_ACCESS_KEY_HERE` with your actual Secret Access Key
- Replace `YOUR_ACCOUNT_ID` with your Cloudflare Account ID
- **DO NOT commit this file to Git!** Add `r2_config.xml` to `.gitignore`

### Step 2: Add to .gitignore

**File:** `.gitignore` (in project root)

**Add:**
```
# R2 Credentials (DO NOT COMMIT!)
SafeCloud/app/src/main/res/values/r2_config.xml
```

---

## 📋 Part 4: Code Implementation

The code has been updated to:
- ✅ Use Cloudflare R2 instead of Firebase Storage
- ✅ Keep encryption (AES + ECC hybrid)
- ✅ Implement custom lightweight auth
- ✅ Handle upload/download/delete

**See implementation files:**
- `R2StorageManager.java` - Handles R2 upload/download
- `SimpleAuthManager.java` - Lightweight authentication
- Updated activities use new storage manager

---

## 📋 Part 5: Testing & Verification

### Step 1: Build the App

1. **Clean Project:**
   ```
   Build → Clean Project
   ```

2. **Rebuild:**
   ```
   Build → Rebuild Project
   ```

3. **Fix any errors:**
   - Check Gradle sync
   - Verify dependencies downloaded
   - Check for missing imports

### Step 2: Test Upload

1. **Run the app**
2. **Login** (or create account with custom auth)
3. **Click Upload button**
4. **Select a file**
5. **Check Logcat for:**
   ```
   D/R2StorageManager: === UPLOAD START ===
   D/R2StorageManager: Encrypting file...
   D/R2StorageManager: Uploading to R2: safecloud/[userId]/[fileId].enc
   D/R2StorageManager: Upload successful!
   ```

6. **Verify in Cloudflare Dashboard:**
   - Go to R2 → Your bucket
   - File should appear: `safecloud/[userId]/[fileId].enc`

### Step 3: Test Download

1. **Click on a file in the list**
2. **Click Download**
3. **Check Logcat for:**
   ```
   D/R2StorageManager: === DOWNLOAD START ===
   D/R2StorageManager: Downloading from R2...
   D/R2StorageManager: Decrypting file...
   D/R2StorageManager: Download successful!
   ```

4. **Check device storage:**
   - File should be saved to: `/Android/data/com.safecloud.app/files/SafeCloud/`

---

## 🐛 Troubleshooting

### Error: "Access Denied" or "403 Forbidden"

**Cause:** Invalid credentials or wrong endpoint

**Fix:**
1. Verify Access Key ID and Secret Access Key in `r2_config.xml`
2. Check endpoint URL format: `https://[account-id].r2.cloudflarestorage.com`
3. Verify API token has correct permissions

### Error: "Bucket not found" or "404"

**Cause:** Wrong bucket name or endpoint

**Fix:**
1. Verify bucket name in `r2_config.xml` matches Cloudflare dashboard
2. Check endpoint URL is correct
3. Verify bucket exists in Cloudflare dashboard

### Error: "Network error" or "Connection failed"

**Cause:** Network issue or wrong endpoint

**Fix:**
1. Check internet connection
2. Verify endpoint URL is correct
3. Check if Cloudflare R2 is accessible from your location

### Error: "Encryption failed"

**Cause:** Encryption logic issue

**Fix:**
1. Check Logcat for specific encryption error
2. Verify file is readable
3. Check Android Keystore is accessible

### Upload/Download Not Working

**Debug Steps:**
1. **Check Logcat:**
   - Look for `R2StorageManager` tag
   - Check for error messages
   - Verify each step logs correctly

2. **Verify Credentials:**
   - Check `r2_config.xml` has correct values
   - Test credentials using Cloudflare dashboard

3. **Check Network:**
   - Verify internet connection
   - Check if R2 endpoint is reachable

---

## ✅ Verification Checklist

- [ ] Cloudflare account created
- [ ] R2 enabled
- [ ] Bucket created (`safecloud-files`)
- [ ] API token created with correct permissions
- [ ] Credentials saved securely
- [ ] `r2_config.xml` created with correct values
- [ ] Firebase dependencies removed from Gradle
- [ ] AWS S3 SDK added to Gradle
- [ ] App builds successfully
- [ ] Upload works (check Logcat)
- [ ] File appears in R2 bucket
- [ ] Download works (check Logcat)
- [ ] File decrypts correctly
- [ ] No Firebase dependencies remain

---

## 📊 Expected Logcat Output

### Successful Upload:
```
D/R2StorageManager: === UPLOAD START ===
D/R2StorageManager: File: document.pdf
D/R2StorageManager: User ID: user123
D/R2StorageManager: Step 1: Reading file...
D/R2StorageManager: File read: 1024 bytes
D/R2StorageManager: Step 2: Encrypting file...
D/R2StorageManager: Encryption complete
D/R2StorageManager: Step 3: Uploading to R2...
D/R2StorageManager: R2 Path: safecloud/user123/abc123.enc
D/R2StorageManager: Upload successful!
D/R2StorageManager: === UPLOAD COMPLETE ===
```

### Successful Download:
```
D/R2StorageManager: === DOWNLOAD START ===
D/R2StorageManager: File: document.pdf
D/R2StorageManager: R2 Path: safecloud/user123/abc123.enc
D/R2StorageManager: Step 1: Downloading from R2...
D/R2StorageManager: Downloaded: 1156 bytes
D/R2StorageManager: Step 2: Decrypting file...
D/R2StorageManager: Decryption complete
D/R2StorageManager: Step 3: Saving file...
D/R2StorageManager: File saved to: /path/to/file
D/R2StorageManager: === DOWNLOAD COMPLETE ===
```

---

## 🎉 Success!

Once all steps are complete:
- ✅ Files upload to Cloudflare R2 (encrypted)
- ✅ Files download and decrypt correctly
- ✅ No Firebase dependencies
- ✅ No billing required
- ✅ Free storage (up to 10GB)

**Your app is now using Cloudflare R2!** 🚀
