package com.dravenchen.stocktap.auth;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Turns passwords into salted PBKDF2 hashes. Slow on purpose, so call it from a background thread. */
final class PasswordHasher {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    /**
     * More iterations make guessing slower, but logging in too. OWASP suggests 600,000 for this
     * algorithm, which took about two seconds on a fast emulator and would take longer on an older
     * phone. 200,000 keeps the wait short, and the database is in storage other apps cannot read.
     * Changing this number makes every existing password stop working.
     */
    private static final int ITERATIONS = 200_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    private PasswordHasher() {}

    /** A new random salt, so two users with the same password still get different hashes. */
    static String newSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    static String hash(String password, String salt) {
        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), Base64.getDecoder().decode(salt), ITERATIONS, KEY_BITS);
        try {
            byte[] key = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(key);
        } catch (GeneralSecurityException e) {
            // Every Android version this app supports includes the algorithm.
            throw new IllegalStateException(ALGORITHM + " is unavailable", e);
        } finally {
            spec.clearPassword();
        }
    }

    static boolean matches(String password, String salt, String expectedHash) {
        // isEqual takes the same time wherever the first difference is, so timing reveals nothing.
        return MessageDigest.isEqual(hash(password, salt).getBytes(), expectedHash.getBytes());
    }
}
