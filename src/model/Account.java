package model;

import java.math.BigDecimal;

/**
 * Account model representing a bank account.
 * This is a lightweight DTO for view purposes, containing minimal account info.
 */
public class Account {
    private String accountNumber;
    private String userName;
    private BigDecimal balance;

    public Account() {
    }

    public Account(String accountNumber, String userName, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.userName = userName;
        this.balance = balance;
    }

    // Getters and Setters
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

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
