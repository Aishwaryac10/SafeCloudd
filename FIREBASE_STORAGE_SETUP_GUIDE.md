# Firebase Storage Setup Guide - Fix 404 Error

## ERROR YOU'RE SEEING

```
StorageException: Object does not exist at location.
Code: -13010 HttpResult: 404
SecurityException: Unknown calling package name 'com.google.android.gms'
```

This means:
1. **Firebase Storage is NOT enabled** in your Firebase project
2. **SHA-1 fingerprint is missing** (causing SecurityException)
3. **Storage bucket doesn't exist** or isn't accessible

## STEP-BY-STEP FIX

### Step 1: Enable Firebase Storage

1. **Go to Firebase Console:**
   - Visit: https://console.firebase.google.com/
   - Select your project: **safecloud-9385a**

2. **Enable Storage:**
   - Click **"Storage"** in the left menu
   - Click **"Get Started"** button
   - Choose **"Start in test mode"** (for development)
   - Click **"Next"**
   - Select a **Cloud Storage location** (choose closest to you)
   - Click **"Done"**

3. **Verify Storage is Enabled:**
   - You should see a Storage dashboard
   - The bucket URL should be visible (e.g., `gs://safecloud-9385a.appspot.com`)

### Step 2: Add SHA-1 Fingerprint

**Why this is needed:**
The `SecurityException: Unknown calling package name 'com.google.android.gms'` error means Firebase doesn't recognize your app's signing key.

**Get SHA-1 Fingerprint:**

**On Windows (PowerShell):**
```powershell
cd SafeCloud
.\gradlew signingReport
```

**On Mac/Linux:**
```bash
cd SafeCloud
./gradlew signingReport
```

**Look for output like:**
```
Variant: debug
Config: debug
Store: C:\Users\Admin\.android\debug.keystore
Alias: AndroidDebugKey
SHA1: XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX
```

**Copy the SHA1 value** (the long string of hex characters).

**Add to Firebase:**

1. Go to Firebase Console → **Project Settings** (gear icon)
2. Scroll down to **"Your apps"** section
3. Find your Android app (`com.safecloud.app`)
4. Click **"Add fingerprint"**
5. Paste the SHA-1 fingerprint
6. Click **"Save"**

**Download Updated google-services.json:**

1. After adding SHA-1, click **"Download google-services.json"**
2. Replace `SafeCloud/app/google-services.json` with the new file
3. **Rebuild your app** (Clean → Rebuild)

### Step 3: Configure Storage Security Rules

1. **Go to Firebase Console → Storage → Rules**

2. **Set Rules for Development (Test Mode):**
   ```javascript
   rules_version = '2';
   service firebase.storage {
     match /b/{bucket}/o {
       // Allow authenticated users to read/write their own files
       match /safecloud/{userId}/{allPaths=**} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
       
       // For test mode, allow all authenticated users (REMOVE IN PRODUCTION)
       match /{allPaths=**} {
         allow read, write: if request.auth != null;
       }
     }
   }
   ```

3. **Click "Publish"**

### Step 4: Verify Storage Bucket Path

**Check your Storage bucket name:**

1. Go to Firebase Console → **Storage**
2. Look at the URL: `gs://[BUCKET_NAME]/`
3. Your bucket name should be something like: `safecloud-9385a.appspot.com`

**Verify the upload path in code:**

The app uploads to: `safecloud/{userId}/{fileId}.enc`

This should work if:
- Storage is enabled ✅
- Security rules allow authenticated users ✅
- SHA-1 fingerprint is added ✅

### Step 5: Test Again

1. **Clean and Rebuild:**
   ```
   Build → Clean Project
   Build → Rebuild Project
   ```

2. **Run the app**

3. **Try uploading a file**

4. **Check Logcat** for:
   - `CloudStorageManager: === UPLOAD START ===`
   - `CloudStorageManager: Step 7: Uploading encrypted file to Firebase Storage...`
   - Success or error messages

## TROUBLESHOOTING

### Still Getting 404 Error?

1. **Verify Storage is Enabled:**
   - Firebase Console → Storage
   - You should see a Storage dashboard (not "Get Started" button)

2. **Check Storage Rules:**
   - Firebase Console → Storage → Rules
   - Make sure rules allow authenticated users

3. **Verify User is Logged In:**
   - Check Logcat for: `CloudStorageManager: User ID: [some-id]`
   - If User ID is null, user isn't authenticated

4. **Check google-services.json:**
   - Make sure it's in `SafeCloud/app/google-services.json`
   - Make sure it's the latest version (downloaded after adding SHA-1)

### Still Getting SecurityException?

1. **Verify SHA-1 is Added:**
   - Firebase Console → Project Settings → Your Android App
   - Check if SHA-1 fingerprint is listed

2. **Download New google-services.json:**
   - After adding SHA-1, download new `google-services.json`
   - Replace the old one
   - Rebuild app

3. **Check Keystore:**
   - Make sure you're using the same keystore that generated the SHA-1
   - Debug builds use `~/.android/debug.keystore`
   - Release builds use your release keystore

### Storage Bucket Not Found?

1. **Check Bucket Name:**
   - Firebase Console → Storage
   - Note the bucket URL
   - It should match what's in `google-services.json`

2. **Verify Project ID:**
   - Firebase Console → Project Settings
   - Check Project ID matches `safecloud-9385a`

## QUICK CHECKLIST

- [ ] Firebase Storage enabled (Storage dashboard visible)
- [ ] SHA-1 fingerprint added to Firebase project
- [ ] New `google-services.json` downloaded and replaced
- [ ] Storage security rules configured
- [ ] App rebuilt after changes
- [ ] User is logged in (check Logcat)
- [ ] Storage bucket exists (check Firebase Console)

## EXPECTED RESULT

After completing these steps, when you upload a file:

1. **Logcat should show:**
   ```
   D/CloudStorageManager: === UPLOAD START ===
   D/CloudStorageManager: User ID: [your-user-id]
   D/CloudStorageManager: Step 7: Uploading encrypted file to Firebase Storage...
   D/CloudStorageManager: Step 8: Upload successful! Writing metadata to Firestore...
   ```

2. **Firebase Console → Storage** should show your uploaded file:
   - Path: `safecloud/[userId]/[fileId].enc`

3. **App should show:** "Upload complete" toast message

## NEED HELP?

If you're still getting errors after following these steps:

1. **Check Logcat** for the exact error message
2. **Verify each step** in the checklist above
3. **Check Firebase Console** to ensure Storage is enabled
4. **Verify** `google-services.json` is correct and up-to-date

The error message in the app will guide you to the specific issue. Follow the steps it suggests!
