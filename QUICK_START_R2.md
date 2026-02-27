# Quick Start Guide - Cloudflare R2 Setup

## 🚀 Fast Setup (5 Minutes)

### 1. Get Cloudflare R2 Credentials

1. **Sign up:** https://www.cloudflare.com/ (free)
2. **Enable R2:** Dashboard → R2 → Get Started
3. **Create bucket:** Name it `safecloud-files`
4. **Create API token:** R2 → Manage R2 API Tokens → Create
   - Permissions: **Object Read & Write**
   - Copy: **Access Key ID** and **Secret Access Key**
5. **Find Account ID:** Dashboard URL shows `[account-id]` or check Settings

### 2. Configure App

**Edit:** `SafeCloud/app/src/main/res/values/r2_config.xml`

Replace these 4 values:
```xml
<string name="r2_access_key_id">PASTE_YOUR_ACCESS_KEY_ID</string>
<string name="r2_secret_access_key">PASTE_YOUR_SECRET_ACCESS_KEY</string>
<string name="r2_endpoint_url">https://YOUR_ACCOUNT_ID.r2.cloudflarestorage.com</string>
<string name="r2_bucket_name">safecloud-files</string>
```

### 3. Build & Run

1. **Sync Gradle:** File → Sync Project with Gradle Files
2. **Build:** Build → Rebuild Project
3. **Run:** Click Run button
4. **Test:** Register → Login → Upload file

### 4. Verify Upload

**Check Logcat:**
```
D/R2StorageManager: === UPLOAD START ===
D/R2StorageManager: Upload successful!
```

**Check Cloudflare Dashboard:**
- R2 → Your bucket
- File should appear: `safecloud/[userId]/[fileId].enc`

## ✅ Done!

Your app now uses Cloudflare R2 (free, no billing) instead of Firebase!

## 🐛 Troubleshooting

**"R2 credentials not configured"**
→ Edit `r2_config.xml` with real values

**"Access Denied"**
→ Check Access Key ID and Secret Access Key are correct

**"Bucket not found"**
→ Verify bucket name matches Cloudflare dashboard

**Build errors**
→ Sync Gradle, Clean Project, Rebuild

---

**Full guide:** See `CLOUDFLARE_R2_SETUP_GUIDE.md` for detailed instructions.
