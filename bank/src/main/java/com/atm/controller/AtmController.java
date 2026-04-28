package com.atm.controller;

import com.atm.dto.*;
import com.atm.model.Transaction;
import com.atm.service.AtmService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for ATM operations
 */
@RestController
@RequestMapping("/api/atm")
@RequiredArgsConstructor
public class AtmController {

    private final AtmService atmService;

    /**
     * Create a new account
     */
    @PostMapping("/account")
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountRequest request) {
        AccountResponse response = atmService.createAccount(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Withdraw money
     */
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@Valid @RequestBody WithdrawalRequest request) {
        TransactionResponse response = atmService.withdraw(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Deposit money
     */
    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@Valid @RequestBody DepositRequest request) {
        TransactionResponse response = atmService.deposit(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Check balance
     */
    @PostMapping("/balance")
    public ResponseEntity<TransactionResponse> checkBalance(@Valid @RequestBody BalanceInquiryRequest request) {
        TransactionResponse response = atmService.checkBalance(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Change PIN
     */
    @PostMapping("/change-pin")
    public ResponseEntity<TransactionResponse> changePin(@Valid @RequestBody PinChangeRequest request) {
        TransactionResponse response = atmService.changePin(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get transaction history
     */
    @GetMapping("/transactions/{accountNumber}")
    public ResponseEntity<List<Transaction>> getTransactionHistory(
            @PathVariable String accountNumber,
            @RequestParam String pin) {
        List<Transaction> transactions = atmService.getTransactionHistory(accountNumber, pin);
        return ResponseEntity.ok(transactions);
    }
}