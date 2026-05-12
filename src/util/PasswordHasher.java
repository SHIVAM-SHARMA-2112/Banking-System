package util;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Password hashing utility using PBKDF2 with HMAC-SHA256.
 * Provides secure password storage with salt.
 *
 * Hash format: PBKDF2$iterations$salt$hash
 * Example: PBKDF2$65536$SALT_BASE64$HASH_BASE64
 */
public class PasswordHasher {
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_LENGTH = 16; // 16 bytes = 128 bits
    private static final int HASH_LENGTH = 32; // 32 bytes = 256 bits
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordHasher() {
        // Prevent instantiation
    }

    /**
     * Hashes a plaintext password.
     *
     * @param password The plaintext password
     * @return Hashed password string in format: PBKDF2$iterations$salt$hash
     */
    public static String hashPassword(String password) {
        try {
            // Get iterations from config, default 65536
            int iterations = Config.getInt("security.bcrypt.strength", 12);
            // Map BCrypt strength 12 to PBKDF2 iterations: roughly 2^(12+6) = 262144? Actually BCrypt strength is log2 rounds.
            // But to keep simple, if we get 12, we'll use 65536 (2^16) as a reasonable number. Let's just use 65536 directly.
            int pbkdf2Iterations = 65536;

            // Generate random salt
            byte[] salt = new byte[SALT_LENGTH];
            RANDOM.nextBytes(salt);

            // Hash the password
            byte[] hash = pbkdf2(password.toCharArray(), salt, pbkdf2Iterations);

            // Encode to storage format
            String iterationsStr = Integer.toString(pbkdf2Iterations);
            String saltB64 = Base64.getEncoder().encodeToString(salt);
            String hashB64 = Base64.getEncoder().encodeToString(hash);

            return "PBKDF2$" + iterationsStr + "$" + saltB64 + "$" + hashB64;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Password hashing failed", e);
        }
    }

    /**
     * Verifies a plaintext password against a stored hash.
     *
     * @param password The plaintext password to verify
     * @param storedHash The stored hash (from database)
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHash) {
        if (storedHash == null || !storedHash.startsWith("PBKDF2$")) {
            // If hash doesn't match our format, assume it's old plaintext (for migration) or invalid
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

            byte[] testHash = pbkdf2(password.toCharArray(), salt, iterations);

            // Compare hashes in constant time to prevent timing attacks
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

    /**
     * Checks if a stored hash needs rehashing (e.g., if algorithm changed or iterations increased).
     * Currently, we always use same iterations, so this returns false.
     *
     * @param storedHash The stored hash
     * @return true if hash should be updated
     */
    public static boolean needsRehashing(String storedHash) {
        if (storedHash == null || !storedHash.startsWith("PBKDF2$")) {
            return true; // Old plaintext or unknown format needs rehashing
        }
        String[] parts = storedHash.split("\\$");
        if (parts.length != 4) return true;
        int storedIterations = Integer.parseInt(parts[1]);
        int currentIterations = 65536;
        return storedIterations < currentIterations;
    }
}
