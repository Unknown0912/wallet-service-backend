package com.dinoventures.WalletService.model;



import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import com.dinoventures.WalletService.enums.EntryType;
import com.dinoventures.WalletService.enums.TransactionType;

@Entity
@Table(
        name = "transactions",
        uniqueConstraints = @UniqueConstraint(columnNames = "idempotency_key")
)
@Getter
@NoArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idempotency_key", nullable = false, updatable = false)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private boolean processed = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Transaction(String idempotencyKey, TransactionType type) {
        this.idempotencyKey = idempotencyKey;
        this.type = type;
    }

    public void markProcessed() {
        this.processed = true;
    }
}
