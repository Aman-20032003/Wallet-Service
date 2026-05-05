package com.wallet.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {

    private final Long walletId;
    private final BigDecimal currentBalance;
    private final BigDecimal requestedAmount;

    public InsufficientFundsException(Long walletId, BigDecimal currentBalance, BigDecimal requestedAmount) {
        super(String.format(
                "Insufficient funds in wallet %s: balance=%.2f, requested=%.2f",
                walletId, currentBalance, requestedAmount
        ));
        this.walletId = walletId;
        this.currentBalance = currentBalance;
        this.requestedAmount = requestedAmount;
    }

    public Long getWalletId() { return walletId; }
    public BigDecimal getCurrentBalance() { return currentBalance; }
    public BigDecimal getRequestedAmount() { return requestedAmount; }
   }