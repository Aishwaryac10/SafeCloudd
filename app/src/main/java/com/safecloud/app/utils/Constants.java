package com.safecloud.app.utils;

/**
 * Application-wide constants.
 */
public final class Constants {

    public static final String PREFS_NAME = "SafeCloudPrefs";
    public static final String KEY_LOGGED_IN = "logged_in";
    public static final String KEY_USER_ID = "user_id";
    public static final String KEY_USER_EMAIL = "user_email";

    /** Firebase Storage base path: safecloud/{userId}/{fileId}.enc */
    public static final String STORAGE_BASE = "safecloud";
    /** Firestore collection name for file metadata */
    public static final String FIRESTORE_FILES = "user_files";

    /** Encryption version for metadata */
    public static final int ENCRYPTION_VERSION = 1;

    /** Android Keystore alias for ECC key pair */
    public static final String KEYSTORE_ALIAS = "SafeCloud_ECC_Key";

    /** AES-256 key size in bytes */
    public static final int AES_KEY_SIZE = 32;
    public static final int GCM_IV_LENGTH = 12;
    public static final int GCM_TAG_LENGTH = 128;

    private Constants() {}
}
