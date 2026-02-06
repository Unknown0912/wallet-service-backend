USE wallet_service;

-- =========================
-- Assets
-- =========================
INSERT INTO assets (name) VALUES
  ('Gold Coins'),
  ('Diamonds');

-- =========================
-- Users
-- =========================
INSERT INTO users (name) VALUES
  ('SYSTEM_TREASURY'),
  ('Alice'),
  ('Bob');

-- =========================
-- Wallets (1 per user per asset)
-- =========================
INSERT INTO wallets (user_id, asset_id)
SELECT u.id, a.id
FROM users u
CROSS JOIN assets a;

-- =====================================================
-- TRANSACTION 1: Seed SYSTEM with initial balances
-- =====================================================
INSERT INTO transactions (idempotency_key, type, status)
VALUES ('seed-system-initial', 'BONUS', 'SUCCESS');

-- SYSTEM gets 1,000,000 Gold Coins
INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 1000000, 'CREDIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-system-initial'
WHERE u.name = 'SYSTEM_TREASURY' AND a.name = 'Gold Coins';

-- SYSTEM gets 10,000 Diamonds
INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 10000, 'CREDIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-system-initial'
WHERE u.name = 'SYSTEM_TREASURY' AND a.name = 'Diamonds';

-- =====================================================
-- TRANSACTION 2: Bonus to Alice
-- =====================================================
INSERT INTO transactions (idempotency_key, type, status)
VALUES ('seed-alice-bonus', 'BONUS', 'SUCCESS');

-- SYSTEM → Alice (Gold 100)
INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 100, 'DEBIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-alice-bonus'
WHERE u.name = 'SYSTEM_TREASURY' AND a.name = 'Gold Coins';

INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 100, 'CREDIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-alice-bonus'
WHERE u.name = 'Alice' AND a.name = 'Gold Coins';

-- SYSTEM → Alice (Diamonds 10)
INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 10, 'DEBIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-alice-bonus'
WHERE u.name = 'SYSTEM_TREASURY' AND a.name = 'Diamonds';

INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 10, 'CREDIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-alice-bonus'
WHERE u.name = 'Alice' AND a.name = 'Diamonds';

-- =====================================================
-- TRANSACTION 3: Bonus to Bob
-- =====================================================
INSERT INTO transactions (idempotency_key, type, status)
VALUES ('seed-bob-bonus', 'BONUS', 'SUCCESS');

-- SYSTEM → Bob (Gold 50)
INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 50, 'DEBIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-bob-bonus'
WHERE u.name = 'SYSTEM_TREASURY' AND a.name = 'Gold Coins';

INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 50, 'CREDIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-bob-bonus'
WHERE u.name = 'Bob' AND a.name = 'Gold Coins';

-- SYSTEM → Bob (Diamonds 5)
INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 5, 'DEBIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-bob-bonus'
WHERE u.name = 'SYSTEM_TREASURY' AND a.name = 'Diamonds';

INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
SELECT w.id, t.id, 5, 'CREDIT'
FROM wallets w
JOIN users u ON w.user_id = u.id
JOIN assets a ON w.asset_id = a.id
JOIN transactions t ON t.idempotency_key = 'seed-bob-bonus'
WHERE u.name = 'Bob' AND a.name = 'Diamonds';
