package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * User model representing a bank customer or admin.
 * Maps to 'users' table in the database.
 */
public class User {
    private int id;
    private String accountNumber;
    private String userName;
    private String phoneNumber;
    private String passwordHash;
    private String pinHash; // Mandatory PIN for transactions (PBKDF2 hash)
    private BigDecimal balance;
    private BigDecimal dailyWithdrawalLimit; // Max can withdraw per day
    private BigDecimal transactionLimit; // Max per single transaction
    private BigDecimal interestRate; // Annual interest rate (e.g., 0.05 for 5%)
    private String email; // For notifications/password reset
    private boolean isActive; // Account status
    private String role; // "USER" or "ADMIN"
    private LocalDateTime createdAt;

    public User() {
        this.balance = BigDecimal.ZERO;
        this.role = "USER";
        this.dailyWithdrawalLimit = BigDecimal.valueOf(10000.00);
        this.transactionLimit = BigDecimal.valueOf(5000.00);
        this.interestRate = BigDecimal.ZERO;
        this.isActive = true;
    }

    public User(String userName, String phoneNumber, String passwordHash) {
        this();
        this.userName = userName;
        this.phoneNumber = phoneNumber;
        this.passwordHash = passwordHash;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPinHash() {
        return pinHash;
    }

    public void setPinHash(String pinHash) {
        this.pinHash = pinHash;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getDailyWithdrawalLimit() {
        return dailyWithdrawalLimit;
    }

    public void setDailyWithdrawalLimit(BigDecimal dailyWithdrawalLimit) {
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
    }

    public BigDecimal getTransactionLimit() {
        return transactionLimit;
    }

    public void setTransactionLimit(BigDecimal transactionLimit) {
        this.transactionLimit = transactionLimit;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
