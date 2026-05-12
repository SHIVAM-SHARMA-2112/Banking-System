package util;

import java.util.regex.Pattern;

/**
 * Input validation utility for the banking system.
 * All validation methods return boolean and never throw exceptions for invalid input.
 */
public class Validator {
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9]{10,15}$");
    private static final Pattern ACCOUNT_NUMBER_PATTERN = Pattern.compile("^[0-9]{6,20}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9 _.-]{3,50}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validator() {
        // Prevent instantiation
    }

    /**
     * Validates account number format.
     * Account numbers must be numeric, 6-20 digits.
     */
    public static boolean isValidAccountNumber(String accountNumber) {
        if (accountNumber == null) return false;
        return ACCOUNT_NUMBER_PATTERN.matcher(accountNumber).matches();
    }

    /**
     * Validates username format.
     * Usernames must be alphanumeric with underscores, 3-50 characters.
     */
    public static boolean isValidUserName(String userName) {
        if (userName == null) return false;
        return USERNAME_PATTERN.matcher(userName).matches();
    }

    /**
     * Validates phone number format.
     * Phone numbers must be numeric, 10-15 digits.
     */
    public static boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null) return false;
        return PHONE_PATTERN.matcher(phoneNumber).matches();
    }

    /**
     * Validates email format (if provided).
     * Email is optional but must match pattern if provided.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) return true; // optional
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates that amount is positive and not zero.
     */
    public static boolean isValidAmount(Double amount) {
        return amount != null && amount > 0;
    }

    /**
     * Validates that amount is positive and within a reasonable range.
     * For large transactions, adjust max accordingly.
     */
    public static boolean isValidAmount(Double amount, Double min, Double max) {
        if (amount == null) return false;
        if (amount <= 0) return false;
        if (min != null && amount < min) return false;
        if (max != null && amount > max) return false;
        return true;
    }

    /**
     * Checks if a string is not null and not empty after trimming.
     */
    public static boolean isNotBlank(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Checks if a string is blank.
     */
    public static boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }

    /**
     * Sanitizes a string to prevent XSS by escaping HTML special characters.
     * Use before outputting unescaped user input.
     */
    public static String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
}
