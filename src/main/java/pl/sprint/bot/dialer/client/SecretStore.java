package pl.sprint.bot.dialer.client;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Encrypts and decrypts locally remembered secrets using AES-256-GCM
 * with a key derived from the current OS user environment.
 */
public final class SecretStore {

    private static final Logger logger = LoggerFactory.getLogger(SecretStore.class);
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;
    private static final String APP_PEPPER = "SprintBotDialer-2026-SecretStore";

    private SecretStore() {
    }

    /**
     * Encrypts a character array into a Base64-encoded IV + ciphertext payload.
     */
    public static String encrypt(char[] secret) {
        if (secret == null || secret.length == 0) {
            return "";
        }
        return encrypt(new String(secret));
    }

    /**
     * Encrypts a plaintext string into a Base64-encoded IV + ciphertext payload.
     */
    public static String encrypt(String plaintext) {
        if (plaintext == null || plaintext.isEmpty()) {
            return "";
        }
        try {
            byte[] iv = new byte[IV_LENGTH_BYTES];
            new SecureRandom().nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] cipherBytes = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

            ByteBuffer buffer = ByteBuffer.allocate(iv.length + cipherBytes.length);
            buffer.put(iv);
            buffer.put(cipherBytes);
            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (Exception ex) {
            logger.error("Failed to encrypt secret", ex);
            return "";
        }
    }

    /**
     * Decrypts a Base64-encoded IV + ciphertext payload back to plaintext.
     */
    public static String decrypt(String encryptedPayload) {
        if (encryptedPayload == null || encryptedPayload.isEmpty()) {
            return "";
        }
        try {
            byte[] decoded = Base64.getDecoder().decode(encryptedPayload);
            if (decoded.length <= IV_LENGTH_BYTES) {
                return "";
            }

            ByteBuffer buffer = ByteBuffer.wrap(decoded);
            byte[] iv = new byte[IV_LENGTH_BYTES];
            buffer.get(iv);
            byte[] cipherBytes = new byte[buffer.remaining()];
            buffer.get(cipherBytes);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(), new GCMParameterSpec(TAG_LENGTH_BITS, iv));
            byte[] plainBytes = cipher.doFinal(cipherBytes);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            logger.warn("Failed to decrypt stored secret (it may belong to another user/environment)");
            return "";
        }
    }

    private static SecretKey deriveKey() throws Exception {
        String material = APP_PEPPER
                + "|" + System.getProperty("user.name", "")
                + "|" + System.getProperty("user.home", "")
                + "|" + System.getProperty("os.name", "");
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] keyBytes = digest.digest(material.getBytes(StandardCharsets.UTF_8));
        return new SecretKeySpec(keyBytes, "AES");
    }
}
