package com.wallet.exception;

public class WalletNotFoundException  extends  Exception{
    private final Long walletId;
    public WalletNotFoundException(Long walletId) {
        super("Wallet not found: " + walletId);
        this.walletId = walletId;
    }

    public Long getWalletId() {
        return walletId;
    }
}
