package com.dinoventures.WalletService.model;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import com.dinoventures.WalletService.enums.EntryType;
import com.dinoventures.WalletService.enums.TransactionType;

@Entity
@Table(name = "ledger_entries")
@Getter
@NoArgsConstructor
public class LedgerEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "wallet_id", nullable = false)
    private Wallet wallet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_id", nullable = false)
    private Transaction transaction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryType entryType;

    @Column(nullable = false)
    private long amount;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public LedgerEntry(Wallet wallet,
                       Transaction transaction,
                       EntryType entryType,
                       long amount) {
        this.wallet = wallet;
        this.transaction = transaction;
        this.entryType = entryType;
        this.amount = amount;
    }
}
