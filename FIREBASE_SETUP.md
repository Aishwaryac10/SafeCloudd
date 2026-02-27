# Firebase Setup for SafeCloud Android

1. **Create a Firebase project** at [Firebase Console](https://console.firebase.google.com/).

2. **Add an Android app** with package name `com.safecloud.app`.

3. **Download `google-services.json`** and replace `app/google-services.json` in this project.

4. **Enable** in Firebase Console:
   - **Authentication** → Email/Password sign-in
   - **Cloud Storage** → Get started (use default rules, then restrict by `userId` as needed)
   - **Firestore** → Create database (start in test mode for dev; add security rules for production)

5. **Storage rules** (restrict by user):
   ```
   rules_version = '2';
   service firebase.storage {
     match /b/{bucket}/o {
       match /safecloud/{userId}/{allPaths=**} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```

6. **Firestore rules** (example):
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /files/{fileId} {
         allow read, write: if request.auth != null
           && request.auth.uid == resource.data.ownerUserId;
         allow create: if request.auth != null;
       }
     }
   }
   ```

Build and run the app. Use **Register** to create an account, then **Upload** to store encrypted files.
