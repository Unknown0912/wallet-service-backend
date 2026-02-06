package com.dinoventures.WalletService.repository;

import com.dinoventures.WalletService.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByIdempotencyKey(String idempotencyKey);

    @Modifying
    @Query("""
        UPDATE Transaction t
        SET t.processed = true
        WHERE t.id = :txId
    """)
    void markProcessed(Long txId);
}
