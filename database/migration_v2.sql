-- Banking System v2.0 Migration
-- Adds advanced features: PIN, transfers, limits, interest, scheduled transfers, audit log
-- Run this ONCE after v1.0 schema is working

-- ========================================
-- 1. ALTER existing tables
-- ========================================

-- Add new columns to users table
ALTER TABLE users ADD COLUMN pin_hash VARCHAR(255) NULL AFTER password_hash;
ALTER TABLE users ADD COLUMN daily_withdrawal_limit DECIMAL(15,2) DEFAULT 10000.00 AFTER balance;
ALTER TABLE users ADD COLUMN transaction_limit DECIMAL(15,2) DEFAULT 5000.00 AFTER daily_withdrawal_limit;
ALTER TABLE users ADD COLUMN interest_rate DECIMAL(5,4) DEFAULT 0.00 AFTER transaction_limit;
ALTER TABLE users ADD COLUMN email VARCHAR(255) NULL AFTER phone_number;
ALTER TABLE users ADD COLUMN is_active BOOLEAN DEFAULT TRUE AFTER role;
ALTER TABLE users ADD COLUMN password_reset_token VARCHAR(64) NULL AFTER email;
ALTER TABLE users ADD COLUMN password_reset_expires DATETIME NULL AFTER password_reset_token;
-- Note: PIN is mandatory, so we'll enforce at application layer

-- Enhance transactions table with additional metadata
ALTER TABLE transactions ADD COLUMN category VARCHAR(50) NULL AFTER description;
ALTER TABLE transactions ADD COLUMN reference_number VARCHAR(50) NULL AFTER category;
ALTER TABLE transactions ADD COLUMN related_account VARCHAR(20) NULL AFTER reference_number;
ALTER TABLE transactions ADD COLUMN notes TEXT NULL AFTER related_account;
ALTER TABLE transactions ADD COLUMN ip_address VARCHAR(45) NULL AFTER notes;
ALTER TABLE transactions ADD COLUMN user_agent TEXT NULL AFTER ip_address;
-- Index for reference number lookups
CREATE INDEX idx_transactions_reference ON transactions(reference_number);

-- ========================================
-- 2. CREATE new tables
-- ========================================

-- Admin audit log (immutable)
CREATE TABLE IF NOT EXISTS admin_audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id INT NULL,
    admin_name VARCHAR(50) NOT NULL,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(20) NOT NULL,
    target_id VARCHAR(50) NOT NULL,
    details TEXT NULL,
    ip_address VARCHAR(45) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES admin_info(Admin_ID) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_audit_admin ON admin_audit_log(admin_id);
CREATE INDEX idx_audit_action ON admin_audit_log(action);
CREATE INDEX idx_audit_created ON admin_audit_log(created_at);

-- Scheduled transfers
CREATE TABLE IF NOT EXISTS scheduled_transfers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    from_account VARCHAR(20) NOT NULL,
    to_account VARCHAR(20) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    frequency ENUM('DAILY','WEEKLY','MONTHLY','CUSTOM') NOT NULL DEFAULT 'MONTHLY',
    next_execution DATE NOT NULL,
    description VARCHAR(255) NULL,
    is_active BOOLEAN DEFAULT TRUE,
    last_executed DATETIME NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (from_account) REFERENCES users(account_number) ON DELETE CASCADE,
    FOREIGN KEY (to_account) REFERENCES users(account_number) ON DELETE CASCADE,
    CHECK (from_account <> to_account)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE INDEX idx_scheduled_next ON scheduled_transfers(next_execution, is_active);
CREATE INDEX idx_scheduled_from ON scheduled_transfers(from_account);
CREATE INDEX idx_scheduled_to ON scheduled_transfers(to_account);

-- ========================================
-- 3. INSERT default categories (system-provided)
-- ========================================

-- This is optional; we can manage categories as free text or via separate table
-- For now, we'll rely on application-level defaults, not a separate table
-- Because user can type custom categories

-- ========================================
-- Done
-- ========================================
-- Note: If you need to rollback, drop the new columns/tables manually
