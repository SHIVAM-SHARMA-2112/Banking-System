package service;

import dao.AccountDAO;
import dao.TransactionDAO;
import model.Transaction;
import model.User;
import util.Validator;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service layer for account operations.
 * Handles deposits, withdrawals, balance inquiries, and account management.
 */
public class AccountService {
    private static final AccountDAO accountDAO = new AccountDAO();
    private static final TransactionDAO transactionDAO = new TransactionDAO();

    /**
     * Deposits money into an account (simple version without category).
     * Note: For user-facing deposits with category, use TransactionService.recordDeposit.
     */
    public boolean deposit(String accountNumber, Double amount, String description) {
        if (!Validator.isValidAccountNumber(accountNumber) || !Validator.isValidAmount(amount)) {
            return false;
        }
        return accountDAO.deposit(accountNumber, amount);
    }

    /**
     * Withdraws money from an account (simple version without category).
     * Note: For user-facing withdrawals with category and limits, use TransactionService.recordWithdrawal.
     */
    public boolean withdraw(String accountNumber, Double amount, String description) {
        if (!Validator.isValidAccountNumber(accountNumber) || !Validator.isValidAmount(amount)) {
            return false;
        }
        return accountDAO.withdraw(accountNumber, amount);
    }

    /**
     * Gets account details (balance, user name, phone) for display.
     *
     * @param accountNumber Account number
     * @return User object (without password) or null
     */
    public User getAccountInfo(String accountNumber) {
        return accountDAO.findByAccountNumber(accountNumber);
    }

    /**
     * Gets the current balance for an account.
     *
     * @param accountNumber Account number
     * @return Balance, or null if account not found
     */
    public Double getBalance(String accountNumber) {
        return accountDAO.getBalance(accountNumber);
    }

    /**
     * Deletes an account (admin only).
     *
     * @param accountNumber Account number to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteAccount(String accountNumber) {
        return accountDAO.deleteAccount(accountNumber);
    }

    /**
     * Retrieves all user accounts (for admin view).
     *
     * @return List of users (without passwords)
     */
    public List<User> getAllUsers() {
        return accountDAO.getAllUsers();
    }

    /**
     * Gets total balance of all accounts combined.
     *
     * @return Total balance
     */
    public Double getTotalBankBalance() {
        return accountDAO.getTotalBankBalance();
    }

    // ===== New v2.0 methods =====

    /**
     * Updates user profile (email, phone).
     */
    public boolean updateUserProfile(String accountNumber, String email, String phoneNumber) {
        return accountDAO.updateUserProfile(accountNumber, email, phoneNumber);
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber, LocalDateTime startDate, LocalDateTime endDate, int limit, int offset) {
        return transactionDAO.getByAccount(accountNumber, startDate, endDate, limit, offset);
    }

    public int countTransactions(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
        return transactionDAO.countByAccount(accountNumber, startDate, endDate);
    }

    public boolean recordTransaction(Transaction tx) {
        return transactionDAO.insertTransaction(tx);
    }
}
