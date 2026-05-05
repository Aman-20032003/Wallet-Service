package com.wallet.service;
import com.wallet.controller.request.WalletOperationRequest;
import com.wallet.controller.response.WalletResponse;
import com.wallet.exception.InsufficientFundsException;
import com.wallet.exception.WalletNotFoundException;
import com.wallet.repository.Model.OperationType;
import com.wallet.repository.Model.Wallet;
import com.wallet.repository.WalletRepository;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.retry.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Slf4j
public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Retryable(
            value = {
                    DeadlockLoserDataAccessException.class,
                    CannotAcquireLockException.class
            },
            maxAttempts = 2,
            backoff = @Backoff(delay = 20)
    )
    @Transactional
    public WalletResponse operate(WalletOperationRequest request) throws WalletNotFoundException {

        Long walletId = request.getWalletId();
        BigDecimal amount = request.getAmount();

        log.info("Operation {} amount={} walletId={}",
                request.getOperationType(), amount, walletId);

        int updatedRows;

        if (request.getOperationType() == OperationType.DEPOSIT) {
            updatedRows = walletRepository.deposit(walletId, amount);

        } else {
            updatedRows = walletRepository.withdraw(walletId, amount);

            if (updatedRows == 0) {
                throw new InsufficientFundsException(walletId, null, amount);
            }
        }

        if (updatedRows == 0) {
            throw new WalletNotFoundException(walletId);
        }

        
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        return toResponse(wallet);
    }

    @Recover
    public WalletResponse recover(Exception ex, WalletOperationRequest request) {
        log.error("Retries exhausted for walletId={}", request.getWalletId(), ex);
        throw new RuntimeException("Operation failed after retries");
    }

    @Transactional(readOnly = true)
    public WalletResponse getBalance(Long walletId) throws WalletNotFoundException {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        return toResponse(wallet);
    }

    private WalletResponse toResponse(Wallet wallet) {
        return WalletResponse.builder()
                .walletId(wallet.getWalletId())
                .balance(wallet.getBalance())
                .build();
    }
}