package util;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * PIN hashing utility using PBKDF2 with HMAC-SHA256.
 * PINs are numeric (4-8 digits), but we treat them as char arrays for hashing.
 *
 * Hash format: PIN$iterations$base64Salt$base64Hash
 * Uses lower iteration count than passwords for faster verification (10,000 vs 65,536).
 */
public class PinHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_LENGTH = 16; // 16 bytes = 128 bits
    private static final int HASH_LENGTH = 32; // 32 bytes = 256 bits
    private static final int ITERATIONS = 10000; // Faster than password hashing
    private static final SecureRandom RANDOM = new SecureRandom();

    private PinHasher() {
        // Prevent instantiation
    }

    /**
     * Hashes a PIN (numeric string).
     *
     * @param pin The PIN as plaintext (should be 4-8 digits)
     * @return Hashed PIN string in format: PIN$iterations$base64Salt$base64Hash
     */
    public static String hashPin(String pin) {
        if (pin == null) {
            throw new IllegalArgumentException("PIN cannot be null");
        }
        try {
            byte[] salt = new byte[SALT_LENGTH];
            RANDOM.nextBytes(salt);

            byte[] hash = pbkdf2(pin.toCharArray(), salt, ITERATIONS);

            String iterationsStr = Integer.toString(ITERATIONS);
            String saltB64 = Base64.getEncoder().encodeToString(salt);
            String hashB64 = Base64.getEncoder().encodeToString(hash);

            return "PIN$" + iterationsStr + "$" + saltB64 + "$" + hashB64;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("PIN hashing failed", e);
        }
    }

    /**
     * Verifies a PIN against a stored hash.
     *
     * @param pin The PIN to verify
     * @param storedHash The stored hash
     * @return true if PIN matches, false otherwise
     */
    public static boolean verifyPin(String pin, String storedHash) {
        if (storedHash == null || !storedHash.startsWith("PIN$")) {
            return false;
        }

        try {
            String[] parts = storedHash.split("\\$");
            if (parts.length != 4) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            byte[] testHash = pbkdf2(pin.toCharArray(), salt, iterations);

            // Constant-time comparison
            if (testHash.length != expectedHash.length) {
                return false;
            }
            int result = 0;
            for (int i = 0; i < testHash.length; i++) {
                result |= testHash[i] ^ expectedHash[i];
            }
            return result == 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        KeySpec spec = new PBEKeySpec(password, salt, iterations, HASH_LENGTH * 8);
        SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
        return factory.generateSecret(spec).getEncoded();
    }
}
