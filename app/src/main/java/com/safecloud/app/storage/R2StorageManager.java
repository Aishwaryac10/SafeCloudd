package com.safecloud.app.storage;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import com.safecloud.app.R;
import com.safecloud.app.crypto.CryptoException;
import com.safecloud.app.crypto.EncryptedFile;
import com.safecloud.app.crypto.EncryptionService;
import com.safecloud.app.crypto.IEncryptionService;
import com.safecloud.app.crypto.IKeyManagementService;
import com.safecloud.app.crypto.KeyManagementService;
import com.safecloud.app.db.AppDatabase;
import com.safecloud.app.models.FileMetadata;
import com.safecloud.app.utils.Constants;
import com.safecloud.app.utils.FileUtils;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * R2StorageManager - Cloudflare R2 Storage Implementation using OkHttp
 * 
 * Uses OkHttp with manual AWS Signature V4 to completely bypass
 * AWS SDK's chunked encoding which R2 doesn't support.
 * 
 * IMPORTANT: This implementation does NOT use AWS SDK for uploads.
 * The SDK forces chunked encoding even with File + Content-Length.
 * 
 * Storage path: safecloud/{userId}/{fileId}.enc
 */
@SuppressWarnings("deprecation")
public class R2StorageManager {

    private static final String TAG = "R2StorageManager";
    
    // R2 Configuration
    private final String accessKeyId;
    private final String secretAccessKey;
    private final String bucketName;
    private final String accountId;
    private final String endpointUrl;
    private final String region = "auto"; // R2 uses "auto" region
    private final String service = "s3";
    
    // HTTP Client
    private final OkHttpClient httpClient;
    private final ExecutorService executor;
    
    // Encryption
    private final Context context;
    private final IEncryptionService encryption;
    private final IKeyManagementService keyMgmt;

    /**
     * Constructor - loads R2 credentials from resources
     */
    public R2StorageManager(Context context) {
        this.context = context.getApplicationContext();
        this.encryption = new EncryptionService();
        this.keyMgmt = new KeyManagementService(context);
        
        // Load R2 configuration from resources
        this.accessKeyId = context.getString(R.string.r2_access_key_id);
        this.secretAccessKey = context.getString(R.string.r2_secret_access_key);
        this.endpointUrl = context.getString(R.string.r2_endpoint_url);
        this.bucketName = context.getString(R.string.r2_bucket_name);
        
        // Extract account ID from endpoint URL
        // Format: https://{accountId}.r2.cloudflarestorage.com
        String extractedAccountId = null;
        if (endpointUrl != null && endpointUrl.contains(".r2.cloudflarestorage.com")) {
            try {
                String withoutProtocol = endpointUrl.replace("https://", "").replace("http://", "");
                extractedAccountId = withoutProtocol.substring(0, withoutProtocol.indexOf("."));
            } catch (Exception e) {
                Log.w(TAG, "Could not extract account ID from endpoint URL: " + e.getMessage());
            }
        }
        this.accountId = extractedAccountId;
        
        // Validate configuration
        if (accessKeyId == null || accessKeyId.equals("YOUR_ACCESS_KEY_ID_HERE") ||
            secretAccessKey == null || secretAccessKey.equals("YOUR_SECRET_ACCESS_KEY_HERE") ||
            endpointUrl == null || endpointUrl.contains("YOUR_ACCOUNT_ID") ||
            bucketName == null || bucketName.isEmpty() ||
            accountId == null || accountId.isEmpty()) {
            Log.e(TAG, "CRITICAL: R2 credentials not configured! Check r2_config.xml");
            this.httpClient = null;
            this.executor = null;
            return;
        }
        
        // Initialize OkHttp client with timeouts
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(300, TimeUnit.SECONDS) // 5 min for large uploads
                .readTimeout(300, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
        
        // Thread pool for async operations
        this.executor = Executors.newFixedThreadPool(4);
        
        Log.i(TAG, "=== R2StorageManager initialized (OkHttp-based) ===");
        Log.i(TAG, "Endpoint: " + endpointUrl);
        Log.i(TAG, "Bucket: " + bucketName);
        Log.i(TAG, "Account ID: " + accountId);
        Log.i(TAG, "Chunked encoding: DISABLED (using OkHttp direct HTTP)");
    }

    /**
     * ENCRYPTION HAPPENS HERE: File is encrypted using AES-256-GCM before upload.
     * AES key is then encrypted using ECC (ECDH) and stored with the encrypted file.
     * 
     * UPLOAD HAPPENS HERE: Encrypted file bundle (IV + encrypted key + encrypted data) 
     * is uploaded to Cloudflare R2 at safecloud/{userId}/{fileId}.enc
     * 
     * CRITICAL: Uses OkHttp with manual AWS Signature V4 (non-streaming) to prevent chunked encoding.
     */
    public void uploadFile(Uri fileUri, String originalFileName,
                           IUploadProgressCallback progressCallback,
                           ICloudCallback<FileMetadata> resultCallback) {
        Log.d(TAG, "=== UPLOAD START ===");
        Log.d(TAG, "File URI: " + fileUri);
        Log.d(TAG, "File name: " + originalFileName);
        
        if (httpClient == null) {
            String error = "R2 storage not configured. Check r2_config.xml and ensure credentials are set.";
            Log.e(TAG, error);
            resultCallback.onError(error);
            return;
        }
        
        // Get user ID from auth manager
        String userId = getUserId();
        if (userId == null) {
            Log.e(TAG, "User not authenticated - getUserId() returned null");
            resultCallback.onError("Not authenticated. Please login again.");
            return;
        }
        Log.d(TAG, "User ID: " + userId);

        executor.execute(() -> {
            try {
                Log.d(TAG, "Step 1: Reading file from URI...");
                final byte[] plaintext = FileUtils.readUriToBytes(context, fileUri);
                if (plaintext == null || plaintext.length == 0) {
                    throw new Exception("File is empty or could not be read");
                }
                Log.d(TAG, "✓ File read successfully. Size: " + plaintext.length + " bytes");
                progressCallback.onProgress(10);

                Log.d(TAG, "Step 2: Ensuring ECC key pair exists for user...");
                keyMgmt.ensureKeyPairForUser(userId);
                Log.d(TAG, "✓ ECC key pair ready");
                
                Log.d(TAG, "Step 3: Generating AES-256 key...");
                byte[] aesKey = encryption.generateAESKey();
                Log.d(TAG, "✓ AES-256 key generated");
                
                Log.d(TAG, "Step 4: Encrypting file content with AES-256-GCM...");
                final EncryptedFile ef = encryption.encrypt(plaintext, aesKey, originalFileName);
                Log.d(TAG, "Step 5: Encrypting AES key with ECC (ECDH)...");
                byte[] encryptedKey = keyMgmt.encryptAESKey(aesKey, userId);
                ef.setEncryptedAESKey(encryptedKey);
                Log.d(TAG, "✓ Encryption complete");
                Log.d(TAG, "  Encrypted data size: " + ef.getEncryptedData().length + " bytes");
                Log.d(TAG, "  Encrypted AES key size: " + encryptedKey.length + " bytes");
                progressCallback.onProgress(30);

                final String fileId = FileUtils.generateFileId();
                ef.setFileId(fileId);
                // UPLOAD PATH: safecloud/{userId}/{fileId}.enc
                final String r2Path = Constants.STORAGE_BASE + "/" + userId + "/" + fileId + ".enc";
                Log.d(TAG, "Step 6: Preparing upload bundle. R2 path: " + r2Path);
                
                // Create encrypted file bundle: [IV (12 bytes)] [Key Length (4 bytes)] [Encrypted AES Key] [Encrypted Data]
                final byte[] encKey = ef.getEncryptedAESKey();
                ByteArrayOutputStream bout = new ByteArrayOutputStream();
                bout.write(ef.getIv());  // IV for AES-GCM
                bout.write((encKey.length >> 24) & 0xff);  // Key length (big-endian)
                bout.write((encKey.length >> 16) & 0xff);
                bout.write((encKey.length >> 8) & 0xff);
                bout.write(encKey.length & 0xff);
                bout.write(encKey);  // ECC-encrypted AES key
                bout.write(ef.getEncryptedData());  // AES-encrypted file content
                final byte[] toUpload = bout.toByteArray();
                Log.d(TAG, "Upload bundle size: " + toUpload.length + " bytes");
                progressCallback.onProgress(40);

                Log.d(TAG, "Step 7: Uploading encrypted file to Cloudflare R2 (OkHttp, non-chunked)...");
                Log.d(TAG, "  Original file size (before encryption): " + plaintext.length + " bytes");
                Log.d(TAG, "  Encrypted bundle size (to upload): " + toUpload.length + " bytes");
                
                // Upload to R2 using OkHttp with manual AWS Signature V4
                uploadBytesToR2(r2Path, toUpload);
                
                Log.d(TAG, "✓ Upload to R2 completed successfully!");
                progressCallback.onProgress(80);
                
                Log.d(TAG, "Step 8: Saving file metadata to local database...");
                
                final long ts = System.currentTimeMillis();
                final FileMetadata meta = new FileMetadata(fileId, originalFileName, r2Path,
                        plaintext.length, ts, userId, Constants.ENCRYPTION_VERSION);
                
                // Save to local Room database
                try {
                    AppDatabase.getInstance(context).fileMetadataDao().insert(meta);
                    Log.d(TAG, "✓ File metadata saved to local database");
                    Log.d(TAG, "=== UPLOAD COMPLETE ===");
                    Log.d(TAG, "Upload Summary:");
                    Log.d(TAG, "  ✓ Original file: " + originalFileName + " (" + plaintext.length + " bytes)");
                    Log.d(TAG, "  ✓ Encrypted bundle: " + toUpload.length + " bytes");
                    Log.d(TAG, "  ✓ R2 path: " + r2Path);
                    Log.d(TAG, "  ✓ File ID: " + fileId);
                    Log.d(TAG, "  ✓ Upload method: OkHttp direct (non-chunked, R2 compatible)");
                    progressCallback.onProgress(100);
                    resultCallback.onSuccess(meta);
                } catch (Exception e) {
                    Log.e(TAG, "Error inserting file to local database: " + e.getMessage(), e);
                    // Upload succeeded, but metadata save failed - still report success
                    Log.w(TAG, "Warning: Upload succeeded but metadata save failed");
                    progressCallback.onProgress(100);
                    resultCallback.onSuccess(meta);
                }
            } catch (CryptoException e) {
                Log.e(TAG, "=== UPLOAD FAILED: ENCRYPTION ERROR ===");
                Log.e(TAG, "Encryption error: " + e.getMessage(), e);
                resultCallback.onError("Encryption failed: " + e.getMessage());
            } catch (Exception e) {
                Log.e(TAG, "=== UPLOAD FAILED ===");
                Log.e(TAG, "Upload error: " + e.getMessage(), e);
                
                String errorMsg = "Upload failed: " + e.getMessage();
                String errorMessage = e.getMessage();
                
                if (errorMessage != null) {
                    if (errorMessage.contains("Cannot open URI") || 
                        errorMessage.contains("FileNotFoundException")) {
                        errorMsg = "Cannot read file. Please select a valid file.";
                    } else if (errorMessage.contains("Access Denied") || errorMessage.contains("403")) {
                        errorMsg = "Access denied. Check R2 credentials in r2_config.xml";
                    } else if (errorMessage.contains("bucket") || errorMessage.contains("404")) {
                        errorMsg = "Bucket not found. Check bucket name in r2_config.xml";
                    } else if (errorMessage.contains("501") || errorMessage.contains("NotImplemented")) {
                        errorMsg = "R2 upload error: Chunked encoding detected. This should not happen with OkHttp implementation.";
                        Log.e(TAG, "CRITICAL: Still getting chunked encoding error with OkHttp!");
                    }
                }
                
                resultCallback.onError(errorMsg);
            }
        });
    }

    /**
     * Upload bytes to R2 with AWS Signature V4 (non-streaming)
     * 
     * This method:
     * - Calculates SHA256 hash of ENTIRE payload upfront
     * - Sets Content-Length explicitly
     * - Uses standard (non-streaming) AWS4 signature
     * - NO chunked encoding
     */
    private void uploadBytesToR2(String objectKey, byte[] data) throws Exception {
        String host = accountId + ".r2.cloudflarestorage.com";
        String url = endpointUrl + "/" + bucketName + "/" + urlEncode(objectKey, false);
        
        // Calculate content SHA256 BEFORE sending (not streaming)
        String contentSha256 = sha256Hex(data);
        
        // Current timestamp
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String amzDate = dateFormat.format(new Date());
        String dateStamp = amzDate.substring(0, 8);
        
        // Build canonical request
        String method = "PUT";
        String canonicalUri = "/" + bucketName + "/" + urlEncode(objectKey, false);
        String canonicalQueryString = "";
        
        // Headers (sorted alphabetically)
        String canonicalHeaders = 
                "content-length:" + data.length + "\n" +
                "content-type:application/octet-stream\n" +
                "host:" + host + "\n" +
                "x-amz-content-sha256:" + contentSha256 + "\n" +
                "x-amz-date:" + amzDate + "\n";
        
        String signedHeaders = "content-length;content-type;host;x-amz-content-sha256;x-amz-date";
        
        String canonicalRequest = method + "\n" +
                canonicalUri + "\n" +
                canonicalQueryString + "\n" +
                canonicalHeaders + "\n" +
                signedHeaders + "\n" +
                contentSha256;
        
        // String to sign
        String algorithm = "AWS4-HMAC-SHA256";
        String credentialScope = dateStamp + "/" + region + "/" + service + "/aws4_request";
        String stringToSign = algorithm + "\n" +
                amzDate + "\n" +
                credentialScope + "\n" +
                sha256Hex(canonicalRequest.getBytes(StandardCharsets.UTF_8));
        
        // Calculate signature
        byte[] signingKey = getSignatureKey(secretAccessKey, dateStamp, region, service);
        String signature = hmacSha256Hex(signingKey, stringToSign);
        
        // Authorization header
        String authorization = algorithm + " " +
                "Credential=" + accessKeyId + "/" + credentialScope + ", " +
                "SignedHeaders=" + signedHeaders + ", " +
                "Signature=" + signature;
        
        Log.d(TAG, "Upload configuration:");
        Log.d(TAG, "  - URL: " + url);
        Log.d(TAG, "  - Content-Length: " + data.length + " bytes");
        Log.d(TAG, "  - Content-SHA256: " + contentSha256);
        Log.d(TAG, "  - Signature: AWS4-HMAC-SHA256 (non-streaming)");
        Log.i(TAG, "Chunked encoding DISABLED - using fixed Content-Length with OkHttp");
        
        // Build request with OkHttp
        RequestBody body = RequestBody.create(data, MediaType.parse("application/octet-stream"));
        
        Request request = new Request.Builder()
                .url(url)
                .put(body)
                .addHeader("Host", host)
                .addHeader("Content-Type", "application/octet-stream")
                .addHeader("Content-Length", String.valueOf(data.length))
                .addHeader("x-amz-content-sha256", contentSha256)
                .addHeader("x-amz-date", amzDate)
                .addHeader("Authorization", authorization)
                .build();
        
        // Execute request
        try (Response response = httpClient.newCall(request).execute()) {
            int code = response.code();
            String responseBody = response.body() != null ? response.body().string() : "";
            
            Log.d(TAG, "Upload response code: " + code);
            
            if (code != 200 && code != 201 && code != 204) {
                Log.e(TAG, "Upload response body: " + responseBody);
                throw new Exception("R2 upload failed with code " + code + ": " + responseBody);
            }
            
            Log.i(TAG, "R2 upload successful: " + objectKey);
        }
    }

    /**
     * DECRYPTION HAPPENS HERE: 
     * 1. Download encrypted file bundle from Cloudflare R2
     * 2. Extract IV, encrypted AES key, and encrypted data
     * 3. Decrypt AES key using ECC (ECDH) private key from Android Keystore
     * 4. Decrypt file content using AES-256-GCM
     * 5. Return plaintext bytes
     */
    public void downloadFile(FileMetadata meta, ICloudCallback<byte[]> resultCallback) {
        Log.d(TAG, "=== DOWNLOAD START ===");
        Log.d(TAG, "File: " + meta.getOriginalFileName());
        Log.d(TAG, "File ID: " + meta.getFileId());
        Log.d(TAG, "R2 Path: " + meta.getEncryptedFilePath());
        Log.d(TAG, "Original size: " + meta.getFileSize() + " bytes");
        
        if (httpClient == null) {
            Log.e(TAG, "R2 storage not initialized");
            resultCallback.onError("Cloud storage not available. Check r2_config.xml");
            return;
        }
        
        final String userId = getUserId();
        
        if (userId == null || !userId.equals(meta.getOwnerUserId())) {
            Log.e(TAG, "Authorization failed. User ID: " + userId + ", File owner: " + meta.getOwnerUserId());
            resultCallback.onError("Not authorized to download this file");
            return;
        }

        executor.execute(() -> {
            try {
                Log.d(TAG, "Step 1: Downloading encrypted file from Cloudflare R2...");
                Log.d(TAG, "Bucket: " + bucketName + ", Key: " + meta.getEncryptedFilePath());
                
                // Download encrypted bytes from R2
                byte[] bytes = downloadBytesFromR2(meta.getEncryptedFilePath());
                
                Log.d(TAG, "Downloaded " + bytes.length + " bytes from R2. Step 2: Extracting encrypted bundle...");
                
                // Parse encrypted bundle: [IV (12 bytes)] [Key Length (4 bytes)] [Encrypted AES Key] [Encrypted Data]
                int ivLen = Constants.GCM_IV_LENGTH;
                java.io.ByteArrayInputStream bin = new java.io.ByteArrayInputStream(bytes);
                byte[] iv = new byte[ivLen];
                int bytesRead = bin.read(iv);
                if (bytesRead != ivLen) {
                    throw new CryptoException("Invalid encrypted blob: IV length mismatch");
                }
                
                // Read encrypted AES key length (4 bytes, big-endian)
                int keyLen = (bin.read() << 24) | (bin.read() << 16) | (bin.read() << 8) | bin.read();
                if (keyLen <= 0 || keyLen > 10000) {  // Sanity check
                    throw new CryptoException("Invalid encrypted key length: " + keyLen);
                }
                
                byte[] encKey = new byte[keyLen];
                bytesRead = bin.read(encKey);
                if (bytesRead != keyLen) {
                    throw new CryptoException("Failed to read encrypted AES key");
                }
                
                byte[] ct = new byte[bin.available()];
                bytesRead = bin.read(ct);
                if (bytesRead != ct.length) {
                    throw new CryptoException("Failed to read encrypted data");
                }
                Log.d(TAG, "Bundle extracted. IV: " + iv.length + " bytes, Encrypted key: " + encKey.length + 
                      " bytes, Encrypted data: " + ct.length + " bytes");

                EncryptedFile ef = new EncryptedFile();
                ef.setIv(iv);
                ef.setEncryptedAESKey(encKey);
                ef.setEncryptedData(ct);
                ef.setOriginalFileName(meta.getOriginalFileName());

                Log.d(TAG, "Step 3: Decrypting AES key using ECC private key...");
                byte[] aesKey = keyMgmt.decryptAESKey(encKey, userId);
                Log.d(TAG, "AES key decrypted successfully. Step 4: Decrypting file content using AES-256-GCM...");
                byte[] plain = encryption.decrypt(ef, aesKey);
                Log.d(TAG, "File decrypted successfully. Plaintext size: " + plain.length + " bytes");
                Log.d(TAG, "=== DOWNLOAD COMPLETE ===");
                resultCallback.onSuccess(plain);
            } catch (CryptoException e) {
                Log.e(TAG, "Decryption error: " + e.getMessage(), e);
                resultCallback.onError("Decryption failed: " + e.getMessage());
            } catch (Exception e) {
                Log.e(TAG, "Download error: " + e.getMessage(), e);
                
                String errorMsg = "Download failed: " + e.getMessage();
                String errorMessage = e.getMessage();
                
                if (errorMessage != null) {
                    if (errorMessage.contains("NoSuchKey") || errorMessage.contains("404")) {
                        errorMsg = "File not found in R2 storage";
                    } else if (errorMessage.contains("Access Denied") || errorMessage.contains("403")) {
                        errorMsg = "Access denied. Check R2 credentials in r2_config.xml";
                    } else if (errorMessage.contains("bucket")) {
                        errorMsg = "Bucket not found. Check bucket name in r2_config.xml";
                    }
                }
                
                resultCallback.onError(errorMsg);
            }
        });
    }

    /**
     * Download bytes from R2 with AWS Signature V4
     */
    private byte[] downloadBytesFromR2(String objectKey) throws Exception {
        String host = accountId + ".r2.cloudflarestorage.com";
        String url = endpointUrl + "/" + bucketName + "/" + urlEncode(objectKey, false);
        
        // Empty payload hash for GET
        String contentSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"; // SHA256 of empty string
        
        // Current timestamp
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String amzDate = dateFormat.format(new Date());
        String dateStamp = amzDate.substring(0, 8);
        
        // Build canonical request
        String method = "GET";
        String canonicalUri = "/" + bucketName + "/" + urlEncode(objectKey, false);
        String canonicalQueryString = "";
        
        String canonicalHeaders = 
                "host:" + host + "\n" +
                "x-amz-content-sha256:" + contentSha256 + "\n" +
                "x-amz-date:" + amzDate + "\n";
        
        String signedHeaders = "host;x-amz-content-sha256;x-amz-date";
        
        String canonicalRequest = method + "\n" +
                canonicalUri + "\n" +
                canonicalQueryString + "\n" +
                canonicalHeaders + "\n" +
                signedHeaders + "\n" +
                contentSha256;
        
        // String to sign
        String algorithm = "AWS4-HMAC-SHA256";
        String credentialScope = dateStamp + "/" + region + "/" + service + "/aws4_request";
        String stringToSign = algorithm + "\n" +
                amzDate + "\n" +
                credentialScope + "\n" +
                sha256Hex(canonicalRequest.getBytes(StandardCharsets.UTF_8));
        
        // Calculate signature
        byte[] signingKey = getSignatureKey(secretAccessKey, dateStamp, region, service);
        String signature = hmacSha256Hex(signingKey, stringToSign);
        
        // Authorization header
        String authorization = algorithm + " " +
                "Credential=" + accessKeyId + "/" + credentialScope + ", " +
                "SignedHeaders=" + signedHeaders + ", " +
                "Signature=" + signature;
        
        // Build request
        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Host", host)
                .addHeader("x-amz-content-sha256", contentSha256)
                .addHeader("x-amz-date", amzDate)
                .addHeader("Authorization", authorization)
                .build();
        
        // Execute request
        try (Response response = httpClient.newCall(request).execute()) {
            int code = response.code();
            
            if (code != 200) {
                String errorBody = response.body() != null ? response.body().string() : "";
                throw new Exception("R2 download failed with code " + code + ": " + errorBody);
            }
            
            if (response.body() == null) {
                throw new Exception("R2 download returned empty body");
            }
            
            return response.body().bytes();
        }
    }

    /**
     * Fetch file list from local Room database.
     * Note: We use local database as the source of truth since R2 doesn't provide
     * a convenient list API. Files are added to local DB after successful upload.
     */
    public void fetchFileList(String userId, ICloudCallback<List<FileMetadata>> callback) {
        Log.d(TAG, "=== FETCH FILE LIST START ===");
        Log.d(TAG, "User ID: " + userId);
        
        if (userId == null || userId.isEmpty()) {
            Log.e(TAG, "Invalid user ID");
            callback.onError("User not authenticated");
            return;
        }
        
        executor.execute(() -> {
            try {
                Log.d(TAG, "Querying local database for user files...");
                List<FileMetadata> files = AppDatabase.getInstance(context)
                        .fileMetadataDao().getByUserId(userId);
                Log.d(TAG, "Found " + files.size() + " files in local database for user: " + userId);
                
                if (!files.isEmpty()) {
                    for (FileMetadata file : files) {
                        Log.d(TAG, "  - " + file.getOriginalFileName() + " (" + file.getFileSize() + " bytes)");
                    }
                }
                
                Log.d(TAG, "=== FETCH FILE LIST COMPLETE ===");
                callback.onSuccess(files);
            } catch (Exception e) {
                Log.e(TAG, "Error fetching file list: " + e.getMessage(), e);
                callback.onError("Failed to load files: " + e.getMessage());
            }
        });
    }

    /**
     * Delete file from R2 and local database.
     */
    public void deleteFile(FileMetadata meta, ICloudCallback<Void> callback) {
        Log.d(TAG, "=== DELETE START ===");
        Log.d(TAG, "File: " + meta.getOriginalFileName());
        Log.d(TAG, "File ID: " + meta.getFileId());
        Log.d(TAG, "R2 Path: " + meta.getEncryptedFilePath());
        
        if (httpClient == null) {
            Log.e(TAG, "R2 storage not initialized");
            callback.onError("R2 storage not available. Check r2_config.xml");
            return;
        }
        
        final String userId = getUserId();
        if (userId == null || !userId.equals(meta.getOwnerUserId())) {
            Log.e(TAG, "Authorization failed. User ID: " + userId + ", File owner: " + meta.getOwnerUserId());
            callback.onError("Not authorized to delete this file");
            return;
        }
        
        executor.execute(() -> {
            try {
                Log.d(TAG, "Step 1: Deleting file from Cloudflare R2...");
                Log.d(TAG, "Bucket: " + bucketName + ", Key: " + meta.getEncryptedFilePath());
                
                // Delete from R2 using OkHttp
                deleteObjectFromR2(meta.getEncryptedFilePath());
                Log.d(TAG, "File deleted from R2 successfully");
                
                Log.d(TAG, "Step 2: Deleting file metadata from local database...");
                // Delete from local database
                AppDatabase.getInstance(context).fileMetadataDao().delete(meta.getFileId());
                Log.d(TAG, "File deleted from local database successfully");
                Log.d(TAG, "=== DELETE COMPLETE ===");
                
                callback.onSuccess(null);
            } catch (Exception e) {
                Log.e(TAG, "Error deleting file: " + e.getMessage(), e);
                
                String errorMsg = "Delete failed: " + e.getMessage();
                String errorMessage = e.getMessage();
                
                if (errorMessage != null) {
                    if (errorMessage.contains("NoSuchKey") || errorMessage.contains("404")) {
                        errorMsg = "File not found in R2 storage (may already be deleted)";
                        // Still try to delete from local DB
                        try {
                            AppDatabase.getInstance(context).fileMetadataDao().delete(meta.getFileId());
                            Log.d(TAG, "Removed file from local database even though R2 file was not found");
                        } catch (Exception dbError) {
                            Log.w(TAG, "Could not remove from local DB: " + dbError.getMessage());
                        }
                    } else if (errorMessage.contains("Access Denied") || errorMessage.contains("403")) {
                        errorMsg = "Access denied. Check R2 credentials in r2_config.xml";
                    }
                }
                
                callback.onError(errorMsg);
            }
        });
    }

    /**
     * Delete object from R2 with AWS Signature V4
     */
    private void deleteObjectFromR2(String objectKey) throws Exception {
        String host = accountId + ".r2.cloudflarestorage.com";
        String url = endpointUrl + "/" + bucketName + "/" + urlEncode(objectKey, false);
        
        String contentSha256 = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'", Locale.US);
        dateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String amzDate = dateFormat.format(new Date());
        String dateStamp = amzDate.substring(0, 8);
        
        String method = "DELETE";
        String canonicalUri = "/" + bucketName + "/" + urlEncode(objectKey, false);
        String canonicalQueryString = "";
        
        String canonicalHeaders = 
                "host:" + host + "\n" +
                "x-amz-content-sha256:" + contentSha256 + "\n" +
                "x-amz-date:" + amzDate + "\n";
        
        String signedHeaders = "host;x-amz-content-sha256;x-amz-date";
        
        String canonicalRequest = method + "\n" +
                canonicalUri + "\n" +
                canonicalQueryString + "\n" +
                canonicalHeaders + "\n" +
                signedHeaders + "\n" +
                contentSha256;
        
        String algorithm = "AWS4-HMAC-SHA256";
        String credentialScope = dateStamp + "/" + region + "/" + service + "/aws4_request";
        String stringToSign = algorithm + "\n" +
                amzDate + "\n" +
                credentialScope + "\n" +
                sha256Hex(canonicalRequest.getBytes(StandardCharsets.UTF_8));
        
        byte[] signingKey = getSignatureKey(secretAccessKey, dateStamp, region, service);
        String signature = hmacSha256Hex(signingKey, stringToSign);
        
        String authorization = algorithm + " " +
                "Credential=" + accessKeyId + "/" + credentialScope + ", " +
                "SignedHeaders=" + signedHeaders + ", " +
                "Signature=" + signature;
        
        Request request = new Request.Builder()
                .url(url)
                .delete()
                .addHeader("Host", host)
                .addHeader("x-amz-content-sha256", contentSha256)
                .addHeader("x-amz-date", amzDate)
                .addHeader("Authorization", authorization)
                .build();
        
        try (Response response = httpClient.newCall(request).execute()) {
            int code = response.code();
            
            if (code != 200 && code != 204 && code != 404) {
                String errorBody = response.body() != null ? response.body().string() : "";
                throw new Exception("R2 delete failed with code " + code + ": " + errorBody);
            }
            
            Log.i(TAG, "R2 delete successful: " + objectKey);
        }
    }

    private String getUserId() {
        // Get user ID from SimpleAuthManager
        try {
            com.safecloud.app.auth.SimpleAuthManager auth = new com.safecloud.app.auth.SimpleAuthManager(context);
            com.safecloud.app.auth.User user = auth.getCurrentUser();
            return user != null ? user.getUserId() : null;
        } catch (Exception e) {
            Log.e(TAG, "Failed to get user ID: " + e.getMessage());
            return null;
        }
    }

    // ==================== AWS SIGNATURE V4 HELPERS ====================

    private String sha256Hex(byte[] data) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        return bytesToHex(hash);
    }

    private byte[] hmacSha256(byte[] key, String data) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
    }

    private String hmacSha256Hex(byte[] key, String data) throws Exception {
        return bytesToHex(hmacSha256(key, data));
    }

    private byte[] getSignatureKey(String key, String dateStamp, String regionName, String serviceName) throws Exception {
        byte[] kSecret = ("AWS4" + key).getBytes(StandardCharsets.UTF_8);
        byte[] kDate = hmacSha256(kSecret, dateStamp);
        byte[] kRegion = hmacSha256(kDate, regionName);
        byte[] kService = hmacSha256(kRegion, serviceName);
        return hmacSha256(kService, "aws4_request");
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private String urlEncode(String value, boolean encodeSlash) {
        try {
            String encoded = URLEncoder.encode(value, "UTF-8")
                    .replace("+", "%20")
                    .replace("*", "%2A")
                    .replace("%7E", "~");
            
            if (!encodeSlash) {
                encoded = encoded.replace("%2F", "/");
            }
            
            return encoded;
        } catch (Exception e) {
            return value;
        }
    }

    /**
     * Shutdown executor service
     */
    public void shutdown() {
        if (executor != null) {
            executor.shutdown();
            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
            }
        }
    }

    public interface IUploadProgressCallback {
        void onProgress(int percent);
    }

    public interface ICloudCallback<T> {
        void onSuccess(T result);
        void onError(String message);
    }
}
