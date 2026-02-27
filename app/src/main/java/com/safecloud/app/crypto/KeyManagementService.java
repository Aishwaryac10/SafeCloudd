package com.safecloud.app.crypto;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import com.safecloud.app.utils.Constants;

import java.nio.ByteBuffer;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.ECGenParameterSpec;

import javax.crypto.Cipher;
import javax.crypto.KeyAgreement;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/**
 * ECC key management using Android Keystore. Hybrid encryption: AES key
 * wrapped with ECDH-derived key. Private key never leaves Keystore.
 */
public class KeyManagementService implements IKeyManagementService {

    private static final String ANDROID_KEYSTORE = "AndroidKeyStore";
    private static final String EC_CURVE = "secp256r1";
    private static final int GCM_IV_LEN = 12;
    private static final int GCM_TAG_LEN = 128;
    private static final int AES_KEY_LEN = 32;

    private final Context context;
    private final SecureRandom rng = new SecureRandom();

    public KeyManagementService(Context context) {
        this.context = context.getApplicationContext();
    }

    private String keystoreAlias(String userId) {
        return Constants.KEYSTORE_ALIAS + "_" + userId;
    }

    @Override
    public void ensureKeyPairForUser(String userId) throws CryptoException {
        String alias = keystoreAlias(userId);
        try {
            KeyStore ks = KeyStore.getInstance(ANDROID_KEYSTORE);
            ks.load(null);
            if (ks.containsAlias(alias)) return;

            KeyPairGenerator kpg = KeyPairGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_EC, ANDROID_KEYSTORE);
            kpg.initialize(new KeyGenParameterSpec.Builder(alias,
                    KeyProperties.PURPOSE_AGREE_KEY)
                    .setAlgorithmParameterSpec(new ECGenParameterSpec(EC_CURVE))
                    .setDigests(KeyProperties.DIGEST_SHA256)
                    .build());
            kpg.generateKeyPair();
        } catch (Exception e) {
            throw new CryptoException("Key pair creation failed", e);
        }
    }

    @Override
    public PublicKey getPublicKey(String userId) throws CryptoException {
        try {
            KeyStore ks = KeyStore.getInstance(ANDROID_KEYSTORE);
            ks.load(null);
            KeyStore.Entry e = ks.getEntry(keystoreAlias(userId), null);
            if (!(e instanceof KeyStore.PrivateKeyEntry)) throw new CryptoException("No key for user");
            return ((KeyStore.PrivateKeyEntry) e).getCertificate().getPublicKey();
        } catch (Exception ex) {
            throw new CryptoException("Get public key failed", ex);
        }
    }

    @Override
    public byte[] encryptAESKey(byte[] aesKey, String userId) throws CryptoException {
        try {
            ensureKeyPairForUser(userId);
            java.security.KeyPairGenerator kpg = java.security.KeyPairGenerator.getInstance("EC");
            kpg.initialize(new ECGenParameterSpec(EC_CURVE), rng);
            KeyPair ephemeral = kpg.generateKeyPair();
            PublicKey userPublic = getPublicKey(userId);

            KeyAgreement ka = KeyAgreement.getInstance("ECDH");
            ka.init(ephemeral.getPrivate());
            ka.doPhase(userPublic, true);
            byte[] shared = ka.generateSecret();
            byte[] wrapKey = MessageDigest.getInstance("SHA-256").digest(shared);
            if (wrapKey.length > AES_KEY_LEN) {
                byte[] truncated = new byte[AES_KEY_LEN];
                System.arraycopy(wrapKey, 0, truncated, 0, AES_KEY_LEN);
                wrapKey = truncated;
            }

            byte[] iv = new byte[GCM_IV_LEN];
            rng.nextBytes(iv);
            SecretKeySpec sk = new SecretKeySpec(wrapKey, "AES");
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, sk, new GCMParameterSpec(GCM_TAG_LEN, iv));
            byte[] encrypted = c.doFinal(aesKey);

            byte[] pubEnc = ephemeral.getPublic().getEncoded();
            ByteBuffer buf = ByteBuffer.allocate(4 + pubEnc.length + iv.length + encrypted.length);
            buf.putInt(pubEnc.length);
            buf.put(pubEnc);
            buf.put(iv);
            buf.put(encrypted);
            return buf.array();
        } catch (Exception e) {
            throw new CryptoException("Encrypt AES key failed", e);
        }
    }

    @Override
    public byte[] decryptAESKey(byte[] wrapped, String userId) throws CryptoException {
        try {
            ByteBuffer buf = ByteBuffer.wrap(wrapped);
            int pubLen = buf.getInt();
            byte[] pubEnc = new byte[pubLen];
            buf.get(pubEnc);
            byte[] iv = new byte[GCM_IV_LEN];
            buf.get(iv);
            byte[] encrypted = new byte[buf.remaining()];
            buf.get(encrypted);

            java.security.spec.X509EncodedKeySpec spec = new java.security.spec.X509EncodedKeySpec(pubEnc);
            java.security.KeyFactory kf = java.security.KeyFactory.getInstance("EC");
            PublicKey ephemeralPublic = kf.generatePublic(spec);

            KeyAgreement ka = KeyAgreement.getInstance("ECDH");
            ka.init(getPrivateKey(userId));
            ka.doPhase(ephemeralPublic, true);
            byte[] shared = ka.generateSecret();
            byte[] wrapKey = MessageDigest.getInstance("SHA-256").digest(shared);
            if (wrapKey.length > AES_KEY_LEN) {
                byte[] truncated = new byte[AES_KEY_LEN];
                System.arraycopy(wrapKey, 0, truncated, 0, AES_KEY_LEN);
                wrapKey = truncated;
            }

            SecretKeySpec sk = new SecretKeySpec(wrapKey, "AES");
            Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
            c.init(Cipher.DECRYPT_MODE, sk, new GCMParameterSpec(GCM_TAG_LEN, iv));
            return c.doFinal(encrypted);
        } catch (Exception e) {
            throw new CryptoException("Decrypt AES key failed", e);
        }
    }

    private java.security.PrivateKey getPrivateKey(String userId) throws Exception {
        KeyStore ks = KeyStore.getInstance(ANDROID_KEYSTORE);
        ks.load(null);
        KeyStore.Entry e = ks.getEntry(keystoreAlias(userId), null);
        if (!(e instanceof KeyStore.PrivateKeyEntry)) throw new CryptoException("No key for user");
        return ((KeyStore.PrivateKeyEntry) e).getPrivateKey();
    }
}
