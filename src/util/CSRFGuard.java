package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * CSRF (Cross-Site Request Forgery) protection utility.
 * Generates and validates per-session CSRF tokens.
 */
public class CSRFGuard {
    private static final String CSRF_TOKEN_SESSION_KEY = "CSRF_TOKEN";
    private static final String CSRF_TOKEN_PARAM_NAME = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CSRFGuard() {
        // Prevent instantiation
    }

    /**
     * Generates a new CSRF token and stores it in the session.
     * Also stores the generation time for expiry checking.
     *
     * @param session The HTTP session
     * @return The generated token
     */
    public static String generateToken(HttpSession session) {
        byte[] tokenBytes = new byte[32];
        RANDOM.nextBytes(tokenBytes);
        String token = Base64.getEncoder().encodeToString(tokenBytes);

        // Store token in session with timestamp
        CsrfToken csrfToken = new CsrfToken(token, LocalDateTime.now());
        session.setAttribute(CSRF_TOKEN_SESSION_KEY, csrfToken);
        return token;
    }

    /**
     * Validates that the request contains a valid CSRF token.
     *
     * @param request The HTTP request
     * @return true if valid, false otherwise
     */
    public static boolean validateToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        CsrfToken sessionToken = (CsrfToken) session.getAttribute(CSRF_TOKEN_SESSION_KEY);
        if (sessionToken == null) {
            return false;
        }

        String requestToken = request.getParameter(CSRF_TOKEN_PARAM_NAME);
        if (requestToken == null) {
            return false;
        }

        // Check if token matches
        boolean matches = sessionToken.getToken().equals(requestToken);

        // Invalidate token after use to prevent reuse (optional)
        // We'll keep same token for session lifetime to simplify

        // Check expiry
        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(sessionToken.getCreatedAt(), now);
        int maxAge = Config.getCsrfTokenExpiryMinutes();
        if (minutes > maxAge) {
            return false;
        }

        return matches;
    }

    /**
     * Returns the CSRF token for the current session, generating a new one if needed.
     *
     * @param session The HTTP session
     * @return CSRF token string
     */
    public static String getOrCreateToken(HttpSession session) {
        CsrfToken existing = (CsrfToken) session.getAttribute(CSRF_TOKEN_SESSION_KEY);
        if (existing == null) {
            return generateToken(session);
        }
        // Check expiry
        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(existing.getCreatedAt(), now);
        int maxAge = Config.getCsrfTokenExpiryMinutes();
        if (minutes > maxAge) {
            // Regenerate
            return generateToken(session);
        }
        return existing.getToken();
    }

    public static String getTokenParameterName() {
        return CSRF_TOKEN_PARAM_NAME;
    }

    /**
     * Inner class to hold token and metadata.
     */
    private static class CsrfToken {
        private final String token;
        private final LocalDateTime createdAt;

        public CsrfToken(String token, LocalDateTime createdAt) {
            this.token = token;
            this.createdAt = createdAt;
        }

        public String getToken() {
            return token;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }
}
