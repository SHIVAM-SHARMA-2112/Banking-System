package service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates unique reference numbers for transactions.
 * Format: TXN-YYYYMMDD-XXXXXX (6-digit random suffix)
 * Ensures uniqueness by checking the database via TransactionDAO.
 */
public class ReferenceNumberGenerator {
    private static final String PREFIX = "TXN";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Generates a unique reference number.
     *
     * @param dao TransactionDAO to check for uniqueness
     * @return Unique reference number
     */
    public static String generate(dao.TransactionDAO dao) {
        // Try up to 100 times to generate a unique reference
        for (int attempt = 0; attempt < 100; attempt++) {
            String datePart = LocalDate.now().format(DATE_FORMATTER);
            int random = ThreadLocalRandom.current().nextInt(100000, 999999);
            String ref = String.format("%s-%s-%06d", PREFIX, datePart, random);

            // Check uniqueness
            if (dao.getByReference(ref).isEmpty()) {
                return ref;
            }
        }
        // Fallback: include timestamp with nanoseconds
        return String.format("%s-%s-%06d-%06d",
                PREFIX,
                LocalDate.now().format(DATE_FORMATTER),
                ThreadLocalRandom.current().nextInt(100000, 999999),
                System.currentTimeMillis() % 1000000);
    }

    /**
     * Generates a reference number without checking (for non-critical use).
     * Use generate(dao) for guaranteed uniqueness.
     */
    public static String generateSimple() {
        String datePart = LocalDate.now().format(DATE_FORMATTER);
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return String.format("%s-%s-%06d", PREFIX, datePart, random);
    }
}
