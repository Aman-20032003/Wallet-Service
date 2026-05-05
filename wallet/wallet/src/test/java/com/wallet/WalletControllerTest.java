package com.wallet;

import com.wallet.controller.request.WalletOperationRequest;
import com.wallet.controller.response.WalletResponse;
import com.wallet.exception.InsufficientFundsException;
import com.wallet.exception.WalletNotFoundException;
import com.wallet.repository.Model.OperationType;
import com.wallet.repository.Model.Wallet;
import com.wallet.repository.WalletRepository;
import com.wallet.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @InjectMocks
    private WalletService walletService;

    private Long walletId;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        walletId = 1L;

        wallet = new Wallet();
        wallet.setWalletId(walletId);
        wallet.setBalance(new BigDecimal("1000.00"));
    }

    @Test
    void deposit_success() throws WalletNotFoundException {
        WalletOperationRequest request = new WalletOperationRequest();
        request.setWalletId(walletId);
        request.setOperationType(OperationType.DEPOSIT);
        request.setAmount(new BigDecimal("500.00"));

        when(walletRepository.deposit(walletId, request.getAmount())).thenReturn(1);
        when(walletRepository.findById(walletId)).thenReturn(Optional.of(wallet));

        WalletResponse response = walletService.operate(request);

        assertThat(response.getWalletId()).isEqualTo(walletId);
        assertThat(response.getBalance()).isEqualByComparingTo("1000.00");

        verify(walletRepository).deposit(walletId, request.getAmount());
    }


    @Test
    void withdraw_insufficientFunds() {
        WalletOperationRequest request = new WalletOperationRequest();
        request.setWalletId(walletId);
        request.setOperationType(OperationType.WITHDRAW);
        request.setAmount(new BigDecimal("5000.00"));

        when(walletRepository.withdraw(walletId, request.getAmount())).thenReturn(0);

        assertThatThrownBy(() -> walletService.operate(request))
                .isInstanceOf(InsufficientFundsException.class);

        verify(walletRepository).withdraw(walletId, request.getAmount());
    }

    @Test
    void wallet_notFound() {
        WalletOperationRequest request = new WalletOperationRequest();
        request.setWalletId(walletId);
        request.setOperationType(OperationType.DEPOSIT);
        request.setAmount(new BigDecimal("100.00"));

        when(walletRepository.deposit(walletId, request.getAmount())).thenReturn(0);

        assertThatThrownBy(() -> walletService.operate(request))
                .isInstanceOf(WalletNotFoundException.class);
    }
}