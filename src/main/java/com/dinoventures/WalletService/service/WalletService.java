package com.dinoventures.WalletService.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

import com.dinoventures.WalletService.enums.EntryType;
import com.dinoventures.WalletService.enums.TransactionType;
import com.dinoventures.WalletService.exception.InsufficientBalanceException;
import com.dinoventures.WalletService.model.Wallet;
import com.dinoventures.WalletService.model.Transaction;
import com.dinoventures.WalletService.model.LedgerEntry;
import com.dinoventures.WalletService.repository.WalletRepository;
import com.dinoventures.WalletService.repository.TransactionRepository;
import com.dinoventures.WalletService.repository.LedgerRepository;
import com.dinoventures.WalletService.dto.SpendRequest;
import com.dinoventures.WalletService.dto.BonusRequest;
import com.dinoventures.WalletService.dto.TopupRequest;
import com.dinoventures.WalletService.dto.BalanceResponse;


@Service
public class WalletService {

    private final WalletRepository walletRepo;
    private final LedgerRepository ledgerRepo;
    private final TransactionService transactionService;

    public WalletService(
            WalletRepository walletRepo,
            LedgerRepository ledgerRepo,
            TransactionService transactionService
    ) {
        this.walletRepo = walletRepo;
        this.ledgerRepo = ledgerRepo;
        this.transactionService = transactionService;
    }

    @Transactional
    public void spend(SpendRequest req) {

        // 1️⃣ Idempotency
        Transaction tx = transactionService.createIfNotExists(
                req.getIdempotencyKey(),
                TransactionType.SPEND
        );

        // If already processed → exit safely
        if (tx.isProcessed()) {
            return;
        }

        // 2️⃣ Resolve wallet IDs
        Long userWalletId =
                walletRepo.findUserWallet(req.getUserId(), req.getAsset());

        Long systemWalletId =
                walletRepo.findSystemWallet(req.getAsset());

        // 3️⃣ Lock wallets in fixed order (deadlock prevention)
        lockInOrder(userWalletId, systemWalletId);

        // 4️⃣ Balance check
        long balance = ledgerRepo.getBalance(userWalletId);
        if (balance < req.getAmount()) {
            throw new InsufficientBalanceException();
        }

        // 5️⃣ Double-entry ledger
        ledgerRepo.debit(userWalletId, tx.getId(), req.getAmount());
        ledgerRepo.credit(systemWalletId, tx.getId(), req.getAmount());

        // 6️⃣ Mark transaction as completed
        transactionService.markProcessed(tx.getId());
    }

    @Transactional
    public void bonus(BonusRequest req) {

        Transaction tx = transactionService.createIfNotExists(
                req.getIdempotencyKey(),
                TransactionType.BONUS
        );

        if (tx.isProcessed()) {
            return;
        }

        Long systemWalletId =
                walletRepo.findSystemWallet(req.getAsset());

        Long userWalletId =
                walletRepo.findUserWallet(req.getUserId(), req.getAsset());

        // Lock order is STILL required
        lockInOrder(systemWalletId, userWalletId);

        // No balance check for bonus
        ledgerRepo.debit(systemWalletId, tx.getId(), req.getAmount());
        ledgerRepo.credit(userWalletId, tx.getId(), req.getAmount());

        transactionService.markProcessed(tx.getId());
    }

    @Transactional
    public void topup(TopupRequest req) {

        Transaction tx = transactionService.createIfNotExists(
                req.getIdempotencyKey(),
                TransactionType.TOPUP
        );

        if (tx.isProcessed()) {
            return;
        }

        Long systemWalletId =
                walletRepo.findSystemWallet(req.getAsset());

        Long userWalletId =
                walletRepo.findUserWallet(req.getUserId(), req.getAsset());

        lockInOrder(systemWalletId, userWalletId);

        // No balance check
        ledgerRepo.debit(systemWalletId, tx.getId(), req.getAmount());
        ledgerRepo.credit(userWalletId, tx.getId(), req.getAmount());

        transactionService.markProcessed(tx.getId());
    }

    @Transactional(readOnly = true)
    public BalanceResponse getBalance(Long userId, String asset) {

        Long walletId = walletRepo.findUserWallet(userId, asset);


        long balance = ledgerRepo.getBalance(walletId);

        return new BalanceResponse(userId, asset, balance);
    }




    private void lockInOrder(Long w1, Long w2) {
        Long first = Math.min(w1, w2);
        Long second = Math.max(w1, w2);

        walletRepo.lock(first);
        walletRepo.lock(second);
    }
}
