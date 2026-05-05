package com.wallet.controller;

import com.wallet.controller.request.WalletOperationRequest;
import com.wallet.controller.response.WalletResponse;
import com.wallet.exception.WalletNotFoundException;
import com.wallet.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @PostMapping("/wallet")
    public ResponseEntity<WalletResponse> operate(
            @Valid @RequestBody WalletOperationRequest request
    ) throws WalletNotFoundException {
        log.info("Received operation: type={} walletId={} amount={}",
                request.getOperationType(), request.getWalletId(), request.getAmount());
        WalletResponse response = walletService.operate(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/wallets/{walletId}")
    public ResponseEntity<WalletResponse> getBalance(@PathVariable Long walletId) throws WalletNotFoundException {
        log.info("Balance request for walletId={}", walletId);
        WalletResponse response = walletService.getBalance(walletId);
        return ResponseEntity.ok(response);
    }
}