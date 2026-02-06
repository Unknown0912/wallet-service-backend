package com.dinoventures.WalletService.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import com.dinoventures.WalletService.model.Wallet;
import java.util.Optional;


@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

    @Query(value = """
        SELECT w.id
        FROM wallets w
        JOIN assets a ON w.asset_id = a.id
        WHERE w.user_id = :userId
          AND a.name = :asset
    """, nativeQuery = true)
    Long findUserWallet(Long userId, String asset);

    @Query(value = """
        SELECT w.id
        FROM wallets w
        JOIN users u ON w.user_id = u.id
        JOIN assets a ON w.asset_id = a.id
        WHERE u.name = 'SYSTEM_TREASURY'
          AND a.name = :asset
    """, nativeQuery = true)
    Long findSystemWallet(String asset);

    @Query(value = "SELECT id FROM wallets WHERE id = :id FOR UPDATE", nativeQuery = true)
    void lock(Long id);
}
