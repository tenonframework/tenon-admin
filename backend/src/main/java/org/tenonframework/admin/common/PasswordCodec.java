package org.tenonframework.admin.common;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.UUID;

/**
 * Password codec used by the migrated admin backend.
 *
 * <p>New passwords are stored as {@code $SHA256$salt$hex}. Legacy passwords created by the
 * original shiro project (AES/ECB with a username-derived key) are still accepted so an
 * existing shiro database can be reused without resetting every account.</p>
 */
public final class PasswordCodec {

    private static final String LEGACY_SECURITY_KEY = "929123f8f17944e8b0a531045453e1f1";
    private static final String PREFIX = "$SHA256$";

    private PasswordCodec() {
    }

    /**
     * Hashes a clear-text password with a random salt.
     */
    public static String encode(String rawPassword) {
        String salt = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        return PREFIX + salt + "$" + sha256Hex(salt + rawPassword);
    }

    /**
     * Checks a clear-text password against a stored value, accepting both new and legacy formats.
     *
     * @param rawPassword the password supplied by the user
     * @param stored the stored credential
     * @param username the account name (used as the legacy AES salt)
     * @return true when the password matches
     */
    public static boolean matches(String rawPassword, String stored, String username) {
        if (rawPassword == null || stored == null || stored.isEmpty()) {
            return false;
        }
        if (stored.startsWith(PREFIX)) {
            int last = stored.lastIndexOf('$');
            if (last < PREFIX.length()) {
                return false;
            }
            String salt = stored.substring(PREFIX.length(), last);
            String expected = stored.substring(last + 1);
            String actual = sha256Hex(salt + rawPassword);
            return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                    actual.getBytes(StandardCharsets.UTF_8));
        }
        try {
            String legacyKey = md5Hex(username + LEGACY_SECURITY_KEY);
            return rawPassword.equals(legacyAesDecrypt(stored, legacyKey));
        } catch (Exception e) {
            return false;
        }
    }

    private static String sha256Hex(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(input.getBytes(StandardCharsets.UTF_8));
            return hex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static String md5Hex(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5")
                    .digest(input.getBytes(StandardCharsets.UTF_8));
            return hex(digest).toUpperCase();
        } catch (Exception e) {
            throw new IllegalStateException("MD5 not available", e);
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >>> 4) & 0xf, 16));
            sb.append(Character.forDigit(b & 0xf, 16));
        }
        return sb.toString();
    }

    private static String legacyAesDecrypt(String encrypted, String password) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
        cipher.init(Cipher.DECRYPT_MODE, legacyKey(password));
        byte[] plain = cipher.doFinal(Base64.getDecoder().decode(encrypted));
        return new String(plain, StandardCharsets.UTF_8);
    }

    private static SecretKeySpec legacyKey(String password) throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance("AES");
        SecureRandom random = SecureRandom.getInstance("SHA1PRNG");
        random.setSeed(password.getBytes(StandardCharsets.UTF_8));
        generator.init(128, random);
        SecretKey key = generator.generateKey();
        return new SecretKeySpec(key.getEncoded(), "AES");
    }
}
