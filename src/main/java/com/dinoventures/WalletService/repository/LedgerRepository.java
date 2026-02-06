package com.dinoventures.WalletService.repository;

import com.dinoventures.WalletService.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository

public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {

    @Query(value = """
        SELECT COALESCE(SUM(
            CASE
                WHEN entry_type = 'CREDIT' THEN amount
                ELSE -amount
            END
        ), 0)
        FROM ledger_entries
        WHERE wallet_id = :walletId
    """, nativeQuery = true)
    long getBalance(Long walletId);

    @Modifying
    @Query(value = """
        INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
        VALUES (:walletId, :txId, :amount, 'DEBIT')
    """, nativeQuery = true)
    void debit(Long walletId, Long txId, long amount);

    @Modifying
    @Query(value = """
        INSERT INTO ledger_entries (wallet_id, transaction_id, amount, entry_type)
        VALUES (:walletId, :txId, :amount, 'CREDIT')
    """, nativeQuery = true)
    void credit(Long walletId, Long txId, long amount);
}
