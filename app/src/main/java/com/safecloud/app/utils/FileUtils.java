package com.safecloud.app.utils;

import android.content.Context;
import android.net.Uri;
import android.provider.OpenableColumns;
import android.webkit.MimeTypeMap;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/**
 * File utility methods.
 */
public final class FileUtils {

    /**
     * Generate a unique file ID for cloud storage.
     */
    public static String generateFileId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * Get file extension from filename.
     */
    public static String getExtension(String fileName) {
        if (fileName == null) return "";
        int i = fileName.lastIndexOf('.');
        return i > 0 ? fileName.substring(i) : "";
    }

    /**
     * Get MIME type from filename.
     */
    public static String getMimeType(String fileName) {
        String ext = getExtension(fileName);
        if (ext.startsWith(".")) ext = ext.substring(1);
        String mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext);
        return mime != null ? mime : "application/octet-stream";
    }

    /**
     * Get display name for a content URI (e.g. from Storage Access Framework).
     */
    public static String getDisplayName(Context context, Uri uri) {
        try (android.database.Cursor c = context.getContentResolver()
                .query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) {
                    String n = c.getString(i);
                    if (n != null && !n.isEmpty()) return n;
                }
            }
        } catch (Exception ignored) {}
        String p = uri.getPath();
        if (p != null) {
            int slash = p.lastIndexOf('/');
            if (slash >= 0 && slash < p.length() - 1) return p.substring(slash + 1);
        }
        return "file.bin";
    }

    /**
     * Read all bytes from ContentResolver URI.
     */
    public static byte[] readUriToBytes(Context context, Uri uri) throws Exception {
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            if (in == null) throw new Exception("Cannot open URI: " + uri);
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    /**
     * Copy input stream to output stream.
     */
    public static long copy(InputStream in, OutputStream out) throws Exception {
        byte[] buf = new byte[8192];
        long total = 0;
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
            total += n;
        }
        return total;
    }

    private FileUtils() {}
}
