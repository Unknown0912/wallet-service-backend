package com.dinoventures.WalletService.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dinoventures.WalletService.enums.EntryType;
import com.dinoventures.WalletService.enums.TransactionType;

import com.dinoventures.WalletService.exception.InsufficientBalanceException;
import com.dinoventures.WalletService.model.Wallet;
import com.dinoventures.WalletService.model.Transaction;
import com.dinoventures.WalletService.model.LedgerEntry;
import com.dinoventures.WalletService.repository.WalletRepository;
import com.dinoventures.WalletService.repository.TransactionRepository;
import com.dinoventures.WalletService.repository.LedgerRepository;

import java.time.Instant;
@Service
public class TransactionService {

    private final TransactionRepository repo;

    public TransactionService(TransactionRepository repo) {
        this.repo = repo;
    }

    public Transaction createIfNotExists(String key, TransactionType type) {
        return repo.findByIdempotencyKey(key)
                .orElseGet(() -> repo.save(new Transaction(key, type)));
    }

    public void markProcessed(Long txId) {
        repo.markProcessed(txId);
    }
}
