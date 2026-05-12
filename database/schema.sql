-- Banking System Database Schema
-- Run this script to create the database and tables
-- It uses the database name 'banking' as specified in config.properties

-- Create database
CREATE DATABASE IF NOT EXISTS banking
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE banking;

-- Admin table
CREATE TABLE IF NOT EXISTS admin_info (
    Admin_ID INT AUTO_INCREMENT PRIMARY KEY,
    Admin_Name VARCHAR(50) UNIQUE NOT NULL,
    Admin_Password VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) UNIQUE NOT NULL,
    user_name VARCHAR(100) NOT NULL,
    phone_number VARCHAR(15) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    balance DECIMAL(15,2) DEFAULT 0.00,
    role ENUM('USER','ADMIN') DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_account_number (account_number)
) ENGINE=InnoDB;

-- Transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    type ENUM('DEPOSIT','WITHDRAW','TRANSFER') NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    balance_after DECIMAL(15,2) NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_transaction_account (account_number),
    INDEX idx_transaction_date (created_at),
    FOREIGN KEY (account_number) REFERENCES users(account_number) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- Note: To create an initial admin user, you need to insert a record with a properly hashed password.
-- Use the application's admin registration or manually generate a PBKDF2 hash.
