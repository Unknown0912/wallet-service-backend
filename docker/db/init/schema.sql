-- =========================
-- Database
-- =========================
CREATE DATABASE IF NOT EXISTS wallet_service
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE wallet_service;

-- =========================
-- Users
-- =========================
CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =========================
-- Assets (Gold, Diamonds, etc.)
-- =========================
CREATE TABLE assets (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =========================
-- Wallets (1 per user per asset)
-- =========================
CREATE TABLE wallets (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  UNIQUE KEY uq_user_asset (user_id, asset_id),

  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (asset_id) REFERENCES assets(id)
) ENGINE=InnoDB;

-- =========================
-- Transactions (Idempotency)
-- =========================
CREATE TABLE transactions (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  idempotency_key VARCHAR(64) NOT NULL UNIQUE,
  type ENUM('TOPUP', 'BONUS', 'SPEND') NOT NULL,
  status ENUM('SUCCESS', 'FAILED') NOT NULL,
  processed BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =========================
-- Ledger Entries (Core)
-- =========================
CREATE TABLE ledger_entries (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  wallet_id BIGINT NOT NULL,
  transaction_id BIGINT NOT NULL,
  amount BIGINT NOT NULL,
  entry_type ENUM('CREDIT', 'DEBIT') NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  FOREIGN KEY (wallet_id) REFERENCES wallets(id),
  FOREIGN KEY (transaction_id) REFERENCES transactions(id),

  INDEX idx_wallet (wallet_id),
  INDEX idx_transaction (transaction_id)
) ENGINE=InnoDB;
