package com.wallet.repository;

import com.wallet.repository.Model.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {

        @Modifying
        @Query("""
        UPDATE Wallet w
        SET w.balance = w.balance + :amount
        WHERE w.walletId = :walletId
    """)
        int deposit(@Param("walletId") Long walletId,
                    @Param("amount") BigDecimal amount);


        @Modifying
        @Query("""
        UPDATE Wallet w
        SET w.balance = w.balance - :amount
        WHERE w.walletId = :walletId
        AND w.balance >= :amount
    """)
        int withdraw(@Param("walletId") Long walletId,
                     @Param("amount") BigDecimal amount);
    }

